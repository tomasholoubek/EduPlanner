package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.subject.SubjectDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.testbuilder.SubjectTestBuilder;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SubjectControllerIntegrationTest extends AbstractIntegrationTest {

  @Autowired
  private SubjectRepository subjectRepository;

  @Test
  void shouldCreateSubject() {
    // Given
    SubjectDto subjectDto = SubjectDto.builder()
        .name("Mathematics")
        .grades(List.of(Grade.FIRST, Grade.SECOND))
        .build();

    // When
    SubjectDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .bodyValue(subjectDto)
        .exchange()
        .expectStatus().isCreated()
        .expectBody(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals("Mathematics", responseBody.getName());
    Assertions.assertEquals(2, responseBody.getGrades().size());
  }

  @Test
  void shouldForbidTeacherFromCreatingSubject() {
    // Given
    SubjectDto subjectDto = SubjectDto.builder()
        .name("Mathematics")
        .grades(List.of(Grade.FIRST))
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(subjectDto)
        .exchange()
        .expectStatus().isForbidden();
  }

  @Test
  void shouldGetSubjectByIdForTeacherWithAccess() {
    // Given - Create a subject and token with that subject assigned
    Subject subject = SubjectTestBuilder.minimal("Math");
    Subject savedSubject = subjectRepository.save(subject);

    // When
    SubjectDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject/{id}", savedSubject.getId())
        .header(AUTHORIZATION, getTokenWithRolesAndSubjects(Set.of(UserRole.TEACHER), List.of(savedSubject.getId())))
        .exchange()
        .expectStatus().isOk()
        .expectBody(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(savedSubject.getId(), responseBody.getId());
    Assertions.assertEquals(subject.getName(), responseBody.getName());
    Assertions.assertEquals(3, responseBody.getGrades().size());
  }

  @Test
  void shouldReturnForbiddenWhenTeacherGetsUnassignedSubject() {
    // Given - Create a subject but do NOT assign it to the teacher
    Subject subject = SubjectTestBuilder.minimal("Math");
    Subject savedSubject = subjectRepository.save(subject);

    // When & Then
    webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject/{id}", savedSubject.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .exchange()
        .expectStatus().isForbidden();
  }

  @Test
  void shouldGetAllSubjectsForAdmin() {
    // Given - Create multiple subjects
    Subject math = SubjectTestBuilder.minimal("Math");
    Subject czech = SubjectTestBuilder.minimal("Czech");
    Subject physics = SubjectTestBuilder.minimal("Physics");
    subjectRepository.saveAll(List.of(math, czech, physics));

    // When
    List<SubjectDto> responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Admin gets all subjects
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(3, responseBody.size());
  }

  @Test
  void shouldGetOnlyAssignedSubjectsForTeacher() {
    // Given - Create 3 subjects, assign only 1 to the teacher
    Subject math = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    Subject czech = subjectRepository.save(SubjectTestBuilder.minimal("Czech"));
    Subject physics = subjectRepository.save(SubjectTestBuilder.minimal("Physics"));

    // Teacher is only assigned to math
    String teacherToken = getTokenWithRolesAndSubjects(Set.of(UserRole.TEACHER), List.of(math.getId()));

    // When
    List<SubjectDto> responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject")
        .header(AUTHORIZATION, teacherToken)
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Teacher gets only their assigned subject
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(1, responseBody.size());
    Assertions.assertEquals(math.getId(), responseBody.get(0).getId());
  }

  @Test
  void shouldGetEmptyListForTeacherWithNoAssignedSubjects() {
    // Given - Create subjects but assign none to the teacher
    subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    subjectRepository.save(SubjectTestBuilder.minimal("Czech"));

    // When
    List<SubjectDto> responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Teacher gets empty list
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.isEmpty());
  }

  @Test
  void shouldUpdateSubjectForAdmin() {
    // Given
    Subject savedSubject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));

    SubjectDto updatedDto = SubjectDto.builder()
        .id(savedSubject.getId())
        .name("Updated Mathematics")
        .grades(savedSubject.getGrades())
        .build();

    // When
    SubjectDto responseBody = webTestClient.patch()
        .uri(apiConfig.getApiPrefix() + "/subject/{id}", savedSubject.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .bodyValue(updatedDto)
        .exchange()
        .expectStatus().isOk()
        .expectBody(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(savedSubject.getId(), responseBody.getId());
    Assertions.assertEquals("Updated Mathematics", responseBody.getName());

    Subject updatedInDb = subjectRepository.findById(savedSubject.getId()).orElseThrow();
    Assertions.assertEquals("Updated Mathematics", updatedInDb.getName());
  }

  @Test
  void shouldReturnForbiddenWhenTeacherUpdatesUnassignedSubject() {
    // Given - Create a subject but do NOT assign it to the teacher
    Subject savedSubject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));

    SubjectDto updatedDto = SubjectDto.builder()
        .id(savedSubject.getId())
        .name("Hacked Name")
        .grades(savedSubject.getGrades())
        .build();

    // When & Then
    webTestClient.patch()
        .uri(apiConfig.getApiPrefix() + "/subject/{id}", savedSubject.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(updatedDto)
        .exchange()
        .expectStatus().isForbidden();
  }

  @Test
  void shouldReturnNotFoundForNonExistentSubject() {
    // When & Then - NOT_FOUND is thrown before access check
    webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject/{id}", "nonexistent-id")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .exchange()
        .expectStatus().isNotFound();
  }

  @Test
  void shouldCreateSubjectWithCustomGrades() {
    // Given
    SubjectDto subjectDto = SubjectDto.builder()
        .name("Physics")
        .grades(List.of(Grade.THIRD, Grade.FOURTH))
        .build();

    // When
    SubjectDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .bodyValue(subjectDto)
        .exchange()
        .expectStatus().isCreated()
        .expectBody(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(subjectDto.getName(), responseBody.getName());
    Assertions.assertEquals(2, responseBody.getGrades().size());
    Assertions.assertTrue(responseBody.getGrades().contains(Grade.THIRD));
    Assertions.assertTrue(responseBody.getGrades().contains(Grade.FOURTH));
  }
}

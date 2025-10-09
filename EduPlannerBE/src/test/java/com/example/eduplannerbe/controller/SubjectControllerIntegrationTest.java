package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.SubjectDto;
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

/**
 * Integration test for SubjectController.
 * <p>
 * This is an example integration test demonstrating: - How to extend AbstractIntegrationTest - How
 * to use TestBuilders - How to test REST endpoints with WebTestClient - How to verify responses and
 * database state - How to use getTokenWithRoles for authentication
 */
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
  void shouldGetSubjectById() {
    // Given - Create a subject using TestBuilder and save to DB
    Subject subject = SubjectTestBuilder.minimal("Math");
    Subject savedSubject = subjectRepository.save(subject);

    // When
    SubjectDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject/{id}", savedSubject.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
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
  void shouldGetAllSubjects() {
    // Given - Create multiple subjects using TestBuilder
    Subject math = SubjectTestBuilder.minimal("Math");
    Subject czech = SubjectTestBuilder.minimal("Czech");
    Subject physics = SubjectTestBuilder.minimal("Physics");

    subjectRepository.saveAll(List.of(math, czech, physics));

    // When
    List<SubjectDto> responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(SubjectDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(3, responseBody.size());
  }

  @Test
  void shouldUpdateSubject() {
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
  void shouldReturnNotFoundForNonExistentSubject() {
    // When & Then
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

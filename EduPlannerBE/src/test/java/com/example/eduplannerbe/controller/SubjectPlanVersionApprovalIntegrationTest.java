package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.subjectplanversion.ApproveRequestDto;
import com.example.eduplannerbe.dto.subjectplanversion.RejectRequestDto;
import com.example.eduplannerbe.dto.subjectplanversion.SubjectPlanVersionDto;
import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.SchoolMonth;
import com.example.eduplannerbe.enums.Status;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.repository.UserRepository;
import com.example.eduplannerbe.testbuilder.SubjectPlanTestBuilder;
import com.example.eduplannerbe.testbuilder.SubjectPlanVersionTestBuilder;
import com.example.eduplannerbe.testbuilder.SubjectTestBuilder;
import com.example.eduplannerbe.testdata.UserTestBuilder;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Integrační testy pro schvalovací workflow verzí výukového plánu.
 */
class SubjectPlanVersionApprovalIntegrationTest extends AbstractIntegrationTest {

  @Autowired
  private SubjectPlanVersionRepository subjectPlanVersionRepository;

  @Autowired
  private SubjectPlanRepository subjectPlanRepository;

  @Autowired
  private SubjectRepository subjectRepository;

  @Autowired
  private UserRepository userRepository;

  @Test
  void shouldSubmitPlanForApproval() {
    // Příprava - vytvoření učitele a plánu ve stavu DRAFT
    User teacher = UserTestBuilder.customUser("teacher1", "teacher1@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.draft(subjectPlan, savedTeacher));

    // Akce - učitel odešle plán ke schválení
    SubjectPlanVersionDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/submit", version.getId())
        .header(AUTHORIZATION, getTokenForUserWithSubjects(savedTeacher, List.of(subject.getId())))
        .exchange()
        .expectStatus().isOk()
        .expectBody(SubjectPlanVersionDto.class)
        .returnResult()
        .getResponseBody();

    // Ověření - stav musí být PENDING
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(Status.PENDING, responseBody.getStatus());

    // Ověření v databázi
    SubjectPlanVersion updated = subjectPlanVersionRepository.findById(version.getId())
        .orElseThrow();
    Assertions.assertEquals(Status.PENDING, updated.getStatus());
  }

  @Test
  void shouldNotSubmitPlanThatIsNotDraft() {
    // Given - Create a plan that is already pending
    User teacher = UserTestBuilder.customUser("teacher2", "teacher2@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.PENDING));

    // When & Then - Should fail with BAD_REQUEST
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/submit", version.getId())
        .header(AUTHORIZATION, getTokenForUserWithSubjects(savedTeacher, List.of(subject.getId())))
        .exchange()
        .expectStatus().isBadRequest();
  }

  @Test
  void shouldNotSubmitPlanCreatedByAnotherUser() {
    // Příprava - vytvoření plánu od učitele 1
    User teacher1 = UserTestBuilder.customUser("teacher3", "teacher3@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher1 = userRepository.save(teacher1);

    // Vytvoření jiného učitele, který se pokusí plán odeslat
    User teacher2 = UserTestBuilder.customUser("teacher3b", "teacher3b@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher2 = userRepository.save(teacher2);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.draft(subjectPlan, savedTeacher1));

    // Akce a ověření - učitel 2 se pokusí odeslat plán, musí selhat s FORBIDDEN
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/submit", version.getId())
        .header(AUTHORIZATION, getTokenForUser(savedTeacher2))
        .exchange()
        .expectStatus().isForbidden();
  }

  @Test
  void shouldApprovePlanAsHeadmaster() {
    // Příprava - vytvoření plánu ve stavu PENDING
    User teacher = UserTestBuilder.customUser("teacher4", "teacher4@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    User headmaster = UserTestBuilder.customUser("headmaster1", "headmaster1@example.com",
        "password123",
        Set.of(UserRole.HEADMASTER));
    User savedHeadmaster = userRepository.save(headmaster);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.PENDING));

    ApproveRequestDto approveRequest = ApproveRequestDto.builder()
        .approvalComment("Great plan!")
        .build();

    // Akce - ředitel schválí plán
    SubjectPlanVersionDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/approve", version.getId())
        .header(AUTHORIZATION, getTokenForUser(savedHeadmaster))
        .bodyValue(approveRequest)
        .exchange()
        .expectStatus().isOk()
        .expectBody(SubjectPlanVersionDto.class)
        .returnResult()
        .getResponseBody();

    // Ověření - stav musí být APPROVED
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(Status.APPROVED, responseBody.getStatus());
    Assertions.assertTrue(responseBody.getApproved());
    Assertions.assertEquals("Great plan!", responseBody.getApprovalComment());
    Assertions.assertNotNull(responseBody.getApprovedBy());
    Assertions.assertNotNull(responseBody.getApprovedAt());

    // Ověření v databázi
    SubjectPlanVersion updated = subjectPlanVersionRepository.findById(version.getId())
        .orElseThrow();
    Assertions.assertEquals(Status.APPROVED, updated.getStatus());
    Assertions.assertTrue(updated.getApproved());
    Assertions.assertEquals("Great plan!", updated.getApprovalComment());
  }

  @Test
  void shouldRejectPlanAsAdmin() {
    // Příprava - vytvoření plánu ve stavu PENDING
    User teacher = UserTestBuilder.customUser("teacher5", "teacher5@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    User admin = UserTestBuilder.customUser("admin1", "admin1@example.com", "password123",
        Set.of(UserRole.ADMIN));
    User savedAdmin = userRepository.save(admin);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.PENDING));

    RejectRequestDto rejectRequest = RejectRequestDto.builder()
        .rejectionReason("Missing learning outcomes")
        .build();

    // Akce - administrátor zamítne plán
    SubjectPlanVersionDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/reject", version.getId())
        .header(AUTHORIZATION, getTokenForUser(savedAdmin))
        .bodyValue(rejectRequest)
        .exchange()
        .expectStatus().isOk()
        .expectBody(SubjectPlanVersionDto.class)
        .returnResult()
        .getResponseBody();

    // Ověření - stav musí být REJECTED
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(Status.REJECTED, responseBody.getStatus());
    Assertions.assertFalse(responseBody.getApproved());
    Assertions.assertEquals("Missing learning outcomes", responseBody.getRejectionReason());
    Assertions.assertNotNull(responseBody.getApprovedBy());
    Assertions.assertNotNull(responseBody.getApprovedAt());

    // Ověření v databázi
    SubjectPlanVersion updated = subjectPlanVersionRepository.findById(version.getId())
        .orElseThrow();
    Assertions.assertEquals(Status.REJECTED, updated.getStatus());
    Assertions.assertFalse(updated.getApproved());
    Assertions.assertEquals("Missing learning outcomes", updated.getRejectionReason());
  }

  @Test
  void shouldFailToRejectWithoutReason() {
    // Příprava - vytvoření plánu ve stavu PENDING
    User teacher = UserTestBuilder.customUser("teacher6", "teacher6@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    User admin = UserTestBuilder.customUser("admin2", "admin2@example.com", "password123",
        Set.of(UserRole.ADMIN));
    User savedAdmin = userRepository.save(admin);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.PENDING));

    RejectRequestDto rejectRequest = RejectRequestDto.builder()
        .rejectionReason("")  // Prázdný důvod zamítnutí
        .build();

    // Akce a ověření - musí selhat s BAD_REQUEST
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/reject", version.getId())
        .header(AUTHORIZATION, getTokenForUser(savedAdmin))
        .bodyValue(rejectRequest)
        .exchange()
        .expectStatus().isBadRequest();
  }

  @Test
  void shouldFailApproveAsTeacher() {
    // Příprava - vytvoření plánu ve stavu PENDING
    User teacher = UserTestBuilder.customUser("teacher7", "teacher7@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    User teacher2 = UserTestBuilder.customUser("teacher7b", "teacher7b@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher2 = userRepository.save(teacher2);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.PENDING));

    ApproveRequestDto approveRequest = ApproveRequestDto.builder()
        .approvalComment("Great plan!")
        .build();

    // Akce a ověření - učitel se pokusí schválit plán, musí selhat s FORBIDDEN
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/approve", version.getId())
        .header(AUTHORIZATION, getTokenForUser(savedTeacher2))
        .bodyValue(approveRequest)
        .exchange()
        .expectStatus().isForbidden();
  }

  @Test
  void shouldGetPendingApprovalPlans() {
    // Příprava - vytvoření více plánů s různými stavy
    User teacher = UserTestBuilder.customUser("teacher8", "teacher8@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    SubjectPlanVersion draftVersion = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.draft(subjectPlan, savedTeacher));
    SubjectPlanVersion pendingVersion1 = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.PENDING));
    SubjectPlanVersion pendingVersion2 = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.PENDING));
    SubjectPlanVersion approvedVersion = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, savedTeacher, Status.APPROVED));

    User headmaster = UserTestBuilder.customUser("headmaster2", "headmaster2@example.com",
        "password123",
        Set.of(UserRole.HEADMASTER));
    User savedHeadmaster = userRepository.save(headmaster);

    // Akce - ředitel načte plány čekající na schválení
    List<SubjectPlanVersionDto> responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/pending-approval")
        .header(AUTHORIZATION, getTokenForUser(savedHeadmaster))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(SubjectPlanVersionDto.class)
        .returnResult()
        .getResponseBody();

    // Ověření - musí vrátit pouze plány ve stavu PENDING
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(2, responseBody.size());
    Assertions.assertTrue(responseBody.stream()
        .allMatch(dto -> dto.getStatus() == Status.PENDING));
  }

  @Test
  void shouldNotSubmitPlanWithEmptyMonthlyPlans() {
    // Příprava - vytvoření plánu ve stavu DRAFT s prázdnými měsíčními plány
    User teacher = UserTestBuilder.customUser("teacher10", "teacher10@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, savedTeacher, List.of()));

    // Akce a ověření - musí selhat s BAD_REQUEST
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/submit", version.getId())
        .header(AUTHORIZATION, getTokenForUserWithSubjects(savedTeacher, List.of(subject.getId())))
        .exchange()
        .expectStatus().isBadRequest();
  }

  @Test
  void shouldNotSubmitPlanWithMonthlyPlanWithoutTopics() {
    // Příprava - vytvoření plánu ve stavu DRAFT, kde jeden měsíční plán nemá témata
    User teacher = UserTestBuilder.customUser("teacher11", "teacher11@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    List<MonthlyPlan> monthlyPlans = List.of(
        SubjectPlanVersionTestBuilder.createMonthlyPlan(SchoolMonth.SEPTEMBER, "Intro", 4),
        MonthlyPlan.builder()
            .month(SchoolMonth.OCTOBER)
            .topics(List.of())
            .description("No topics yet")
            .outcome("TBD")
            .build()
    );
    SubjectPlanVersion version = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, savedTeacher, monthlyPlans));

    // Akce a ověření - musí selhat s BAD_REQUEST
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/{id}/submit", version.getId())
        .header(AUTHORIZATION, getTokenForUserWithSubjects(savedTeacher, List.of(subject.getId())))
        .exchange()
        .expectStatus().isBadRequest();
  }

  @Test
  void shouldFailGetPendingApprovalPlansAsTeacher() {
    // Příprava - vytvoření učitele
    User teacher = UserTestBuilder.customUser("teacher9", "teacher9@example.com", "password123",
        Set.of(UserRole.TEACHER));
    User savedTeacher = userRepository.save(teacher);

    // Akce a ověření - učitel se pokusí načíst plány ke schválení, musí selhat s FORBIDDEN
    webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/subject-plan-version/pending-approval")
        .header(AUTHORIZATION, getTokenForUser(savedTeacher))
        .exchange()
        .expectStatus().isForbidden();
  }
}

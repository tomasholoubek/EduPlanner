package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.dashboard.DashboardStatsDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.Status;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.testbuilder.SubjectPlanTestBuilder;
import com.example.eduplannerbe.testbuilder.SubjectPlanVersionTestBuilder;
import com.example.eduplannerbe.testbuilder.SubjectTestBuilder;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DashboardControllerIntegrationTest extends AbstractIntegrationTest {

  @Test
  void shouldReturnStatsForTeacherWithOnlyTheirPlans() {
    // Given - Create two teachers and their plans
    User teacher1 = createTestUser("teacher1@example.com", "Teacher One", UserRole.TEACHER);
    User teacher2 = createTestUser("teacher2@example.com", "Teacher Two", UserRole.TEACHER);

    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Mathematics"));

    // Teacher1 has 3 SubjectPlans: 2 completed (with approved versions), 1 incomplete
    SubjectPlan plan1Teacher1 = mongoTemplate.save(SubjectPlanTestBuilder.minimal(subject));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan1Teacher1, teacher1, Status.APPROVED));

    SubjectPlan plan2Teacher1 = mongoTemplate.save(
        SubjectPlanTestBuilder.withGrade(subject, Grade.SECOND));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan2Teacher1, teacher1, Status.DRAFT));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan2Teacher1, teacher1, Status.APPROVED));

    SubjectPlan plan3Teacher1 = mongoTemplate.save(
        SubjectPlanTestBuilder.withGrade(subject, Grade.THIRD));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan3Teacher1, teacher1, Status.DRAFT));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan3Teacher1, teacher1, Status.PENDING));

    // Teacher2 has 1 SubjectPlan with approved version
    SubjectPlan plan1Teacher2 = mongoTemplate.save(
        SubjectPlanTestBuilder.withGrade(subject, Grade.FOURTH));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan1Teacher2, teacher2, Status.APPROVED));

    // When - Teacher1 calls the endpoint
    DashboardStatsDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/dashboard/stats")
        .header(AUTHORIZATION, getTokenForUser(teacher1))
        .exchange()
        .expectStatus().isOk()
        .expectBody(DashboardStatsDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Teacher1 should see: 3 total plans, 2 completed, 1 incomplete
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(3L, responseBody.getTotalPlans());
    Assertions.assertEquals(2L, responseBody.getCompletedPlans());
    Assertions.assertEquals(1L, responseBody.getIncompletePlans());
  }

  @Test
  void shouldReturnStatsForHeadmasterWithAllPlans() {
    // Given - Create headmaster and teachers with plans
    User headmaster = createTestUser("headmaster@example.com", "Head Master", UserRole.HEADMASTER);
    User teacher1 = createTestUser("teacher1@example.com", "Teacher One", UserRole.TEACHER);
    User teacher2 = createTestUser("teacher2@example.com", "Teacher Two", UserRole.TEACHER);

    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Science"));

    // Teacher1 has 2 SubjectPlans: 1 completed, 1 incomplete
    SubjectPlan plan1Teacher1 = mongoTemplate.save(SubjectPlanTestBuilder.minimal(subject));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan1Teacher1, teacher1, Status.DRAFT));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan1Teacher1, teacher1, Status.APPROVED));

    SubjectPlan plan2Teacher1 = mongoTemplate.save(
        SubjectPlanTestBuilder.withGrade(subject, Grade.SECOND));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan2Teacher1, teacher1, Status.DRAFT));

    // Teacher2 has 2 SubjectPlans: both incomplete
    SubjectPlan plan1Teacher2 = mongoTemplate.save(
        SubjectPlanTestBuilder.withGrade(subject, Grade.THIRD));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan1Teacher2, teacher2, Status.PENDING));

    SubjectPlan plan2Teacher2 = mongoTemplate.save(
        SubjectPlanTestBuilder.withGrade(subject, Grade.FOURTH));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan2Teacher2, teacher2, Status.REJECTED));

    // When - Headmaster calls the endpoint
    DashboardStatsDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/dashboard/stats")
        .header(AUTHORIZATION, getTokenForUser(headmaster))
        .exchange()
        .expectStatus().isOk()
        .expectBody(DashboardStatsDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Headmaster should see all plans: 4 total, 1 completed, 3 incomplete
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(4L, responseBody.getTotalPlans());
    Assertions.assertEquals(1L, responseBody.getCompletedPlans());
    Assertions.assertEquals(3L, responseBody.getIncompletePlans());
  }

  @Test
  void shouldReturnStatsForAdminWithAllPlans() {
    // Given - Create admin and teachers with plans
    User admin = createTestUser("admin@example.com", "Admin User", UserRole.ADMIN);
    User teacher1 = createTestUser("teacher1@example.com", "Teacher One", UserRole.TEACHER);

    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("History"));

    // Teacher has 2 SubjectPlans: 1 completed, 1 incomplete
    SubjectPlan plan1 = mongoTemplate.save(SubjectPlanTestBuilder.minimal(subject));
    mongoTemplate.save(SubjectPlanVersionTestBuilder.withStatus(plan1, teacher1, Status.DRAFT));
    mongoTemplate.save(SubjectPlanVersionTestBuilder.withStatus(plan1, teacher1, Status.APPROVED));

    SubjectPlan plan2 = mongoTemplate.save(SubjectPlanTestBuilder.withGrade(subject, Grade.SECOND));
    mongoTemplate.save(SubjectPlanVersionTestBuilder.withStatus(plan2, teacher1, Status.DRAFT));
    mongoTemplate.save(SubjectPlanVersionTestBuilder.withStatus(plan2, teacher1, Status.REJECTED));

    // When - Admin calls the endpoint
    DashboardStatsDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/dashboard/stats")
        .header(AUTHORIZATION, getTokenForUser(admin))
        .exchange()
        .expectStatus().isOk()
        .expectBody(DashboardStatsDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Admin should see all plans: 2 total, 1 completed, 1 incomplete
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(2L, responseBody.getTotalPlans());
    Assertions.assertEquals(1L, responseBody.getCompletedPlans());
    Assertions.assertEquals(1L, responseBody.getIncompletePlans());
  }

  @Test
  void shouldReturnZeroStatsWhenNoPlansExist() {
    // Given - Create a teacher with no plans
    User teacher = createTestUser("teacher@example.com", "Teacher", UserRole.TEACHER);

    // When - Teacher calls the endpoint
    DashboardStatsDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/dashboard/stats")
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(DashboardStatsDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Should return all zeros
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(0L, responseBody.getTotalPlans());
    Assertions.assertEquals(0L, responseBody.getCompletedPlans());
    Assertions.assertEquals(0L, responseBody.getIncompletePlans());
  }

  @Test
  void shouldReturnZeroStatsForTeacherWhenOnlyOtherTeachersHavePlans() {
    // Given - Create two teachers
    User teacher1 = createTestUser("teacher1@example.com", "Teacher One", UserRole.TEACHER);
    User teacher2 = createTestUser("teacher2@example.com", "Teacher Two", UserRole.TEACHER);

    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Physics"));
    SubjectPlan subjectPlan = mongoTemplate.save(SubjectPlanTestBuilder.minimal(subject));

    // Teacher2 has 1 plan with approved version
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(subjectPlan, teacher2, Status.APPROVED));

    // When - Teacher1 (with no plans) calls the endpoint
    DashboardStatsDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/dashboard/stats")
        .header(AUTHORIZATION, getTokenForUser(teacher1))
        .exchange()
        .expectStatus().isOk()
        .expectBody(DashboardStatsDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Teacher1 should see zero stats (not teacher2's plans)
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(0L, responseBody.getTotalPlans());
    Assertions.assertEquals(0L, responseBody.getCompletedPlans());
    Assertions.assertEquals(0L, responseBody.getIncompletePlans());
  }

  @Test
  void shouldReturnStatsForTeacherWithMultipleRoles() {
    // Given - Create a user with both TEACHER and HEADMASTER roles
    User teacherHeadmaster = createTestUserWithMultipleRoles(
        "teacherhead@example.com",
        "Teacher Headmaster",
        Set.of(UserRole.TEACHER, UserRole.HEADMASTER)
    );
    User otherTeacher = createTestUser("other@example.com", "Other Teacher", UserRole.TEACHER);

    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Geography"));

    // teacherHeadmaster has 1 SubjectPlan with approved version
    SubjectPlan plan1 = mongoTemplate.save(SubjectPlanTestBuilder.minimal(subject));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan1, teacherHeadmaster, Status.APPROVED));

    // otherTeacher has 1 SubjectPlan without approved version
    SubjectPlan plan2 = mongoTemplate.save(SubjectPlanTestBuilder.withGrade(subject, Grade.SECOND));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(plan2, otherTeacher, Status.PENDING));

    // When - User with multiple roles calls the endpoint
    DashboardStatsDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/dashboard/stats")
        .header(AUTHORIZATION, getTokenForUser(teacherHeadmaster))
        .exchange()
        .expectStatus().isOk()
        .expectBody(DashboardStatsDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Should see all plans (because of HEADMASTER role): 2 total, 1 completed, 1 incomplete
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(2L, responseBody.getTotalPlans());
    Assertions.assertEquals(1L, responseBody.getCompletedPlans());
    Assertions.assertEquals(1L, responseBody.getIncompletePlans());
  }

  @Test
  void shouldCountPlanAsCompleteOnlyWithApprovedVersion() {
    // Given - Create a teacher
    User teacher = createTestUser("teacher@example.com", "Teacher", UserRole.TEACHER);
    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Chemistry"));

    // Plan with only draft and rejected versions - incomplete
    SubjectPlan incompletePlan = mongoTemplate.save(SubjectPlanTestBuilder.minimal(subject));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(incompletePlan, teacher, Status.DRAFT));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(incompletePlan, teacher, Status.REJECTED));

    // Plan with approved version - complete
    SubjectPlan completePlan = mongoTemplate.save(
        SubjectPlanTestBuilder.withGrade(subject, Grade.SECOND));
    mongoTemplate.save(
        SubjectPlanVersionTestBuilder.withStatus(completePlan, teacher, Status.APPROVED));

    // When - Teacher calls the endpoint
    DashboardStatsDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/dashboard/stats")
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(DashboardStatsDto.class)
        .returnResult()
        .getResponseBody();

    // Then - Should show: 2 total, 1 completed, 1 incomplete
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(2L, responseBody.getTotalPlans());
    Assertions.assertEquals(1L, responseBody.getCompletedPlans());
    Assertions.assertEquals(1L, responseBody.getIncompletePlans());
  }

  private User createTestUser(String email, String name, UserRole role) {
    String username = email.split("@")[0];
    return mongoTemplate.save(User.builder()
        .username(username)
        .email(email)
        .password("password")
        .name(name)
        .roles(Set.of(role))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build());
  }

  private User createTestUserWithMultipleRoles(String email, String name, Set<UserRole> roles) {
    String username = email.split("@")[0];
    return mongoTemplate.save(User.builder()
        .username(username)
        .email(email)
        .password("password")
        .name(name)
        .roles(roles)
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build());
  }
}

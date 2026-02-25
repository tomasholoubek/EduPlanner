package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.comparison.VersionComparisonDto;
import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.ChangeType;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.SchoolMonth;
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

class SubjectPlanVersionComparisonIntegrationTest extends AbstractIntegrationTest {

  @Autowired
  private SubjectPlanVersionRepository subjectPlanVersionRepository;

  @Autowired
  private SubjectPlanRepository subjectPlanRepository;

  @Autowired
  private SubjectRepository subjectRepository;

  @Autowired
  private UserRepository userRepository;

  @Test
  void shouldReturnAllUnchangedForIdenticalVersions() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher1", "teacher1@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.minimal(subjectPlan, teacher));
    SubjectPlanVersion target = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.minimal(subjectPlan, teacher));

    // When
    VersionComparisonDto response = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", target.getId())
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(VersionComparisonDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(response);
    Assertions.assertEquals(source.getId(), response.getSourceVersionId());
    Assertions.assertEquals(target.getId(), response.getTargetVersionId());
    Assertions.assertEquals(subjectPlan.getId(), response.getSubjectPlanId());
    Assertions.assertEquals(0, response.getSummary().getTotalMonthsWithChanges());
    Assertions.assertEquals(0, response.getSummary().getTopicsAdded());
    Assertions.assertEquals(0, response.getSummary().getTopicsRemoved());
    Assertions.assertEquals(0, response.getSummary().getTopicsModified());
    Assertions.assertEquals(2, response.getSummary().getTopicsUnchanged());
    Assertions.assertTrue(response.getMonthlyPlanDiffs().stream()
        .noneMatch(diff -> diff.isHasChanges()));
  }

  @Test
  void shouldDetectAddedTopicInTarget() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher2", "teacher2@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    List<MonthlyPlan> sourcePlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Description")
            .outcome("Outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(4).build()
            ))
            .build()
    );

    List<MonthlyPlan> targetPlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Description")
            .outcome("Outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(4).build(),
                Topic.builder().title("Topic B").estimatedLessons(6).build()
            ))
            .build()
    );

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, sourcePlans));
    SubjectPlanVersion target = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, targetPlans));

    // When
    VersionComparisonDto response = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", target.getId())
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(VersionComparisonDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(response);
    Assertions.assertEquals(1, response.getSummary().getTopicsAdded());
    Assertions.assertEquals(1, response.getSummary().getTopicsUnchanged());

    var septemberDiff = response.getMonthlyPlanDiffs().stream()
        .filter(d -> d.getMonth() == SchoolMonth.SEPTEMBER)
        .findFirst()
        .orElseThrow();
    Assertions.assertTrue(septemberDiff.isHasChanges());

    var addedTopic = septemberDiff.getTopicDiffs().stream()
        .filter(t -> t.getChangeType() == ChangeType.ADDED)
        .findFirst()
        .orElseThrow();
    Assertions.assertEquals("Topic B", addedTopic.getTitle());
    Assertions.assertNull(addedTopic.getSourceEstimatedLessons());
    Assertions.assertEquals(6, addedTopic.getTargetEstimatedLessons());
  }

  @Test
  void shouldDetectRemovedTopic() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher3", "teacher3@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    List<MonthlyPlan> sourcePlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Description")
            .outcome("Outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(4).build(),
                Topic.builder().title("Topic B").estimatedLessons(6).build()
            ))
            .build()
    );

    List<MonthlyPlan> targetPlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Description")
            .outcome("Outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(4).build()
            ))
            .build()
    );

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, sourcePlans));
    SubjectPlanVersion target = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, targetPlans));

    // When
    VersionComparisonDto response = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", target.getId())
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(VersionComparisonDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(response);
    Assertions.assertEquals(1, response.getSummary().getTopicsRemoved());
    Assertions.assertEquals(1, response.getSummary().getTopicsUnchanged());

    var removedTopic = response.getMonthlyPlanDiffs().get(0).getTopicDiffs().stream()
        .filter(t -> t.getChangeType() == ChangeType.REMOVED)
        .findFirst()
        .orElseThrow();
    Assertions.assertEquals("Topic B", removedTopic.getTitle());
    Assertions.assertEquals(6, removedTopic.getSourceEstimatedLessons());
    Assertions.assertNull(removedTopic.getTargetEstimatedLessons());
  }

  @Test
  void shouldDetectModifiedEstimatedLessons() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher4", "teacher4@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    List<MonthlyPlan> sourcePlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Description")
            .outcome("Outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(4).build()
            ))
            .build()
    );

    List<MonthlyPlan> targetPlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Description")
            .outcome("Outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(8).build()
            ))
            .build()
    );

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, sourcePlans));
    SubjectPlanVersion target = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, targetPlans));

    // When
    VersionComparisonDto response = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", target.getId())
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(VersionComparisonDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(response);
    Assertions.assertEquals(1, response.getSummary().getTopicsModified());

    var modifiedTopic = response.getMonthlyPlanDiffs().get(0).getTopicDiffs().stream()
        .filter(t -> t.getChangeType() == ChangeType.MODIFIED)
        .findFirst()
        .orElseThrow();
    Assertions.assertEquals("Topic A", modifiedTopic.getTitle());
    Assertions.assertEquals(4, modifiedTopic.getSourceEstimatedLessons());
    Assertions.assertEquals(8, modifiedTopic.getTargetEstimatedLessons());
  }

  @Test
  void shouldDetectChangedDescriptionAndOutcome() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher5", "teacher5@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    List<MonthlyPlan> sourcePlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Old description")
            .outcome("Old outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(4).build()
            ))
            .build()
    );

    List<MonthlyPlan> targetPlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("New description")
            .outcome("New outcome")
            .topics(List.of(
                Topic.builder().title("Topic A").estimatedLessons(4).build()
            ))
            .build()
    );

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, sourcePlans));
    SubjectPlanVersion target = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, targetPlans));

    // When
    VersionComparisonDto response = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", target.getId())
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(VersionComparisonDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(response);
    Assertions.assertEquals(1, response.getSummary().getTotalMonthsWithChanges());

    var septemberDiff = response.getMonthlyPlanDiffs().get(0);
    Assertions.assertTrue(septemberDiff.isHasChanges());
    Assertions.assertTrue(septemberDiff.getDescription().isChanged());
    Assertions.assertEquals("Old description", septemberDiff.getDescription().getSourceValue());
    Assertions.assertEquals("New description", septemberDiff.getDescription().getTargetValue());
    Assertions.assertTrue(septemberDiff.getOutcome().isChanged());
    Assertions.assertEquals("Old outcome", septemberDiff.getOutcome().getSourceValue());
    Assertions.assertEquals("New outcome", septemberDiff.getOutcome().getTargetValue());
  }

  @Test
  void shouldReturn400WhenVersionsFromDifferentSubjectPlans() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher6", "teacher6@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject1 = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    Subject subject2 = subjectRepository.save(SubjectTestBuilder.minimal("Physics"));

    SubjectPlan subjectPlan1 = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject1, 2024, Grade.FIRST));
    SubjectPlan subjectPlan2 = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject2, 2024, Grade.FIRST));

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.minimal(subjectPlan1, teacher));
    SubjectPlanVersion target = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.minimal(subjectPlan2, teacher));

    // When & Then
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", target.getId())
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isBadRequest();
  }

  @Test
  void shouldReturn404WhenVersionNotFound() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher7", "teacher7@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.minimal(subjectPlan, teacher));

    // When & Then
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", "nonexistent-id")
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isNotFound();
  }

  @Test
  void shouldReturnCorrectSummaryWithMixedChanges() {
    // Given
    User teacher = userRepository.save(
        UserTestBuilder.customUser("teacher8", "teacher8@example.com", "password123",
            Set.of(UserRole.TEACHER)));

    Subject subject = subjectRepository.save(SubjectTestBuilder.minimal("Math"));
    SubjectPlan subjectPlan = subjectPlanRepository.save(
        SubjectPlanTestBuilder.withParams(subject, 2024, Grade.FIRST));

    List<MonthlyPlan> sourcePlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Sep desc")
            .outcome("Sep outcome")
            .topics(List.of(
                Topic.builder().title("Unchanged Topic").estimatedLessons(4).build(),
                Topic.builder().title("Modified Topic").estimatedLessons(4).build(),
                Topic.builder().title("Removed Topic").estimatedLessons(2).build()
            ))
            .build(),
        MonthlyPlan.builder()
            .month(SchoolMonth.OCTOBER)
            .description("Oct desc")
            .outcome("Oct outcome")
            .topics(List.of(
                Topic.builder().title("Oct Topic").estimatedLessons(6).build()
            ))
            .build()
    );

    List<MonthlyPlan> targetPlans = List.of(
        MonthlyPlan.builder()
            .month(SchoolMonth.SEPTEMBER)
            .description("Sep desc changed")
            .outcome("Sep outcome")
            .topics(List.of(
                Topic.builder().title("Unchanged Topic").estimatedLessons(4).build(),
                Topic.builder().title("Modified Topic").estimatedLessons(8).build(),
                Topic.builder().title("Added Topic").estimatedLessons(3).build()
            ))
            .build(),
        MonthlyPlan.builder()
            .month(SchoolMonth.OCTOBER)
            .description("Oct desc")
            .outcome("Oct outcome")
            .topics(List.of(
                Topic.builder().title("Oct Topic").estimatedLessons(6).build()
            ))
            .build()
    );

    SubjectPlanVersion source = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, sourcePlans));
    SubjectPlanVersion target = subjectPlanVersionRepository.save(
        SubjectPlanVersionTestBuilder.withMonthlyPlans(subjectPlan, teacher, targetPlans));

    // When
    VersionComparisonDto response = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/subject-plan-version/compare")
            .queryParam("sourceVersionId", source.getId())
            .queryParam("targetVersionId", target.getId())
            .build())
        .header(AUTHORIZATION, getTokenForUser(teacher))
        .exchange()
        .expectStatus().isOk()
        .expectBody(VersionComparisonDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(response);
    Assertions.assertEquals(1, response.getSummary().getTotalMonthsWithChanges());
    Assertions.assertEquals(1, response.getSummary().getTopicsAdded());
    Assertions.assertEquals(1, response.getSummary().getTopicsRemoved());
    Assertions.assertEquals(1, response.getSummary().getTopicsModified());
    Assertions.assertEquals(2, response.getSummary().getTopicsUnchanged());
  }
}

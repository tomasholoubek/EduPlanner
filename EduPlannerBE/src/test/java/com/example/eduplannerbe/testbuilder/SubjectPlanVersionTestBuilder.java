package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.SchoolMonth;
import com.example.eduplannerbe.enums.Status;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Test builder for SubjectPlanVersion entity.
 *
 * Provides convenient methods to create SubjectPlanVersion instances for testing.
 */
public class SubjectPlanVersionTestBuilder {

  /**
   * Creates a minimal SubjectPlanVersion with all required fields for database persistence.
   *
   * @param subjectPlan the subject plan (must be persisted first)
   * @param createdBy the user who created the version (must be persisted first)
   * @return SubjectPlanVersion with basic data
   */
  public static SubjectPlanVersion minimal(SubjectPlan subjectPlan, User createdBy) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Creates a SubjectPlanVersion with specific status.
   *
   * @param subjectPlan the subject plan
   * @param createdBy the creator
   * @param status the status
   * @return SubjectPlanVersion with specified status
   */
  public static SubjectPlanVersion withStatus(SubjectPlan subjectPlan, User createdBy, Status status) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(status)
        .approved(status == Status.APPROVED)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Creates a SubjectPlanVersion with specific label.
   *
   * @param subjectPlan the subject plan
   * @param createdBy the creator
   * @param label the version label
   * @return SubjectPlanVersion with specified label
   */
  public static SubjectPlanVersion withLabel(SubjectPlan subjectPlan, User createdBy, String label) {
    return SubjectPlanVersion.builder()
        .label(label)
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Creates an approved SubjectPlanVersion.
   *
   * @param subjectPlan the subject plan
   * @param createdBy the creator
   * @return Approved SubjectPlanVersion
   */
  public static SubjectPlanVersion approved(SubjectPlan subjectPlan, User createdBy) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.APPROVED)
        .approved(true)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Creates a draft SubjectPlanVersion.
   *
   * @param subjectPlan the subject plan
   * @param createdBy the creator
   * @return Draft SubjectPlanVersion
   */
  public static SubjectPlanVersion draft(SubjectPlan subjectPlan, User createdBy) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Creates a SubjectPlanVersion with custom monthly plans.
   *
   * @param subjectPlan the subject plan
   * @param createdBy the creator
   * @param monthlyPlans the list of monthly plans
   * @return SubjectPlanVersion with specified monthly plans
   */
  public static SubjectPlanVersion withMonthlyPlans(SubjectPlan subjectPlan, User createdBy,
                                                     List<MonthlyPlan> monthlyPlans) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(monthlyPlans)
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Creates default monthly plans for testing purposes.
   *
   * @return List of monthly plans with basic topics
   */
  private static List<MonthlyPlan> createDefaultMonthlyPlans() {
    List<MonthlyPlan> monthlyPlans = new ArrayList<>();

    monthlyPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .topics(List.of(
            Topic.builder()
                .title("Introduction to the subject")
                .estimatedLessons(4)
                .build()
        ))
        .description("Basic introduction and orientation")
        .outcome("Students understand basic concepts")
        .build());

    monthlyPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .topics(List.of(
            Topic.builder()
                .title("Fundamental principles")
                .estimatedLessons(8)
                .build()
        ))
        .description("Core principles and theories")
        .outcome("Students can apply fundamental principles")
        .build());

    return monthlyPlans;
  }

  /**
   * Creates a single MonthlyPlan for testing.
   *
   * @param month the school month
   * @param topicTitle the topic title
   * @param estimatedLessons the estimated lessons
   * @return MonthlyPlan instance
   */
  public static MonthlyPlan createMonthlyPlan(SchoolMonth month, String topicTitle, Integer estimatedLessons) {
    return MonthlyPlan.builder()
        .month(month)
        .topics(List.of(
            Topic.builder()
                .title(topicTitle)
                .estimatedLessons(estimatedLessons)
                .build()
        ))
        .description("Test description")
        .outcome("Test outcome")
        .build();
  }
}

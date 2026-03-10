package com.example.eduplannerbe.exception;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum EduPlannerErrorKey {
  GENERIC_ERROR("genericError"),
  ENTITY_NOT_FOUND("entity.notFound"),
  VALIDATION_FAILED("entity.notValid"),

  SUBJECT_ALREADY_EXISTS("subject.alreadyExists"),
  SUBJECT_ACCESS_DENIED("subject.accessDenied"),

  SUBJECT_PLAN_ALREADY_EXISTS("subjectPlan.alreadyExists"),
  SUBJECT_PLAN_YEAR_INVALID("subjectPlan.yearInvalid"),

  USER_ALREADY_EXISTS("user.alreadyExists"),
  INVALID_CREDENTIALS("auth.invalidCredentials"),
  INCORRECT_PASSWORD("auth.incorrectPassword"),
  PASSWORD_MISMATCH("auth.passwordMismatch"),

  PLAN_NOT_IN_DRAFT_STATUS("plan.notInDraftStatus"),
  PLAN_NOT_IN_PENDING_STATUS("plan.notInPendingStatus"),
  PLAN_ALREADY_APPROVED("plan.alreadyApproved"),
  PLAN_NOT_OWNED_BY_USER("plan.notOwnedByUser"),
  PLAN_CANNOT_EDIT_APPROVED("plan.cannotEditApproved"),

  VERSIONS_NOT_SAME_PLAN("versions.notSamePlan"),

  PLAN_MONTHLY_PLANS_EMPTY("plan.monthlyPlansEmpty"),
  PLAN_MONTHLY_PLAN_WITHOUT_TOPICS("plan.monthlyPlanWithoutTopics"),

  CURRICULUM_NOT_FOUND("curriculum.notFound"),
  CURRICULUM_ENTRY_NOT_FOUND("curriculum.entryNotFound");

  private static final String ERROR_KEY_PREFIX = "be.error.";

  private final String key;

  @JsonValue
  public String getKey() {
    return ERROR_KEY_PREFIX + key;
  }
}

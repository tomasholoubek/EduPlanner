package com.example.eduplannerbe.exception;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum EduPlannerErrorKey {
  GENERIC_ERROR("genericError"),
  ENTITY_NOT_FOUND("entity.notFound"),
  VALIDATION_FAILED("entity.notValid"),

  SUBJECT_ALREADY_EXISTS("subject.alreadyExists"),

  SUBJECT_PLAN_ALREADY_EXISTS("subjectPlan.alreadyExists"),
  SUBJECT_PLAN_YEAR_INVALID("subjectPlan.yearInvalid"),

  USER_ALREADY_EXISTS("user.alreadyExists");

  private static final String ERROR_KEY_PREFIX = "be.error.";

  private final String key;

  @JsonValue
  public String getKey() {
    return ERROR_KEY_PREFIX + key;
  }
}

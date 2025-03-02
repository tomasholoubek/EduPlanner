package com.example.eduplannerbe.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Custom exception class that extends {@link ResponseStatusException}. This exception is used to
 * represent errors in the EduPlanner application, with support for additional error information and
 * an error key.
 */
@Getter
public class EduPlannerException extends ResponseStatusException {

  private final String errorKey;

  /**
   * Constructor to create an {@link EduPlannerException} with the provided HTTP status, error key,
   * and error message.
   *
   * @param httpStatus The HTTP status to return with the exception.
   * @param errorKey   The error key representing a specific error type.
   * @param message    The error message to include with the exception.
   */
  public EduPlannerException(HttpStatus httpStatus, EduPlannerErrorKey errorKey, String message) {
    super(httpStatus, message);
    this.errorKey = errorKey.getKey();
  }
}

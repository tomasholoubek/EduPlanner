package com.example.eduplannerbe.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Centralized exception handling using {@link EduPlannerException}.
 */
@ControllerAdvice
@Slf4j
public class EduPlannerExceptionHandler {

  private static final String TIMESTAMP = "timestamp";
  private static final String PATH = "path";
  private static final String STATUS_CODE = "statusCode";
  private static final String STATUS_DESCRIPTION = "statusDescription";
  private static final String ERROR_KEY = "errorKey";
  private static final String MESSAGE = "message";
  private static final String VIOLATIONS = "violations";

  /**
   * This method will handle all EduPlannerExceptions thrown from the application.
   *
   * @param eduPlannerException The EduPlannerException that was thrown.
   * @param request             The HttpServletRequest object for the incoming request.
   * @return ResponseEntity with error information and HTTP status.
   */
  @ExceptionHandler(EduPlannerException.class)
  public ResponseEntity<Map<String, Object>> handleEduPlannerException(
      EduPlannerException eduPlannerException, HttpServletRequest request) {

    log.error("EduPlanner exception occurred: {}", eduPlannerException.getMessage(),
        eduPlannerException);
    return new ResponseEntity<>(
        createResponseBody(eduPlannerException, request, eduPlannerException.getStatusCode()),
        eduPlannerException.getStatusCode());
  }

  /**
   * This method will handle all MethodArgumentNotValidExceptions thrown from the application.
   *
   * @param exception The MethodArgumentNotValidException that was thrown.
   * @param request   The HttpServletRequest object for the incoming request.
   * @return ResponseEntity with error information and HTTP status.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValidException(
      MethodArgumentNotValidException exception, HttpServletRequest request) {

    log.error("Validation exception occurred: {}", exception.getMessage(), exception);

    Map<String, Object> body = createBasicResponseBody(request, HttpStatus.BAD_REQUEST);
    body.put(ERROR_KEY, EduPlannerErrorKey.VALIDATION_FAILED);

    // Adding validation errors to the response body
    Map<String, String> violations = new HashMap<>();
    for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
      violations.put(fieldError.getField(), fieldError.getDefaultMessage());
    }
    body.put(VIOLATIONS, violations);

    return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
  }

  /**
   * Helper method to create the response body from the EduPlannerException.
   *
   * @param exception      The EduPlannerException object containing error details.
   * @param request        The HttpServletRequest object.
   * @param httpStatusCode The HTTP status code to include in the response.
   * @return A Map containing the response body with error details.
   */
  private Map<String, Object> createResponseBody(EduPlannerException exception,
      HttpServletRequest request, HttpStatusCode httpStatusCode) {

    Map<String, Object> body = createBasicResponseBody(request, httpStatusCode);

    // Adding the specific details from the exception to the response
    body.put(ERROR_KEY, exception.getErrorKey());
    body.put(MESSAGE, exception.getReason());

    return body;
  }

  private Map<String, Object> createBasicResponseBody(HttpServletRequest request,
      HttpStatusCode httpStatusCode) {

    Map<String, Object> body = new HashMap<>();
    body.put(TIMESTAMP, new Date());
    body.put(PATH, request.getRequestURI());
    body.put(STATUS_CODE, httpStatusCode.value());
    body.put(STATUS_DESCRIPTION, httpStatusCode);
    return body;
  }
}

package com.example.eduplannerbe.logging;

import java.util.Arrays;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class EduPlannerLogger {

  @Pointcut("execution(* com.example.eduplannerbe.controller..*(..))")
  public void controllerMethods() {
  }

  //TODO: fix error logging, it logs null cause
  @AfterThrowing(pointcut = "controllerMethods()", throwing = "error")
  public void logControllerError(JoinPoint joinPoint, Throwable error) {
    String className = joinPoint.getTarget().getClass().getSimpleName();
    String methodName = joinPoint.getSignature().getName();
    String username = getLoggedUsername();

    log.error("EXCEPTION from user '{}' in {}.{}() with cause: {}", username, className,
        methodName, Objects.nonNull(error.getCause()) ? error.getMessage() : "null");
  }

  @Around("controllerMethods()")
  public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
    String className = joinPoint.getTarget().getClass().getSimpleName();
    String methodName = joinPoint.getSignature().getName();
    String args = Arrays.toString(joinPoint.getArgs());
    String username = getLoggedUsername();

    log.info("REQUEST from user '{}' - {}.{}() with argument(s): {}", username, className,
        methodName,
        args);
    Object result = joinPoint.proceed();
    log.info("RESPONSE to user '{}' - {}.{}() with result: {}", username, className,
        methodName, result);

    return result;
  }

  String getLoggedUsername() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.isAuthenticated()) {
      return authentication.getName();
    }
    return "unknown";
  }
}
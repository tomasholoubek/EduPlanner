package com.example.eduplannerbe.service;

import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.util.AuthUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class SubjectAccessValidator {

  public void validateSubjectAccess(String subjectId) {
    if (!AuthUtil.isCurrentUserTeacher()) {
      return;
    }

    if (!AuthUtil.getCurrentUserSubjectIds().contains(subjectId)) {
      throw new EduPlannerException(HttpStatus.FORBIDDEN, EduPlannerErrorKey.SUBJECT_ACCESS_DENIED,
          "Access to subject " + subjectId + " is denied");
    }
  }
}

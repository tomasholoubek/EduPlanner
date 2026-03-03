package com.example.eduplannerbe.service.validator;

import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import java.time.Year;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanValidator {

  private final SubjectPlanRepository subjectPlanRepository;

  public void validateCreate(SubjectPlan subjectPlan) {
    validateSchoolYear(subjectPlan);
    validateUniqueness(subjectPlan);
  }

  private void validateSchoolYear(SubjectPlan subjectPlan) {
    if (subjectPlan.getSchoolYear() < Year.now().getValue()) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.SUBJECT_PLAN_YEAR_INVALID,
          "Cannot create a subject plan for a past school year");
    }
  }

  private void validateUniqueness(SubjectPlan subjectPlan) {
    boolean exists = subjectPlanRepository.existsBySubjectIdAndSchoolYearAndGrade(
        subjectPlan.getSubject().getId(),
        subjectPlan.getSchoolYear(),
        subjectPlan.getGrade());

    if (exists) {
      throw new EduPlannerException(HttpStatus.CONFLICT,
          EduPlannerErrorKey.SUBJECT_PLAN_ALREADY_EXISTS,
          "Subject plan for this subject, school year, and grade already exists");
    }
  }
}

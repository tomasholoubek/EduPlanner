package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import java.time.Year;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectPlanService {

  private final SubjectPlanRepository subjectPlanRepository;
  private final SubjectPlanVersionRepository subjectPlanVersionRepository;

  public SubjectPlan createSubjectPlan(SubjectPlan subjectPlan) {
    if (subjectPlan.getSchoolYear() < Year.now().getValue()) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.SUBJECT_PLAN_YEAR_INVALID,
          "Cannot create a subject plan for a past school year");
    }
    return subjectPlanRepository.save(subjectPlan);
  }

  public SubjectPlan getSubjectPlanById(String id) {
    return subjectPlanRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan with id " + id + " not found"));
  }

  public List<SubjectPlan> getSubjectPlansBySubjectIdAndSchoolYear(String subjectId,
      Integer schoolYear) {
    return subjectPlanRepository.findBySubjectIdAndSchoolYear(subjectId, schoolYear);
  }

  @Transactional
  public void deleteSubjectPlan(String id) {
    subjectPlanRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan with id " + id + " not found"));
    subjectPlanVersionRepository.deleteAllBySubjectPlanId(id);
    subjectPlanRepository.deleteById(id);
  }
}
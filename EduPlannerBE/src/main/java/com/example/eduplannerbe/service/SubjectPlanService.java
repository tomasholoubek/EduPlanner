package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.service.validator.SubjectPlanValidator;
import com.example.eduplannerbe.util.AuthUtil;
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
  private final SubjectPlanValidator subjectPlanValidator;
  private final SubjectAccessValidator subjectAccessValidator;
  private final CurriculumService curriculumService;

  public List<SubjectPlan> getAllSubjectPlans() {
    if (AuthUtil.isCurrentUserTeacher()) {
      List<String> subjectIds = AuthUtil.getCurrentUserSubjectIds();
      return subjectPlanRepository.findBySubjectIdIn(subjectIds);
    }
    return subjectPlanRepository.findAll();
  }

  public SubjectPlan createSubjectPlan(SubjectPlan subjectPlan) {
    subjectPlanValidator.validateCreate(subjectPlan);
    subjectAccessValidator.validateSubjectAccess(subjectPlan.getSubject().getId());
    if (AuthUtil.isCurrentUserTeacher()) {
      curriculumService.validateEntryInCurriculum(
          subjectPlan.getSubject().getId(),
          subjectPlan.getSchoolYear(),
          subjectPlan.getGrade()
      );
    }
    return subjectPlanRepository.save(subjectPlan);
  }

  public SubjectPlan getSubjectPlanById(String id) {
    SubjectPlan subjectPlan = subjectPlanRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan with id " + id + " not found"));
    subjectAccessValidator.validateSubjectAccess(subjectPlan.getSubject().getId());
    return subjectPlan;
  }

  public List<SubjectPlan> getSubjectPlansBySubjectIdAndSchoolYear(String subjectId,
      Integer schoolYear) {
    subjectAccessValidator.validateSubjectAccess(subjectId);
    return subjectPlanRepository.findBySubjectIdAndSchoolYear(subjectId, schoolYear);
  }

  @Transactional
  public void deleteSubjectPlan(String id) {
    SubjectPlan subjectPlan = subjectPlanRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan with id " + id + " not found"));
    subjectAccessValidator.validateSubjectAccess(subjectPlan.getSubject().getId());
    subjectPlanVersionRepository.deleteAllBySubjectPlanId(id);
    subjectPlanRepository.deleteById(id);
  }
}
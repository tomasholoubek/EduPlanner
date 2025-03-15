package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubjectPlanVersionService {

  private final SubjectPlanVersionRepository subjectPlanVersionRepository;
  private final SubjectPlanService subjectPlanService;

  public SubjectPlanVersion createSubjectPlanVersion(SubjectPlanVersion subjectPlanVersion) {
    SubjectPlan subjectPlan = subjectPlanService.getSubjectPlanById(
        subjectPlanVersion.getSubjectPlan().getId());
    subjectPlanVersion.setSubjectPlan(subjectPlan);
    return subjectPlanVersionRepository.save(subjectPlanVersion);
  }

  public SubjectPlanVersion getSubjectPlanVersionById(String id) {
    return subjectPlanVersionRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan version with id " + id + " not found"));
  }

  public List<SubjectPlanVersion> getAllSubjectPlanVersionsBySubjectPlanId(String subjectPlanId) {
    return subjectPlanVersionRepository.findBySubjectPlanId(subjectPlanId);
  }

  public void deleteSubjectPlanVersion(String id) {
    subjectPlanVersionRepository.deleteById(id);
  }
}

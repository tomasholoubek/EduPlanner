package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.subjectplan.SubjectPlanDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.mapper.SubjectPlanMapper;
import com.example.eduplannerbe.service.SubjectPlanService;
import com.example.eduplannerbe.service.SubjectService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanFacade {

  private final SubjectPlanService service;
  private final SubjectService subjectService;
  private final SubjectPlanMapper mapper;

  public List<SubjectPlanDto> getAllSubjectPlans() {
    return service.getAllSubjectPlans().stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public SubjectPlanDto createSubjectPlan(String subjectId, Integer schoolYear, Grade grade) {
    Subject subject = subjectService.getSubjectById(subjectId);
    SubjectPlan entity = SubjectPlan.builder()
        .subject(subject)
        .schoolYear(schoolYear)
        .grade(grade)
        .build();
    return mapper.mapToDto(service.createSubjectPlan(entity));
  }

  public SubjectPlanDto getSubjectPlanById(String id) {
    return mapper.mapToDto(service.getSubjectPlanById(id));
  }

  public List<SubjectPlanDto> getAllSubjectPlansBySubjectIdAndSchoolYear(String subjectId,
      Integer schoolYear) {
    return service.getSubjectPlansBySubjectIdAndSchoolYear(subjectId, schoolYear)
        .stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public void deleteSubjectPlan(String id) {
    service.deleteSubjectPlan(id);
  }
}

package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.SubjectPlanDto;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.mapper.SubjectPlanMapper;
import com.example.eduplannerbe.service.SubjectPlanService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanFacade {

  private final SubjectPlanService subjectPlanService;
  private final SubjectPlanMapper mapper;

  public SubjectPlanDto createSubjectPlan(SubjectPlanDto subjectPlanDto) {
    SubjectPlan entity = mapper.mapToEntity(subjectPlanDto);
    return mapper.mapToDto(subjectPlanService.createSubjectPlan(entity));
  }

  public SubjectPlanDto getSubjectPlanById(String id) {
    return mapper.mapToDto(subjectPlanService.getSubjectPlanById(id));
  }

  public List<SubjectPlanDto> getAllSubjectPlansBySubjectIdAndSchoolYear(String subjectId,
      Integer schoolYear) {
    return subjectPlanService.getSubjectPlansBySubjectIdAndSchoolYear(subjectId, schoolYear)
        .stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public void deleteSubjectPlan(String id) {
    subjectPlanService.deleteSubjectPlan(id);
  }
}

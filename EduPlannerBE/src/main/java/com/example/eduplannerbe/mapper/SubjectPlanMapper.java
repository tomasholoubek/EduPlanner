package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.subjectplan.SubjectPlanDto;
import com.example.eduplannerbe.entity.SubjectPlan;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanMapper {

  private final SubjectMapper subjectMapper;

  public SubjectPlanDto mapToDto(SubjectPlan subjectPlan) {
    if (Objects.isNull(subjectPlan)) {
      return null;
    }

    return SubjectPlanDto.builder()
        .id(subjectPlan.getId())
        .schoolYear(subjectPlan.getSchoolYear())
        .subject(subjectMapper.mapToDto(subjectPlan.getSubject()))
        .grade(subjectPlan.getGrade())
        .build();
  }

  public SubjectPlan mapToEntity(SubjectPlanDto subjectPlanDto) {
    if (Objects.isNull(subjectPlanDto)) {
      return null;
    }

    SubjectPlan subjectPlan = new SubjectPlan();
    subjectPlan.setId(subjectPlanDto.getId());
    subjectPlan.setSchoolYear(subjectPlanDto.getSchoolYear());
    subjectPlan.setSubject(subjectMapper.mapToEntity(subjectPlanDto.getSubject()));
    subjectPlan.setGrade(subjectPlanDto.getGrade());
    return subjectPlan;
  }
}
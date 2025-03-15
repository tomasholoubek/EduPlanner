package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.SubjectPlanVersionDto;
import com.example.eduplannerbe.mapper.SubjectPlanVersionMapper;
import com.example.eduplannerbe.service.SubjectPlanVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanVersionFacade {

  private final SubjectPlanVersionService service;
  private final SubjectPlanVersionMapper mapper;

  public SubjectPlanVersionDto getSubjectPlanVersionDtoById(String id) {
    return mapper.mapToDto(service.getSubjectPlanVersionById(id));
  }
}

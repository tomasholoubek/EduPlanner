package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.service.SubjectPlanVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanVersionFacade {

  private final SubjectPlanVersionService subjectPlanVersionService;
  private final SubjectPlanVersionMapper mapper;

  public SubjectPlanVersionDto getSubjectPlanVersionDtoById(String id) {

  }
}

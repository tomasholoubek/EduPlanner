package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.subject.SubjectDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.mapper.SubjectMapper;
import com.example.eduplannerbe.service.SubjectService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectFacade {

  private final SubjectService service;
  private final SubjectMapper mapper;

  public SubjectDto createSubject(SubjectDto subjectDto) {
    Subject entity = mapper.mapToEntity(subjectDto);
    entity.setId(null);
    return mapper.mapToDto(service.createSubject(entity));
  }

  public SubjectDto updateSubject(String id, SubjectDto subjectDto) {
    Subject entity = mapper.mapToEntity(subjectDto);
    entity.setId(id);
    return mapper.mapToDto(service.updateSubject(entity));
  }

  public List<SubjectDto> getAllSubjects() {
    return service.getAllSubjects().stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public SubjectDto getSubjectById(String id) {
    return mapper.mapToDto(service.getSubjectById(id));
  }
}

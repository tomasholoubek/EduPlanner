package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.SubjectDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.mapper.SubjectMapper;
import com.example.eduplannerbe.service.SubjectService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectFacade {

  private final SubjectService subjectService;
  private final SubjectMapper mapper;

  public SubjectDto createSubject(SubjectDto subjectDto) {
    Subject entity = mapper.mapToEntity(subjectDto);
    entity.setId(null);
    return mapper.mapToDto(subjectService.createSubject(entity));
  }

  public SubjectDto updateSubject(String id, SubjectDto subjectDto) {
    Subject entity = mapper.mapToEntity(subjectDto);
    entity.setId(id);
    return mapper.mapToDto(subjectService.updateSubject(entity));
  }

  public List<SubjectDto> getAllSubjects() {
    return subjectService.getAllSubjects().stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public SubjectDto getSubjectById(String id) {
    return mapper.mapToDto(subjectService.getSubjectById(id));
  }
}

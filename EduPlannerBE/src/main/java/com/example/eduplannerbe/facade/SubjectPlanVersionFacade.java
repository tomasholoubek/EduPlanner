package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.SubjectPlanVersionCreateDto;
import com.example.eduplannerbe.dto.SubjectPlanVersionDto;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.mapper.SubjectPlanVersionMapper;
import com.example.eduplannerbe.service.SubjectPlanVersionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanVersionFacade {

  private final SubjectPlanVersionService service;
  private final SubjectPlanVersionMapper mapper;

  public SubjectPlanVersionDto createSubjectPlanVersion(
      SubjectPlanVersionCreateDto subjectPlanVersionCreateDto) {
    SubjectPlanVersion entity = mapper.mapToEntity(subjectPlanVersionCreateDto);
    entity.setId(null);
    return mapper.mapToDto(service.createSubjectPlanVersion(entity));
  }

  public SubjectPlanVersionDto getSubjectPlanVersionDtoById(String id) {
    return mapper.mapToDto(service.getSubjectPlanVersionById(id));
  }

  public List<SubjectPlanVersionDto> getAllSubjectPlanVersionsBySubjectPlanId(
      String subjectPlanId) {
    return service.getAllSubjectPlanVersionsBySubjectPlanId(subjectPlanId).stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public void deleteSubjectPlanVersion(String id) {
    service.deleteSubjectPlanVersion(id);
  }
}

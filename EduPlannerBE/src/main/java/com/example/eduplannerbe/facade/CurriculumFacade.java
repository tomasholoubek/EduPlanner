package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.curriculum.CurriculumCompletionDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumEntryDto;
import com.example.eduplannerbe.mapper.CurriculumMapper;
import com.example.eduplannerbe.service.CurriculumService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurriculumFacade {

  private final CurriculumService service;
  private final CurriculumMapper mapper;

  public CurriculumDto getCurriculumByYear(Integer year) {
    return service.getCurriculumByYear(year)
        .map(mapper::mapToDto)
        .orElse(null);
  }

  public CurriculumDto upsertCurriculum(Integer year, List<CurriculumEntryDto> entries) {
    return mapper.mapToDto(service.upsertCurriculum(year, entries));
  }

  public CurriculumCompletionDto getCompletionStatus(Integer year) {
    return service.getCompletionStatus(year);
  }
}

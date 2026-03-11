package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.curriculum.CurriculumDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumEntryDto;
import com.example.eduplannerbe.entity.Curriculum;
import com.example.eduplannerbe.entity.CurriculumEntry;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class CurriculumMapper {

  public CurriculumDto mapToDto(Curriculum curriculum) {
    if (Objects.isNull(curriculum)) {
      return null;
    }

    List<CurriculumEntryDto> entryDtos = Objects.isNull(curriculum.getEntries())
        ? Collections.emptyList()
        : curriculum.getEntries().stream()
            .map(this::mapEntryToDto)
            .toList();

    return CurriculumDto.builder()
        .id(curriculum.getId())
        .schoolYear(curriculum.getSchoolYear())
        .entries(entryDtos)
        .build();
  }

  private CurriculumEntryDto mapEntryToDto(CurriculumEntry entry) {
    return CurriculumEntryDto.builder()
        .subjectId(entry.getSubjectId())
        .grade(entry.getGrade())
        .build();
  }
}

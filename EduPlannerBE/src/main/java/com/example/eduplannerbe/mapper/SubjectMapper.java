package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.subject.SubjectDto;
import com.example.eduplannerbe.entity.Subject;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Mapper class responsible for converting between {@link Subject} entities and {@link SubjectDto}
 * DTOs.
 */
@Component
public class SubjectMapper {

  /**
   * Converts a {@link SubjectDto} to a {@link Subject} entity.
   *
   * @param subjectDto The DTO to be converted.
   * @return A {@link Subject} entity with values copied from the DTO, or {@code null} if the input
   * is null.
   */
  public Subject mapToEntity(SubjectDto subjectDto) {
    if (Objects.isNull(subjectDto)) {
      return null;
    }
    return Subject.builder()
        .id(subjectDto.getId())
        .name(subjectDto.getName())
        .grades(subjectDto.getGrades())
        .build();
  }

  /**
   * Converts a {@link Subject} entity to a {@link SubjectDto}.
   *
   * @param subject The entity to be converted.
   * @return A {@link SubjectDto} with values copied from the entity, or {@code null} if the input
   * is null.
   */
  public SubjectDto mapToDto(Subject subject) {
    if (Objects.isNull(subject)) {
      return null;
    }
    return SubjectDto.builder()
        .id(subject.getId())
        .name(subject.getName())
        .grades(subject.getGrades())
        .build();
  }
}

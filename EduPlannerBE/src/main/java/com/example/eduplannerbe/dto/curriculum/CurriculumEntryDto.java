package com.example.eduplannerbe.dto.curriculum;

import com.example.eduplannerbe.enums.Grade;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurriculumEntryDto {

  private String subjectId;

  private Grade grade;
}

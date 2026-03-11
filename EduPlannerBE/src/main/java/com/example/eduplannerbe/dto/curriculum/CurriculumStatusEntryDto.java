package com.example.eduplannerbe.dto.curriculum;

import com.example.eduplannerbe.enums.CurriculumEntryStatus;
import com.example.eduplannerbe.enums.Grade;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurriculumStatusEntryDto {

  private String subjectId;

  private String subjectName;

  private Grade grade;

  private CurriculumEntryStatus status;

  private String approvedVersionId;
}

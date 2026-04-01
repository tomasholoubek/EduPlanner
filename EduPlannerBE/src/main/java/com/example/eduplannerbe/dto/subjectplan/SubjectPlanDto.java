package com.example.eduplannerbe.dto.subjectplan;

import com.example.eduplannerbe.dto.subject.SubjectDto;
import com.example.eduplannerbe.enums.Grade;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectPlanDto {

  private String id;

  private Integer schoolYear;

  @NotNull
  private SubjectDto subject;

  private Grade grade;
}

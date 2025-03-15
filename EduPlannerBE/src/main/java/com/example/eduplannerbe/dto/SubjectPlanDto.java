package com.example.eduplannerbe.dto;

import com.example.eduplannerbe.enums.Grade;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectPlanDto {

  private String id;

  private Integer schoolYear;

  private SubjectDto subject;

  private Grade grade;
}

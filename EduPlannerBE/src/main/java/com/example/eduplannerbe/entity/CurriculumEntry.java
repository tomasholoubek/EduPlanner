package com.example.eduplannerbe.entity;

import com.example.eduplannerbe.enums.Grade;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurriculumEntry {

  private String subjectId;

  private Grade grade;
}

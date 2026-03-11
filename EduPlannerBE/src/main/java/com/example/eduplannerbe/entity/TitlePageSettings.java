package com.example.eduplannerbe.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TitlePageSettings {

  private String title;
  private String subtitle;
  private String author;
  private String school;
  private String schoolYear;
  private String additionalInfo;
}

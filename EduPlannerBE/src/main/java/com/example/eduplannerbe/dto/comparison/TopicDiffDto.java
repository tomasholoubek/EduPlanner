package com.example.eduplannerbe.dto.comparison;

import com.example.eduplannerbe.enums.ChangeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicDiffDto {

  private ChangeType changeType;
  private String title;
  private Integer sourceEstimatedLessons;
  private Integer targetEstimatedLessons;
}

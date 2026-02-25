package com.example.eduplannerbe.dto.comparison;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComparisonSummaryDto {

  private int totalMonthsWithChanges;
  private int topicsAdded;
  private int topicsRemoved;
  private int topicsModified;
  private int topicsUnchanged;
}

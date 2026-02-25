package com.example.eduplannerbe.dto.comparison;

import com.example.eduplannerbe.enums.Status;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionComparisonDto {

  private String sourceVersionId;
  private String sourceVersionLabel;
  private Status sourceVersionStatus;
  private String targetVersionId;
  private String targetVersionLabel;
  private Status targetVersionStatus;
  private String subjectPlanId;
  private List<MonthlyPlanDiffDto> monthlyPlanDiffs;
  private ComparisonSummaryDto summary;
}

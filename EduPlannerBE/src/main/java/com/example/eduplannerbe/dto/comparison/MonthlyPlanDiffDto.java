package com.example.eduplannerbe.dto.comparison;

import com.example.eduplannerbe.enums.SchoolMonth;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyPlanDiffDto {

  private SchoolMonth month;
  private FieldChangeDto description;
  private FieldChangeDto outcome;
  private List<TopicDiffDto> topicDiffs;
  private boolean hasChanges;
}

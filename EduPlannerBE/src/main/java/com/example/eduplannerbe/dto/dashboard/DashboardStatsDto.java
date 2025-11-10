package com.example.eduplannerbe.dto.dashboard;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsDto {

  private Long totalPlans;
  private Long completedPlans;
  private Long incompletePlans;
}

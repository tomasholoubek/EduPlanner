package com.example.eduplannerbe.dto;

import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.enums.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectPlanVersionDto {

  private String label;

  private Status status;

  private boolean isApproved;

  @Size(min = 10, max = 10, message = "Monthly plans must contain exactly 10 months")
  private List<MonthlyPlan> monthlyPlans;

  @NotNull
  @Valid
  private SubjectPlanDto subjectPlan;
}

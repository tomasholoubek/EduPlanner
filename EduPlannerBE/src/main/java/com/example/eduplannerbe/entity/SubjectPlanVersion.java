package com.example.eduplannerbe.entity;

import com.example.eduplannerbe.enums.Status;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class SubjectPlanVersion extends AbstractEntity {

  private String label;

  private Status status;

  private boolean isApproved;

  private List<MonthlyPlan> monthlyPlans;

  private User createdBy;

  private LocalDateTime createdAt;
}

package com.example.eduplannerbe.dto.subjectplanversion;

import com.example.eduplannerbe.dto.subjectplan.SubjectPlanDto;
import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.enums.Status;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectPlanVersionDto {

  private String id;

  private String label;

  private Status status;

  private Boolean approved;

  private String createdBy;

  private String createdAt;

  private String approvedBy;

  private String approvedAt;

  private String rejectionReason;

  private String approvalComment;

  private String changes;

  private List<MonthlyPlan> monthlyPlans;

  private SubjectPlanDto subjectPlan;
}

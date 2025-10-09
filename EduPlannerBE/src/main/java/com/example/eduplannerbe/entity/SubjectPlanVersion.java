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
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Document(collection = "subject_plan_version")
public class SubjectPlanVersion extends AbstractEntity {

  private String label;

  private Status status;

  private Boolean approved;

  private List<MonthlyPlan> monthlyPlans;

  @DBRef
  private User createdBy;

  private LocalDateTime createdAt;

  @DBRef
  private User approvedBy;

  private LocalDateTime approvedAt;

  private String rejectionReason;

  private String approvalComment;

  private String changes;

  @DBRef
  private SubjectPlan subjectPlan;
}

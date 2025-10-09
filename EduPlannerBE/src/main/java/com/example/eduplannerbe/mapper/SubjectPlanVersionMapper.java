package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.SubjectPlanVersionCreateDto;
import com.example.eduplannerbe.dto.SubjectPlanVersionDto;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanVersionMapper {

  private final SubjectPlanMapper subjectPlanMapper;

  public SubjectPlanVersion mapToEntity(SubjectPlanVersionDto dto) {
    if (Objects.isNull(dto)) {
      return null;
    }
    return SubjectPlanVersion.builder()
        .id(dto.getId())
        .label(dto.getLabel())
        .status(dto.getStatus())
        .approved(dto.getApproved())
        .monthlyPlans(dto.getMonthlyPlans())
        .subjectPlan(subjectPlanMapper.mapToEntity(dto.getSubjectPlan()))
        .build();
  }

  public SubjectPlanVersion mapToEntity(SubjectPlanVersionCreateDto dto) {
    if (Objects.isNull(dto)) {
      return null;
    }
    return SubjectPlanVersion.builder()
        .label(dto.getLabel())
        .status(dto.getStatus())
        .approved(dto.getApproved())
        .monthlyPlans(dto.getMonthlyPlans())
        .subjectPlan(SubjectPlan.builder().id(dto.getSubjectPlanId()).build())
        .build();
  }

  public SubjectPlanVersionDto mapToDto(SubjectPlanVersion entity) {
    if (Objects.isNull(entity)) {
      return null;
    }
    return SubjectPlanVersionDto.builder()
        .id(entity.getId())
        .label(entity.getLabel())
        .status(entity.getStatus())
        .approved(entity.getApproved())
        .monthlyPlans(entity.getMonthlyPlans())
        .subjectPlan(subjectPlanMapper.mapToDto(entity.getSubjectPlan()))
        .createdBy(entity.getCreatedBy() != null ? entity.getCreatedBy().getUsername() : null)
        .createdAt(entity.getCreatedAt() != null ? entity.getCreatedAt().toString() : null)
        .approvedBy(entity.getApprovedBy() != null ? entity.getApprovedBy().getUsername() : null)
        .approvedAt(entity.getApprovedAt() != null ? entity.getApprovedAt().toString() : null)
        .rejectionReason(entity.getRejectionReason())
        .approvalComment(entity.getApprovalComment())
        .changes(entity.getChanges())
        .build();
  }
}
package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.subjectplanversion.SubjectPlanVersionCreateDto;
import com.example.eduplannerbe.dto.subjectplanversion.SubjectPlanVersionDto;
import com.example.eduplannerbe.dto.comparison.VersionComparisonDto;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.mapper.SubjectPlanVersionMapper;
import com.example.eduplannerbe.service.SubjectPlanVersionService;
import com.example.eduplannerbe.service.VersionComparisonService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubjectPlanVersionFacade {

  private final SubjectPlanVersionService service;
  private final SubjectPlanVersionMapper mapper;
  private final VersionComparisonService versionComparisonService;

  public SubjectPlanVersionDto createSubjectPlanVersion(
      SubjectPlanVersionCreateDto subjectPlanVersionCreateDto) {
    SubjectPlanVersion entity = mapper.mapToEntity(subjectPlanVersionCreateDto);
    entity.setId(null);
    return mapper.mapToDto(service.createSubjectPlanVersion(entity));
  }

  public SubjectPlanVersionDto getSubjectPlanVersionDtoById(String id) {
    return mapper.mapToDto(service.getSubjectPlanVersionById(id));
  }

  public List<SubjectPlanVersionDto> getAllSubjectPlanVersionsBySubjectPlanId(
      String subjectPlanId) {
    return service.getAllSubjectPlanVersionsBySubjectPlanId(subjectPlanId).stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public void deleteSubjectPlanVersion(String id) {
    service.deleteSubjectPlanVersion(id);
  }

  public SubjectPlanVersionDto submitForApproval(String id) {
    return mapper.mapToDto(service.submitForApproval(id));
  }

  public SubjectPlanVersionDto withdrawApproval(String id) {
    return mapper.mapToDto(service.withdrawApproval(id));
  }

  public SubjectPlanVersionDto approvePlan(String id, String approvalComment) {
    return mapper.mapToDto(service.approvePlan(id, approvalComment));
  }

  public SubjectPlanVersionDto rejectPlan(String id, String rejectionReason) {
    return mapper.mapToDto(service.rejectPlan(id, rejectionReason));
  }

  public List<SubjectPlanVersionDto> getPendingApprovalPlans() {
    return service.getPendingApprovalPlans().stream()
        .map(mapper::mapToDto)
        .toList();
  }

  public VersionComparisonDto compareVersions(String sourceVersionId, String targetVersionId) {
    return versionComparisonService.compareVersions(sourceVersionId, targetVersionId);
  }
}

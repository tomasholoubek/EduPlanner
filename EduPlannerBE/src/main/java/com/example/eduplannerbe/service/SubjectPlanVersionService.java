package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Status;
import org.springframework.util.CollectionUtils;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.util.AuthUtil;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubjectPlanVersionService {

  private final SubjectPlanVersionRepository subjectPlanVersionRepository;
  private final SubjectPlanService subjectPlanService;

  public SubjectPlanVersion createSubjectPlanVersion(SubjectPlanVersion subjectPlanVersion) {
    // getSubjectPlanById already validates subject access
    SubjectPlan subjectPlan = subjectPlanService.getSubjectPlanById(
        subjectPlanVersion.getSubjectPlan().getId());
    subjectPlanVersion.setSubjectPlan(subjectPlan);

    subjectPlanVersion.setCreatedAt(LocalDateTime.now());
    subjectPlanVersion.setCreatedBy(AuthUtil.getCurrentUser());

    return subjectPlanVersionRepository.save(subjectPlanVersion);
  }

  public SubjectPlanVersion getSubjectPlanVersionById(String id) {
    SubjectPlanVersion version = subjectPlanVersionRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan version with id " + id + " not found"));
    // getSubjectPlanById validates subject access
    subjectPlanService.getSubjectPlanById(version.getSubjectPlan().getId());
    return version;
  }

  public List<SubjectPlanVersion> getAllSubjectPlanVersionsBySubjectPlanId(String subjectPlanId) {
    // getSubjectPlanById validates subject access
    subjectPlanService.getSubjectPlanById(subjectPlanId);
    List<SubjectPlanVersion> versions = subjectPlanVersionRepository.findBySubjectPlanId(subjectPlanId);
    if (AuthUtil.isCurrentUserTeacher()) {
      String currentUserId = AuthUtil.getCurrentUserId();
      return versions.stream()
          .filter(v -> v.getCreatedBy() != null && currentUserId.equals(v.getCreatedBy().getId()))
          .collect(java.util.stream.Collectors.toList());
    }
    return versions;
  }

  public void deleteSubjectPlanVersion(String id) {
    SubjectPlanVersion version = subjectPlanVersionRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan version with id " + id + " not found"));
    // getSubjectPlanById validates subject access
    subjectPlanService.getSubjectPlanById(version.getSubjectPlan().getId());
    subjectPlanVersionRepository.deleteById(id);
  }

  public SubjectPlanVersion submitForApproval(String id) {
    SubjectPlanVersion version = getSubjectPlanVersionById(id);
    User currentUser = AuthUtil.getCurrentUser();

    // Check if user is the author
    if (!version.getCreatedBy().getId().equals(currentUser.getId())) {
      throw new EduPlannerException(HttpStatus.FORBIDDEN, EduPlannerErrorKey.PLAN_NOT_OWNED_BY_USER,
          "You can only submit your own plans");
    }

    // Check if plan is in DRAFT status
    if (version.getStatus() != Status.DRAFT) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.PLAN_NOT_IN_DRAFT_STATUS,
          "Only plans in DRAFT status can be submitted");
    }

    // Check if monthlyPlans is not null/empty
    if (CollectionUtils.isEmpty(version.getMonthlyPlans())) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.PLAN_MONTHLY_PLANS_EMPTY,
          "Plan must have at least one monthly plan");
    }

    // Check if all monthly plans have at least one topic
    boolean hasMonthlyPlanWithoutTopics = version.getMonthlyPlans().stream()
        .anyMatch(mp -> CollectionUtils.isEmpty(mp.getTopics()));
    if (hasMonthlyPlanWithoutTopics) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.PLAN_MONTHLY_PLAN_WITHOUT_TOPICS,
          "All monthly plans must have at least one topic");
    }

    version.setStatus(Status.PENDING);
    return subjectPlanVersionRepository.save(version);
  }

  public SubjectPlanVersion withdrawApproval(String id) {
    SubjectPlanVersion version = getSubjectPlanVersionById(id);
    User currentUser = AuthUtil.getCurrentUser();

    // Check if user is the author
    if (!version.getCreatedBy().getId().equals(currentUser.getId())) {
      throw new EduPlannerException(HttpStatus.FORBIDDEN, EduPlannerErrorKey.PLAN_NOT_OWNED_BY_USER,
          "You can only withdraw your own plans");
    }

    // Check if plan is in PENDING status
    if (version.getStatus() != Status.PENDING) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.PLAN_NOT_IN_PENDING_STATUS,
          "Only plans in PENDING status can be withdrawn");
    }

    version.setStatus(Status.DRAFT);
    return subjectPlanVersionRepository.save(version);
  }

  public SubjectPlanVersion approvePlan(String id, String approvalComment) {
    SubjectPlanVersion version = getSubjectPlanVersionById(id);
    User currentUser = AuthUtil.getCurrentUser();

    // Check if plan is in PENDING status
    if (version.getStatus() != Status.PENDING) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.PLAN_NOT_IN_PENDING_STATUS,
          "Only plans in PENDING status can be approved");
    }

    version.setStatus(Status.APPROVED);
    version.setApproved(true);
    version.setApprovedBy(currentUser);
    version.setApprovedAt(LocalDateTime.now());
    version.setApprovalComment(approvalComment);

    return subjectPlanVersionRepository.save(version);
  }

  public SubjectPlanVersion rejectPlan(String id, String rejectionReason) {
    SubjectPlanVersion version = getSubjectPlanVersionById(id);
    User currentUser = AuthUtil.getCurrentUser();

    // Check if plan is in PENDING status
    if (version.getStatus() != Status.PENDING) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.PLAN_NOT_IN_PENDING_STATUS,
          "Only plans in PENDING status can be rejected");
    }

    version.setStatus(Status.REJECTED);
    version.setApproved(false);
    version.setApprovedBy(currentUser);
    version.setApprovedAt(LocalDateTime.now());
    version.setRejectionReason(rejectionReason);

    return subjectPlanVersionRepository.save(version);
  }

  public List<SubjectPlanVersion> getPendingApprovalPlans() {
    return subjectPlanVersionRepository.findByStatus(Status.PENDING);
  }
}

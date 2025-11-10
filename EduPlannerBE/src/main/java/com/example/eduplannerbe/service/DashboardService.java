package com.example.eduplannerbe.service;

import com.example.eduplannerbe.dto.dashboard.DashboardStatsDto;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Status;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.util.AuthUtil;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

  private final SubjectPlanRepository subjectPlanRepository;
  private final SubjectPlanVersionRepository subjectPlanVersionRepository;

  public DashboardStatsDto getDashboardStats() {
    User currentUser = AuthUtil.getCurrentUser();
    List<SubjectPlan> allPlans = subjectPlanRepository.findAll();

    List<SubjectPlan> filteredPlans = filterPlansByRole(allPlans, currentUser);

    long totalPlans = filteredPlans.size();
    long completedPlans = filteredPlans.stream()
        .filter(this::hasApprovedVersion)
        .count();
    long incompletePlans = totalPlans - completedPlans;

    return DashboardStatsDto.builder()
        .totalPlans(totalPlans)
        .completedPlans(completedPlans)
        .incompletePlans(incompletePlans)
        .build();
  }

  private List<SubjectPlan> filterPlansByRole(List<SubjectPlan> plans, User currentUser) {
    if (currentUser.getRoles().contains(UserRole.TEACHER)
        && !currentUser.getRoles().contains(UserRole.HEADMASTER)
        && !currentUser.getRoles().contains(UserRole.ADMIN)) {
      return plans.stream()
          .filter(plan -> hasVersionCreatedByUser(plan, currentUser))
          .toList();
    }
    return plans;
  }

  private boolean hasVersionCreatedByUser(SubjectPlan plan, User user) {
    List<SubjectPlanVersion> versions = subjectPlanVersionRepository.findBySubjectPlanId(
        plan.getId());
    return versions.stream()
        .anyMatch(version -> Objects.nonNull(version.getCreatedBy())
            && version.getCreatedBy().getId().equals(user.getId()));
  }

  private boolean hasApprovedVersion(SubjectPlan plan) {
    List<SubjectPlanVersion> versions = subjectPlanVersionRepository.findBySubjectPlanId(
        plan.getId());
    return versions.stream()
        .anyMatch(version -> Status.APPROVED.equals(version.getStatus()));
  }
}

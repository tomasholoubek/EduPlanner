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

  /**
   * Vytvoří novou verzi předmětového plánu. Nastaví čas vytvoření a autora dle přihlášeného uživatele.
   *
   * @param subjectPlanVersion verze k vytvoření (musí obsahovat referenci na existující plán)
   * @return uložená verze předmětového plánu
   */
  public SubjectPlanVersion createSubjectPlanVersion(SubjectPlanVersion subjectPlanVersion) {
    // getSubjectPlanById already validates subject access
    SubjectPlan subjectPlan = subjectPlanService.getSubjectPlanById(
        subjectPlanVersion.getSubjectPlan().getId());
    subjectPlanVersion.setSubjectPlan(subjectPlan);

    subjectPlanVersion.setCreatedAt(LocalDateTime.now());
    subjectPlanVersion.setCreatedBy(AuthUtil.getCurrentUser());

    return subjectPlanVersionRepository.save(subjectPlanVersion);
  }

  /**
   * Vrátí verzi předmětového plánu podle ID. Zároveň ověří přístup k nadřazenému plánu.
   *
   * @param id ID verze
   * @return nalezená verze předmětového plánu
   * @throws EduPlannerException pokud verze neexistuje (HTTP 404)
   */
  public SubjectPlanVersion getSubjectPlanVersionById(String id) {
    SubjectPlanVersion version = subjectPlanVersionRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan version with id " + id + " not found"));
    // getSubjectPlanById validates subject access
    subjectPlanService.getSubjectPlanById(version.getSubjectPlan().getId());
    return version;
  }

  /**
   * Vrátí všechny verze daného předmětového plánu. Učitelé vidí pouze vlastní verze.
   *
   * @param subjectPlanId ID předmětového plánu
   * @return seznam verzí; učitelé obdrží pouze verze, které sami vytvořili
   */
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

  /**
   * Smaže verzi předmětového plánu podle ID.
   *
   * @param id ID verze k odstranění
   * @throws EduPlannerException pokud verze neexistuje (HTTP 404)
   */
  public void deleteSubjectPlanVersion(String id) {
    SubjectPlanVersion version = subjectPlanVersionRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan version with id " + id + " not found"));
    // getSubjectPlanById validates subject access
    subjectPlanService.getSubjectPlanById(version.getSubjectPlan().getId());
    subjectPlanVersionRepository.deleteById(id);
  }

  /**
   * Odešle verzi předmětového plánu ke schválení (přechod DRAFT → PENDING).
   * Ověří, že verzi odesílá její autor a že je ve stavu DRAFT.
   * Vyžaduje alespoň jeden měsíční plán a každý měsíční plán musí mít alespoň jedno téma.
   *
   * @param id ID verze
   * @return aktualizovaná verze ve stavu PENDING
   * @throws EduPlannerException pokud uživatel není autorem (HTTP 403), verze není ve stavu DRAFT
   *                             (HTTP 400), nebo plán nemá měsíční plány / témata (HTTP 400)
   */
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

  /**
   * Stáhne verzi předmětového plánu zpět do stavu DRAFT (přechod PENDING → DRAFT).
   * Ověří, že verzi stahuje její autor a že je ve stavu PENDING.
   *
   * @param id ID verze
   * @return aktualizovaná verze ve stavu DRAFT
   * @throws EduPlannerException pokud uživatel není autorem (HTTP 403) nebo verze není ve stavu PENDING (HTTP 400)
   */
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

  /**
   * Schválí verzi předmětového plánu (přechod PENDING → APPROVED).
   * Zaznamená schvalovatele, čas schválení a volitelný komentář.
   *
   * @param id              ID verze
   * @param approvalComment volitelný komentář ke schválení
   * @return aktualizovaná verze ve stavu APPROVED
   * @throws EduPlannerException pokud verze není ve stavu PENDING (HTTP 400)
   */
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

  /**
   * Zamítne verzi předmětového plánu (přechod PENDING → REJECTED).
   * Zaznamená zamítajícího uživatele, čas zamítnutí a důvod zamítnutí.
   *
   * @param id              ID verze
   * @param rejectionReason důvod zamítnutí
   * @return aktualizovaná verze ve stavu REJECTED
   * @throws EduPlannerException pokud verze není ve stavu PENDING (HTTP 400)
   */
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

  /**
   * Vrátí všechny verze předmětových plánů čekající na schválení (stav PENDING).
   *
   * @return seznam verzí ve stavu PENDING
   */
  public List<SubjectPlanVersion> getPendingApprovalPlans() {
    return subjectPlanVersionRepository.findByStatus(Status.PENDING);
  }
}

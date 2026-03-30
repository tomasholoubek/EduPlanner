package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.service.validator.SubjectPlanValidator;
import com.example.eduplannerbe.util.AuthUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectPlanService {

  private final SubjectPlanRepository subjectPlanRepository;
  private final SubjectPlanVersionRepository subjectPlanVersionRepository;
  private final SubjectPlanValidator subjectPlanValidator;
  private final SubjectAccessValidator subjectAccessValidator;
  private final CurriculumService curriculumService;

  /**
   * Vrátí seznam všech předmětových plánů. Učitelé obdrží pouze plány pro předměty, které mají přiřazeny.
   *
   * @return seznam předmětových plánů
   */
  public List<SubjectPlan> getAllSubjectPlans() {
    if (AuthUtil.isCurrentUserTeacher()) {
      List<String> subjectIds = AuthUtil.getCurrentUserSubjectIds();
      return subjectPlanRepository.findBySubjectIdIn(subjectIds);
    }
    return subjectPlanRepository.findAll();
  }

  /**
   * Vytvoří nový předmětový plán. Ověří validitu plánu, přístup k předmětu a pro učitele
   * také existenci záznamu v osnovách pro daný předmět, školní rok a ročník.
   *
   * @param subjectPlan plán k vytvoření
   * @return uložený předmětový plán
   * @throws EduPlannerException při chybě validace nebo neexistenci záznamu v osnovách (HTTP 403)
   */
  public SubjectPlan createSubjectPlan(SubjectPlan subjectPlan) {
    subjectPlanValidator.validateCreate(subjectPlan);
    subjectAccessValidator.validateSubjectAccess(subjectPlan.getSubject().getId());
    if (AuthUtil.isCurrentUserTeacher()) {
      curriculumService.validateEntryInCurriculum(
          subjectPlan.getSubject().getId(),
          subjectPlan.getSchoolYear(),
          subjectPlan.getGrade()
      );
    }
    return subjectPlanRepository.save(subjectPlan);
  }

  /**
   * Vrátí předmětový plán podle ID. Ověří přístupová práva aktuálního uživatele k danému předmětu.
   *
   * @param id ID předmětového plánu
   * @return nalezený předmětový plán
   * @throws EduPlannerException pokud plán neexistuje (HTTP 404) nebo uživatel nemá přístup
   */
  public SubjectPlan getSubjectPlanById(String id) {
    SubjectPlan subjectPlan = subjectPlanRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan with id " + id + " not found"));
    subjectAccessValidator.validateSubjectAccess(subjectPlan.getSubject().getId());
    return subjectPlan;
  }

  /**
   * Vrátí předmětové plány filtrované podle ID předmětu a školního roku.
   *
   * @param subjectId  ID předmětu
   * @param schoolYear školní rok (např. 2024)
   * @return seznam předmětových plánů odpovídajících kritériím
   * @throws EduPlannerException pokud uživatel nemá přístup k danému předmětu
   */
  public List<SubjectPlan> getSubjectPlansBySubjectIdAndSchoolYear(String subjectId,
      Integer schoolYear) {
    subjectAccessValidator.validateSubjectAccess(subjectId);
    return subjectPlanRepository.findBySubjectIdAndSchoolYear(subjectId, schoolYear);
  }

  @Transactional
  /**
   * Smaže předmětový plán včetně všech jeho verzí.
   *
   * @param id ID předmětového plánu k odstranění
   * @throws EduPlannerException pokud plán neexistuje (HTTP 404) nebo uživatel nemá přístup k předmětu
   */
  public void deleteSubjectPlan(String id) {
    SubjectPlan subjectPlan = subjectPlanRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject plan with id " + id + " not found"));
    subjectAccessValidator.validateSubjectAccess(subjectPlan.getSubject().getId());
    subjectPlanVersionRepository.deleteAllBySubjectPlanId(id);
    subjectPlanRepository.deleteById(id);
  }
}
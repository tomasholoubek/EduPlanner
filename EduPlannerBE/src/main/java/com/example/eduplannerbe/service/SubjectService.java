package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.util.AuthUtil;
import java.text.Collator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubjectService {

  private final SubjectRepository subjectRepository;
  private final SubjectAccessValidator subjectAccessValidator;

  /**
   * Vytvoří nový předmět. Ověří, že předmět se stejným názvem ještě neexistuje.
   *
   * @param subject předmět k vytvoření
   * @return uložený předmět
   * @throws EduPlannerException pokud předmět se stejným názvem již existuje (HTTP 409)
   */
  public Subject createSubject(Subject subject) {
    Optional<Subject> existingSubject = subjectRepository.findByName(subject.getName());
    if (existingSubject.isPresent()) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.SUBJECT_ALREADY_EXISTS,
          "Subject with name " + subject.getName() + " already exists");
    }

    return subjectRepository.save(subject);
  }

  /**
   * Vrátí seznam všech předmětů seřazených dle české abecedy.
   * Učitelé obdrží pouze předměty, které mají přiřazeny.
   *
   * @return seznam předmětů
   */
  public List<Subject> getAllSubjects() {
    List<Subject> subjects = subjectRepository.findAll();
    if (AuthUtil.isCurrentUserTeacher()) {
      List<String> subjectIds = AuthUtil.getCurrentUserSubjectIds();
      subjects = subjects.stream()
          .filter(s -> subjectIds.contains(s.getId()))
          .collect(java.util.stream.Collectors.toList());
    }
    Collator collator = Collator.getInstance(Locale.forLanguageTag("cs-CZ"));
    subjects.sort((s1, s2) -> collator.compare(s1.getName(), s2.getName()));
    return subjects;
  }

  /**
   * Vrátí předmět podle ID. Ověří přístupová práva aktuálního uživatele k danému předmětu.
   *
   * @param id ID předmětu
   * @return nalezený předmět
   * @throws EduPlannerException pokud předmět neexistuje (HTTP 404) nebo uživatel nemá přístup
   */
  public Subject getSubjectById(String id) {
    Subject subject = subjectRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject with id " + id + " not found"));
    subjectAccessValidator.validateSubjectAccess(id);
    return subject;
  }

  /**
   * Aktualizuje existující předmět. Ověří přístupová práva aktuálního uživatele.
   *
   * @param subject předmět s aktualizovanými daty (musí obsahovat platné ID)
   * @return uložený předmět
   * @throws EduPlannerException pokud uživatel nemá přístup k danému předmětu
   */
  public Subject updateSubject(Subject subject) {
    subjectAccessValidator.validateSubjectAccess(subject.getId());
    return subjectRepository.save(subject);
  }
}

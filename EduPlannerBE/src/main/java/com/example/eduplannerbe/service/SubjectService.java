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

  public Subject createSubject(Subject subject) {
    Optional<Subject> existingSubject = subjectRepository.findByName(subject.getName());
    if (existingSubject.isPresent()) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.SUBJECT_ALREADY_EXISTS,
          "Subject with name " + subject.getName() + " already exists");
    }

    return subjectRepository.save(subject);
  }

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

  public Subject getSubjectById(String id) {
    Subject subject = subjectRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject with id " + id + " not found"));
    subjectAccessValidator.validateSubjectAccess(id);
    return subject;
  }

  public Subject updateSubject(Subject subject) {
    subjectAccessValidator.validateSubjectAccess(subject.getId());
    return subjectRepository.save(subject);
  }
}

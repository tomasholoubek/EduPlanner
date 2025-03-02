package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.SubjectRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubjectService {

  private final SubjectRepository subjectRepository;

  public Subject createSubject(Subject subject) {
    Optional<Subject> existingSubject = subjectRepository.findByName(subject.getName());
    if (existingSubject.isPresent()) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.SUBJECT_ALREADY_EXISTS,
          "Subject with name " + subject.getName() + " already exists");
    }

    return subjectRepository.save(subject);
  }

  public Subject updateSubject(Subject subject) {
    return subjectRepository.save(subject);
  }

  public List<Subject> getAllSubjects() {
    return subjectRepository.findAllByOrderByNameAsc();
  }

  public Subject getSubjectById(String id) {
    return subjectRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "Subject with id " + id + " not found"));
  }
}

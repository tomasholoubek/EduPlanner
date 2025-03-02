package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.repository.SubjectRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubjectService {

  private final SubjectRepository subjectRepository;

  public Subject createSubject(Subject subject) {
    Optional<Subject> existingSubject = subjectRepository.findById(subject.getId());
    if (existingSubject.isPresent() && existingSubject.get().getName().equals(subject.getName())) {
      //TODO: throw exception

    }

    return subjectRepository.save(subject);
  }

  public Subject updateSubject(Subject subject) {
    return subjectRepository.save(subject);
  }
}

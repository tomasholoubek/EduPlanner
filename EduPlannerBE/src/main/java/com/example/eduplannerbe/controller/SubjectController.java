package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.SubjectDto;
import com.example.eduplannerbe.facade.SubjectFacade;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subject")
@RequiredArgsConstructor
public class SubjectController {

  private final SubjectFacade subjectFacade;

  @PostMapping
  public ResponseEntity<SubjectDto> createSubject(@RequestBody SubjectDto subjectDto) {
    SubjectDto createdSubject = subjectFacade.createSubject(subjectDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdSubject);
  }


  @PatchMapping("/{id}")
  public ResponseEntity<SubjectDto> updateSubject(@PathVariable String id,
      @RequestBody SubjectDto subjectDto) {
    return ResponseEntity.ok(subjectFacade.updateSubject(id, subjectDto));
  }

  @GetMapping
  public ResponseEntity<List<SubjectDto>> getAllSubjects() {
    return ResponseEntity.ok(subjectFacade.getAllSubjects());
  }

  @GetMapping("/{id}")
  public ResponseEntity<SubjectDto> getSubjectById(@PathVariable String id) {
    return ResponseEntity.ok(subjectFacade.getSubjectById(id));
  }
}

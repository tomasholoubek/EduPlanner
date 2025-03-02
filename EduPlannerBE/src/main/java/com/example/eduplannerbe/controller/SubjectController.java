package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.SubjectDto;
import com.example.eduplannerbe.facade.SubjectFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
    return ResponseEntity.ok(subjectFacade.createSubject(subjectDto));
  }

  @PatchMapping("/{id}")
  public ResponseEntity<SubjectDto> updateSubject(@PathVariable String id,
      @RequestBody SubjectDto subjectDto) {
    return ResponseEntity.ok(subjectFacade.updateSubject(id, subjectDto));
  }
}

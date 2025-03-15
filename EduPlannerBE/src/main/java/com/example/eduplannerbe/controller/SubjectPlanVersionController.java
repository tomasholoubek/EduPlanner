package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.SubjectPlanVersionCreateDto;
import com.example.eduplannerbe.dto.SubjectPlanVersionDto;
import com.example.eduplannerbe.facade.SubjectPlanVersionFacade;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subject-plan-versions")
@RequiredArgsConstructor
public class SubjectPlanVersionController {

  private final SubjectPlanVersionFacade facade;

  @PostMapping
  public ResponseEntity<SubjectPlanVersionDto> createSubjectPlanVersion(
      @Valid @RequestBody SubjectPlanVersionCreateDto subjectPlanVersionCreateDto) {
    return new ResponseEntity<>(facade.createSubjectPlanVersion(subjectPlanVersionCreateDto),
        HttpStatus.CREATED);
  }

  @GetMapping("/{id}")
  public ResponseEntity<SubjectPlanVersionDto> getSubjectPlanVersionById(@PathVariable String id) {
    SubjectPlanVersionDto dto = facade.getSubjectPlanVersionDtoById(id);
    return new ResponseEntity<>(dto, HttpStatus.OK);
  }

  @GetMapping("/subject-plan/{subjectPlanId}")
  public ResponseEntity<List<SubjectPlanVersionDto>> getAllSubjectPlanVersionsBySubjectPlanId(
      @PathVariable String subjectPlanId) {
    return new ResponseEntity<>(facade.getAllSubjectPlanVersionsBySubjectPlanId(
        subjectPlanId), HttpStatus.OK);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteSubjectPlanVersion(@PathVariable String id) {
    facade.deleteSubjectPlanVersion(id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}
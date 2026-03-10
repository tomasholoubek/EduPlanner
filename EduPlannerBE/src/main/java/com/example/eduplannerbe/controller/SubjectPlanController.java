package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.SubjectPlanDto;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.facade.SubjectPlanFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subject-plan")
@RequiredArgsConstructor
@Tag(name = "Subject Plan Controller", description = "API for managing subject plans")
public class SubjectPlanController {

  private final SubjectPlanFacade facade;

  @GetMapping
  @Operation(summary = "Get all subject plans", description = "Returns all subject plans. For TEACHER role, returns only plans for assigned subjects.")
  public ResponseEntity<List<SubjectPlanDto>> getAllSubjectPlans() {
    return ResponseEntity.ok(facade.getAllSubjectPlans());
  }

  @PostMapping("/subject/{subjectId}/school-year/{schoolYear}/grade/{grade}")
  @Operation(summary = "Create a new subject plan", description = "Creates a new subject plan and returns its DTO.")
  public ResponseEntity<SubjectPlanDto> createSubjectPlan(
      @PathVariable String subjectId,
      @PathVariable Integer schoolYear,
      @PathVariable Grade grade) {
    SubjectPlanDto createdSubjectPlan = facade.createSubjectPlan(subjectId, schoolYear,
        grade);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdSubjectPlan);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get subject plan by ID", description = "Returns details of a subject plan with given id.")
  public ResponseEntity<SubjectPlanDto> getSubjectPlanById(@PathVariable String id) {
    return ResponseEntity.ok(facade.getSubjectPlanById(id));
  }

  @GetMapping("/subject/{subjectId}/school-year/{schoolYear}")
  @Operation(summary = "Get all subject plans by subject ID and school year", description = "Returns a list of all subject plans for a given subject and school year.")
  public ResponseEntity<List<SubjectPlanDto>> getAllSubjectPlansBySubjectIdAndSchoolYear(
      @PathVariable String subjectId, @PathVariable Integer schoolYear) {
    return ResponseEntity.ok(
        facade.getAllSubjectPlansBySubjectIdAndSchoolYear(subjectId, schoolYear));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete subject plan by ID", description = "Deletes a subject plan with given id.")
  public ResponseEntity<Void> deleteSubjectPlan(@PathVariable String id) {
    facade.deleteSubjectPlan(id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}

package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.SubjectPlanVersionCreateDto;
import com.example.eduplannerbe.dto.SubjectPlanVersionDto;
import com.example.eduplannerbe.facade.SubjectPlanVersionFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
@RequestMapping("/subject-plan-version")
@RequiredArgsConstructor
public class SubjectPlanVersionController {

  private final SubjectPlanVersionFacade facade;

  @Operation(summary = "Create a new subject plan version", description = "Creates a new subject plan version and returns its DTO.")
  @ApiResponse(responseCode = "201", description = "Subject plan version created successfully")
  @PostMapping
  public ResponseEntity<SubjectPlanVersionDto> createSubjectPlanVersion(
      @Valid @RequestBody SubjectPlanVersionCreateDto subjectPlanVersionCreateDto) {
    return new ResponseEntity<>(facade.createSubjectPlanVersion(subjectPlanVersionCreateDto),
        HttpStatus.CREATED);
  }

  @Operation(summary = "Get subject plan version by ID", description = "Returns details of a subject plan version with given id.")
  @ApiResponse(responseCode = "200", description = "Subject plan version found")
  @GetMapping("/{id}")
  public ResponseEntity<SubjectPlanVersionDto> getSubjectPlanVersionById(@PathVariable String id) {
    SubjectPlanVersionDto dto = facade.getSubjectPlanVersionDtoById(id);
    return new ResponseEntity<>(dto, HttpStatus.OK);
  }

  @Operation(summary = "Get all subject plan versions by subject plan ID", description = "Returns a list of all subject plan versions for a given subject plan.")
  @ApiResponse(responseCode = "200", description = "Subject plan versions found")
  @GetMapping("/subject-plan/{subjectPlanId}")
  public ResponseEntity<List<SubjectPlanVersionDto>> getAllSubjectPlanVersionsBySubjectPlanId(
      @PathVariable String subjectPlanId) {
    return new ResponseEntity<>(facade.getAllSubjectPlanVersionsBySubjectPlanId(
        subjectPlanId), HttpStatus.OK);
  }

  @Operation(summary = "Delete subject plan version by ID", description = "Deletes a subject plan version with given id.")
  @ApiResponse(responseCode = "204", description = "Subject plan version deleted successfully")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteSubjectPlanVersion(@PathVariable String id) {
    facade.deleteSubjectPlanVersion(id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}
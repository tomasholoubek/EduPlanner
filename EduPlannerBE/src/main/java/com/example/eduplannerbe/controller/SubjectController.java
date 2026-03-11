package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.SubjectDto;
import com.example.eduplannerbe.facade.SubjectFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@Tag(name = "Subject Controller", description = "API for managing subjects")
public class SubjectController {

  private final SubjectFacade facade;

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Create a new subject", description = "Creates a new subject and returns its DTO. (Admin and Headmaster only)")
  public ResponseEntity<SubjectDto> createSubject(@Valid @RequestBody SubjectDto subjectDto) {
    return new ResponseEntity<>(facade.createSubject(subjectDto), HttpStatus.CREATED);
  }


  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Update an existing subject", description = "Updates a subject of given id.")
  public ResponseEntity<SubjectDto> updateSubject(@PathVariable String id,
      @Valid @RequestBody SubjectDto subjectDto) {
    return ResponseEntity.ok(facade.updateSubject(id, subjectDto));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get subject by ID", description = "Returns details of a subject with given id.")
  public ResponseEntity<SubjectDto> getSubjectById(@PathVariable String id) {
    return ResponseEntity.ok(facade.getSubjectById(id));
  }

  @GetMapping
  @Operation(summary = "Get all subjects", description = "Returns a list of all subjects.")
  public ResponseEntity<List<SubjectDto>> getAllSubjects() {
    return ResponseEntity.ok(facade.getAllSubjects());
  }
}

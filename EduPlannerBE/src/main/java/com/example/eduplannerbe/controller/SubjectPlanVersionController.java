package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.ApproveRequestDto;
import com.example.eduplannerbe.dto.RejectRequestDto;
import com.example.eduplannerbe.dto.SubjectPlanVersionCreateDto;
import com.example.eduplannerbe.dto.SubjectPlanVersionDto;
import com.example.eduplannerbe.dto.comparison.VersionComparisonDto;
import com.example.eduplannerbe.facade.SubjectPlanVersionFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subject-plan-version")
@RequiredArgsConstructor
@Tag(name = "Subject Plan Version Controller", description = "API for managing subject plan versions and approval workflow")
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

  @Operation(summary = "Submit plan for approval", description = "Submit a plan version for approval (Author only)")
  @ApiResponse(responseCode = "200", description = "Plan submitted successfully")
  @PostMapping("/{id}/submit")
  public ResponseEntity<SubjectPlanVersionDto> submitForApproval(@PathVariable String id) {
    return ResponseEntity.ok(facade.submitForApproval(id));
  }

  @Operation(summary = "Withdraw approval request", description = "Withdraw a pending plan back to draft (Author only)")
  @ApiResponse(responseCode = "200", description = "Plan withdrawn successfully")
  @PostMapping("/{id}/withdraw")
  public ResponseEntity<SubjectPlanVersionDto> withdrawApproval(@PathVariable String id) {
    return ResponseEntity.ok(facade.withdrawApproval(id));
  }

  @Operation(summary = "Approve plan", description = "Approve a pending plan (HEADMASTER/ADMIN only)")
  @ApiResponse(responseCode = "200", description = "Plan approved successfully")
  @PreAuthorize("hasAnyRole('HEADMASTER', 'ADMIN')")
  @PostMapping("/{id}/approve")
  public ResponseEntity<SubjectPlanVersionDto> approvePlan(
      @PathVariable String id,
      @RequestBody(required = false) ApproveRequestDto request) {
    String comment = request != null ? request.getApprovalComment() : null;
    return ResponseEntity.ok(facade.approvePlan(id, comment));
  }

  @Operation(summary = "Reject plan", description = "Reject a pending plan with reason (HEADMASTER/ADMIN only)")
  @ApiResponse(responseCode = "200", description = "Plan rejected successfully")
  @PreAuthorize("hasAnyRole('HEADMASTER', 'ADMIN')")
  @PostMapping("/{id}/reject")
  public ResponseEntity<SubjectPlanVersionDto> rejectPlan(
      @PathVariable String id,
      @Valid @RequestBody RejectRequestDto request) {
    return ResponseEntity.ok(facade.rejectPlan(id, request.getRejectionReason()));
  }

  @Operation(summary = "Compare two subject plan versions", description = "Returns a structured diff between two versions of the same subject plan")
  @ApiResponse(responseCode = "200", description = "Comparison completed successfully")
  @GetMapping("/compare")
  public ResponseEntity<VersionComparisonDto> compareVersions(
      @RequestParam String sourceVersionId,
      @RequestParam String targetVersionId) {
    return ResponseEntity.ok(facade.compareVersions(sourceVersionId, targetVersionId));
  }

  @Operation(summary = "Get pending approval plans", description = "Get all plans pending approval (HEADMASTER/ADMIN only)")
  @ApiResponse(responseCode = "200", description = "Pending plans retrieved successfully")
  @PreAuthorize("hasAnyRole('HEADMASTER', 'ADMIN')")
  @GetMapping("/pending-approval")
  public ResponseEntity<List<SubjectPlanVersionDto>> getPendingApprovalPlans() {
    return ResponseEntity.ok(facade.getPendingApprovalPlans());
  }
}
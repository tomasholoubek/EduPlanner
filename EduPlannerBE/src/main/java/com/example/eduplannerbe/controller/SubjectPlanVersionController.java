package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.subjectplanversion.ApproveRequestDto;
import com.example.eduplannerbe.dto.subjectplanversion.RejectRequestDto;
import com.example.eduplannerbe.dto.subjectplanversion.SubjectPlanVersionCreateDto;
import com.example.eduplannerbe.dto.subjectplanversion.SubjectPlanVersionDto;
import com.example.eduplannerbe.dto.comparison.VersionComparisonDto;
import com.example.eduplannerbe.facade.SubjectPlanVersionFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

  @Operation(summary = "Vytvořit verzi předmětového plánu", description = "Vytvoří novou verzi předmětového plánu ve stavu DRAFT.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Verze vytvořena"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "404", description = "Nadřazený plán nenalezen")
  })
  @PostMapping
  public ResponseEntity<SubjectPlanVersionDto> createSubjectPlanVersion(
      @Valid @RequestBody SubjectPlanVersionCreateDto subjectPlanVersionCreateDto) {
    return new ResponseEntity<>(facade.createSubjectPlanVersion(subjectPlanVersionCreateDto),
        HttpStatus.CREATED);
  }

  @Operation(summary = "Získat verzi plánu podle ID", description = "Vrátí detail verze předmětového plánu se zadaným ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Verze nalezena"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Předmět není přiřazen přihlášenému učiteli"),
      @ApiResponse(responseCode = "404", description = "Verze nenalezena")
  })
  @GetMapping("/{id}")
  public ResponseEntity<SubjectPlanVersionDto> getSubjectPlanVersionById(@PathVariable String id) {
    SubjectPlanVersionDto dto = facade.getSubjectPlanVersionDtoById(id);
    return new ResponseEntity<>(dto, HttpStatus.OK);
  }

  @Operation(summary = "Získat verze plánu pro daný předmětový plán", description = "Vrátí všechny verze daného předmětového plánu. Role TEACHER vidí pouze vlastní verze.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Verze vráceny"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "404", description = "Předmětový plán nenalezen")
  })
  @GetMapping("/subject-plan/{subjectPlanId}")
  public ResponseEntity<List<SubjectPlanVersionDto>> getAllSubjectPlanVersionsBySubjectPlanId(
      @PathVariable String subjectPlanId) {
    return new ResponseEntity<>(facade.getAllSubjectPlanVersionsBySubjectPlanId(
        subjectPlanId), HttpStatus.OK);
  }

  @Operation(summary = "Smazat verzi předmětového plánu", description = "Smaže verzi předmětového plánu se zadaným ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Verze smazána"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "404", description = "Verze nenalezena")
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteSubjectPlanVersion(@PathVariable String id) {
    facade.deleteSubjectPlanVersion(id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }

  @Operation(summary = "Odeslat verzi ke schválení", description = "Odešle verzi plánu ke schválení (přechod DRAFT → PENDING). Vyžaduje, aby verzi odesílal její autor.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Verze odeslána ke schválení"),
      @ApiResponse(responseCode = "400", description = "Verze není ve stavu DRAFT nebo chybí měsíční plány/témata"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Uživatel není autorem verze"),
      @ApiResponse(responseCode = "404", description = "Verze nenalezena")
  })
  @PostMapping("/{id}/submit")
  public ResponseEntity<SubjectPlanVersionDto> submitForApproval(@PathVariable String id) {
    return ResponseEntity.ok(facade.submitForApproval(id));
  }

  @Operation(summary = "Stáhnout verzi zpět do DRAFT", description = "Stáhne verzi plánu zpět do stavu DRAFT (přechod PENDING → DRAFT). Vyžaduje, aby verzi stahoval její autor.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Verze stažena do stavu DRAFT"),
      @ApiResponse(responseCode = "400", description = "Verze není ve stavu PENDING"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Uživatel není autorem verze"),
      @ApiResponse(responseCode = "404", description = "Verze nenalezena")
  })
  @PostMapping("/{id}/withdraw")
  public ResponseEntity<SubjectPlanVersionDto> withdrawApproval(@PathVariable String id) {
    return ResponseEntity.ok(facade.withdrawApproval(id));
  }

  @Operation(summary = "Schválit verzi plánu", description = "Schválí verzi plánu (přechod PENDING → APPROVED). Volitelně lze přidat komentář ke schválení. (Headmaster a Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Verze schválena"),
      @ApiResponse(responseCode = "400", description = "Verze není ve stavu PENDING"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Verze nenalezena")
  })
  @PreAuthorize("hasAnyRole('HEADMASTER', 'ADMIN')")
  @PostMapping("/{id}/approve")
  public ResponseEntity<SubjectPlanVersionDto> approvePlan(
      @PathVariable String id,
      @RequestBody(required = false) ApproveRequestDto request) {
    String comment = request != null ? request.getApprovalComment() : null;
    return ResponseEntity.ok(facade.approvePlan(id, comment));
  }

  @Operation(summary = "Zamítnout verzi plánu", description = "Zamítne verzi plánu (přechod PENDING → REJECTED) s povinným důvodem zamítnutí. (Headmaster a Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Verze zamítnuta"),
      @ApiResponse(responseCode = "400", description = "Verze není ve stavu PENDING nebo chybí důvod zamítnutí"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Verze nenalezena")
  })
  @PreAuthorize("hasAnyRole('HEADMASTER', 'ADMIN')")
  @PostMapping("/{id}/reject")
  public ResponseEntity<SubjectPlanVersionDto> rejectPlan(
      @PathVariable String id,
      @Valid @RequestBody RejectRequestDto request) {
    return ResponseEntity.ok(facade.rejectPlan(id, request.getRejectionReason()));
  }

  @Operation(summary = "Porovnat dvě verze plánu", description = "Vrátí strukturovaný diff mezi dvěma verzemi stejného předmětového plánu na úrovni měsíců, popisů a témat.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Porovnání provedeno"),
      @ApiResponse(responseCode = "400", description = "Verze nepatří ke stejnému plánu"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "404", description = "Jedna nebo obě verze nenalezeny")
  })
  @GetMapping("/compare")
  public ResponseEntity<VersionComparisonDto> compareVersions(
      @RequestParam String sourceVersionId,
      @RequestParam String targetVersionId) {
    return ResponseEntity.ok(facade.compareVersions(sourceVersionId, targetVersionId));
  }

  @Operation(summary = "Verze čekající na schválení", description = "Vrátí všechny verze předmětových plánů ve stavu PENDING. (Headmaster a Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Seznam čekajících verzí vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  @PreAuthorize("hasAnyRole('HEADMASTER', 'ADMIN')")
  @GetMapping("/pending-approval")
  public ResponseEntity<List<SubjectPlanVersionDto>> getPendingApprovalPlans() {
    return ResponseEntity.ok(facade.getPendingApprovalPlans());
  }
}
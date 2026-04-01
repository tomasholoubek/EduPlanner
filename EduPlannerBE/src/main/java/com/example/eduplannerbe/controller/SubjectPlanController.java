package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.subjectplan.SubjectPlanDto;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.facade.SubjectPlanFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
  @Operation(summary = "Získat všechny předmětové plány", description = "Vrátí všechny předmětové plány. Role TEACHER vidí pouze plány pro přiřazené předměty.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Seznam plánů vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token")
  })
  public ResponseEntity<List<SubjectPlanDto>> getAllSubjectPlans() {
    return ResponseEntity.ok(facade.getAllSubjectPlans());
  }

  @PostMapping("/subject/{subjectId}/school-year/{schoolYear}/grade/{grade}")
  @Operation(summary = "Vytvořit předmětový plán",
      description = "Vytvoří nový předmětový plán pro zadaný předmět, školní rok a ročník. Role TEACHER vyžaduje existenci záznamu v osnovách.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Plán vytvořen"),
      @ApiResponse(responseCode = "400", description = "Neplatná data nebo plán pro tuto kombinaci již existuje"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Předmět/rok/ročník není v osnovách (pro TEACHER)")
  })
  public ResponseEntity<SubjectPlanDto> createSubjectPlan(
      @PathVariable String subjectId,
      @PathVariable Integer schoolYear,
      @PathVariable Grade grade) {
    SubjectPlanDto createdSubjectPlan = facade.createSubjectPlan(subjectId, schoolYear,
        grade);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdSubjectPlan);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Získat předmětový plán podle ID", description = "Vrátí detail předmětového plánu se zadaným ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Plán nalezen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Předmět není přiřazen přihlášenému učiteli"),
      @ApiResponse(responseCode = "404", description = "Plán nenalezen")
  })
  public ResponseEntity<SubjectPlanDto> getSubjectPlanById(@PathVariable String id) {
    return ResponseEntity.ok(facade.getSubjectPlanById(id));
  }

  @GetMapping("/subject/{subjectId}/school-year/{schoolYear}")
  @Operation(summary = "Získat plány pro předmět a školní rok", description = "Vrátí všechny předmětové plány pro zadaný předmět a školní rok.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Seznam plánů vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Předmět není přiřazen přihlášenému učiteli")
  })
  public ResponseEntity<List<SubjectPlanDto>> getAllSubjectPlansBySubjectIdAndSchoolYear(
      @PathVariable String subjectId, @PathVariable Integer schoolYear) {
    return ResponseEntity.ok(
        facade.getAllSubjectPlansBySubjectIdAndSchoolYear(subjectId, schoolYear));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Smazat předmětový plán", description = "Smaže předmětový plán včetně všech jeho verzí.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Plán smazán"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Předmět není přiřazen přihlášenému učiteli"),
      @ApiResponse(responseCode = "404", description = "Plán nenalezen")
  })
  public ResponseEntity<Void> deleteSubjectPlan(@PathVariable String id) {
    facade.deleteSubjectPlan(id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}

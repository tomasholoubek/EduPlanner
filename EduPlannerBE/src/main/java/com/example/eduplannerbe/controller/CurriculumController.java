package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.curriculum.CurriculumCompletionDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumEntryDto;
import com.example.eduplannerbe.facade.CurriculumFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/curriculum")
@RequiredArgsConstructor
@Tag(name = "Curriculum Controller", description = "API for managing curriculum")
public class CurriculumController {

  private final CurriculumFacade facade;

  @GetMapping("/{year}")
  @Operation(summary = "Získat osnovy podle školního roku", description = "Vrátí osnovy (seznam předmět + ročník) pro zadaný školní rok.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Osnovy nalezeny"),
      @ApiResponse(responseCode = "404", description = "Osnovy pro daný rok neexistují"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token")
  })
  public ResponseEntity<CurriculumDto> getCurriculum(@PathVariable Integer year) {
    CurriculumDto dto = facade.getCurriculumByYear(year);
    if (dto == null) return ResponseEntity.notFound().build();
    return ResponseEntity.ok(dto);
  }

  @PutMapping("/{year}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Vytvořit nebo aktualizovat osnovy pro školní rok",
      description = "Upsert operace – vytvoří nové osnovy nebo nahradí stávající seznam položek pro daný školní rok. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Osnovy uloženy"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  public ResponseEntity<CurriculumDto> upsertCurriculum(@PathVariable Integer year,
      @RequestBody List<CurriculumEntryDto> entries) {
    return ResponseEntity.ok(facade.upsertCurriculum(year, entries));
  }

  @GetMapping("/{year}/completion")
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Stav plnění osnov",
      description = "Vrátí stav plnění osnov pro každou položku – zda existuje schválená verze předmětového plánu. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Stav plnění vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  public ResponseEntity<CurriculumCompletionDto> getCompletion(@PathVariable Integer year) {
    return ResponseEntity.ok(facade.getCompletionStatus(year));
  }
}

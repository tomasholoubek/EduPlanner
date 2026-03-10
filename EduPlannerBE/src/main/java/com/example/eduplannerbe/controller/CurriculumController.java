package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.curriculum.CurriculumCompletionDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumEntryDto;
import com.example.eduplannerbe.facade.CurriculumFacade;
import io.swagger.v3.oas.annotations.Operation;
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
  @Operation(summary = "Get curriculum by year")
  public ResponseEntity<CurriculumDto> getCurriculum(@PathVariable Integer year) {
    CurriculumDto dto = facade.getCurriculumByYear(year);
    if (dto == null) return ResponseEntity.notFound().build();
    return ResponseEntity.ok(dto);
  }

  @PutMapping("/{year}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Create/update curriculum for year")
  public ResponseEntity<CurriculumDto> upsertCurriculum(@PathVariable Integer year,
      @RequestBody List<CurriculumEntryDto> entries) {
    return ResponseEntity.ok(facade.upsertCurriculum(year, entries));
  }

  @GetMapping("/{year}/completion")
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Get curriculum completion status")
  public ResponseEntity<CurriculumCompletionDto> getCompletion(@PathVariable Integer year) {
    return ResponseEntity.ok(facade.getCompletionStatus(year));
  }
}

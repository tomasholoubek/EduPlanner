package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.dashboard.DashboardStatsDto;
import com.example.eduplannerbe.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard Controller", description = "API for dashboard statistics")
public class DashboardController {

  private final DashboardService dashboardService;

  @GetMapping("/stats")
  @Operation(
      summary = "Statistiky dashboardu",
      description = "Vrátí statistiky předmětových plánů podle stavu dokončení. Plán je považován za dokončený, pokud má alespoň jednu schválenou verzi. Role TEACHER vidí pouze vlastní plány, role HEADMASTER a ADMIN vidí všechny plány."
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Statistiky vráceny"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  @PreAuthorize("hasAnyRole('TEACHER', 'HEADMASTER', 'ADMIN')")
  public ResponseEntity<DashboardStatsDto> getDashboardStats() {
    return ResponseEntity.ok(dashboardService.getDashboardStats());
  }
}

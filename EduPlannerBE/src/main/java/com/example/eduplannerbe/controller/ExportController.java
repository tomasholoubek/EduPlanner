package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.export.BulkExportRequestDto;
import com.example.eduplannerbe.dto.export.ExportSettingsDto;
import com.example.eduplannerbe.dto.export.IntroductionPreviewDto;
import com.example.eduplannerbe.enums.ExportFormat;
import com.example.eduplannerbe.mapper.ExportMapper;
import com.example.eduplannerbe.service.ExportConfigService;
import com.example.eduplannerbe.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for bulk export operations.
 */
@Slf4j
@RestController
@RequestMapping("/export")
@RequiredArgsConstructor
@Tag(name = "Export Controller", description = "API pro export předmětových plánů do PDF a LaTeX")
public class ExportController {

  private final ExportService exportService;
  private final ExportMapper exportMapper;
  private final ExportConfigService exportConfigService;

  @GetMapping("/config")
  @Operation(summary = "Získat globální konfiguraci exportu", description = "Vrátí aktuální globální nastavení exportu (orientace stránky, titulní strana apod.).")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Konfigurace nalezena"),
      @ApiResponse(responseCode = "404", description = "Konfigurace zatím neexistuje"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token")
  })
  public ResponseEntity<ExportSettingsDto> getExportConfig() {
    return exportConfigService.getConfig()
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping("/config")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER')")
  @Operation(summary = "Vytvořit globální konfiguraci exportu", description = "Vytvoří novou konfiguraci exportu. V systému může existovat pouze jedna. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Konfigurace vytvořena"),
      @ApiResponse(responseCode = "409", description = "Konfigurace již existuje"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  public ResponseEntity<ExportSettingsDto> createExportConfig(
      @RequestBody ExportSettingsDto settings) {
    return ResponseEntity.status(201).body(exportConfigService.createConfig(settings));
  }

  @PutMapping("/config")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER')")
  @Operation(summary = "Aktualizovat globální konfiguraci exportu", description = "Aktualizuje existující konfiguraci exportu. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Konfigurace aktualizována"),
      @ApiResponse(responseCode = "404", description = "Konfigurace neexistuje"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  public ResponseEntity<ExportSettingsDto> updateExportConfig(
      @RequestBody ExportSettingsDto settings) {
    return ResponseEntity.ok(exportConfigService.updateConfig(settings));
  }

  /**
   * Preview introduction LaTeX content as PDF.
   *
   * @param request the introduction preview request containing LaTeX content
   * @return PDF file as byte array
   * @throws IOException          if PDF generation fails
   * @throws InterruptedException if PDF compilation is interrupted
   */
  @Operation(summary = "Náhled úvodní strany jako PDF", description = "Zkompiluje zadaný LaTeX obsah úvodní strany a vrátí PDF náhled. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "PDF náhled vygenerován"),
      @ApiResponse(responseCode = "400", description = "Neplatný LaTeX obsah"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  @PostMapping("/introduction/preview")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER')")
  public ResponseEntity<byte[]> previewIntroduction(@RequestBody IntroductionPreviewDto request)
      throws IOException, InterruptedException {

    ExportSettingsDto settings = exportConfigService.getConfig()
        .map(exportMapper::applyDefaultSettings)
        .orElseGet(() -> exportMapper.applyDefaultSettings(null));

    byte[] pdfBytes = exportService.previewIntroductionPdf(request.getLatexContent(), settings.getPageOrientation());

    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"uvod-preview.pdf\"");
    headers.setContentType(MediaType.parseMediaType("application/pdf"));

    return ResponseEntity.ok()
        .headers(headers)
        .body(pdfBytes);
  }

  /**
   * Export a single subject plan version to PDF.
   *
   * @param subjectPlanVersionId the ID of the subject plan version to export
   * @return PDF file as byte array
   * @throws IOException          if PDF generation fails
   * @throws InterruptedException if PDF compilation is interrupted
   */
  @Operation(
      summary = "Export jedné verze předmětového plánu",
      description = "Zkompiluje verzi předmětového plánu do PDF a vrátí soubor ke stažení. (Admin, Headmaster, Teacher)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "PDF úspěšně vygenerováno"),
      @ApiResponse(responseCode = "404", description = "Verze předmětového plánu nenalezena"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
  @PostMapping("/single/{subjectPlanVersionId}")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER', 'TEACHER')")
  public ResponseEntity<byte[]> exportSingle(@PathVariable String subjectPlanVersionId)
      throws IOException, InterruptedException {

    byte[] pdfBytes = exportService.exportSinglePdf(subjectPlanVersionId);

    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"subject-plan.pdf\"");
    headers.setContentType(MediaType.parseMediaType("application/pdf"));

    return ResponseEntity.ok()
        .headers(headers)
        .body(pdfBytes);
  }

  /**
   * Bulk export of subject plan versions as a LaTeX source file.
   *
   * @param request the bulk export request containing IDs
   * @return LaTeX file as byte array
   * @throws IOException if LaTeX generation fails
   */
  @Operation(
      summary = "Hromadný export jako LaTeX ZIP",
      description = "Exportuje více verzí předmětových plánů jako ZIP archiv s LaTeX zdrojovými soubory (main.tex + soubory per předmět). (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "ZIP archiv s LaTeX soubory úspěšně vygenerován"),
      @ApiResponse(responseCode = "400", description = "Neplatný požadavek"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Jedna nebo více verzí předmětových plánů nenalezena")
  })
  @PostMapping("/bulk/latex")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER')")
  public ResponseEntity<byte[]> bulkExportLatex(@Valid @RequestBody BulkExportRequestDto request)
      throws IOException {

    ExportSettingsDto settings = exportConfigService.getConfig()
        .map(exportMapper::applyDefaultSettings)
        .orElseGet(() -> exportMapper.applyDefaultSettings(null));

    byte[] latexBytes = exportService.exportAsMergedLatexZip(
        request.getSubjectPlanVersionIds(),
        settings
    );

    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION,
        "attachment; filename=\"subject-plans-export.zip\"");
    headers.setContentType(MediaType.parseMediaType("application/zip"));

    return ResponseEntity.ok()
        .headers(headers)
        .body(latexBytes);
  }

  /**
   * Bulk export of subject plan versions to PDF.
   *
   * @param request the bulk export request containing IDs and settings
   * @return PDF file or ZIP archive as byte array
   * @throws IOException          if PDF generation fails
   * @throws InterruptedException if PDF compilation is interrupted
   */
  @Operation(
      summary = "Hromadný export jako PDF nebo ZIP",
      description = "Exportuje více verzí předmětových plánů jako jeden sloučený PDF (SINGLE_PDF) nebo jako ZIP archiv s jednotlivými PDF soubory (ZIP_PDF). (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Export úspěšně vygenerován (PDF nebo ZIP)"),
      @ApiResponse(responseCode = "400", description = "Neplatný požadavek"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Jedna nebo více verzí předmětových plánů nenalezena")
  })
  @PostMapping("/bulk")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER')")
  public ResponseEntity<byte[]> bulkExport(@Valid @RequestBody BulkExportRequestDto request)
      throws IOException, InterruptedException {

    // Fetch settings from DB, fall back to defaults
    ExportSettingsDto settings = exportConfigService.getConfig()
        .map(exportMapper::applyDefaultSettings)
        .orElseGet(() -> exportMapper.applyDefaultSettings(null));

    byte[] exportBytes;
    String filename;
    String contentType;

    if (request.getExportFormat() == ExportFormat.SINGLE_PDF) {
      exportBytes = exportService.exportAsSinglePdf(
          request.getSubjectPlanVersionIds(),
          settings
      );
      filename = "subject-plans-export.pdf";
      contentType = "application/pdf";
    } else {
      exportBytes = exportService.exportAsZip(
          request.getSubjectPlanVersionIds(),
          settings
      );
      filename = "subject-plans-export.zip";
      contentType = "application/zip";
    }

    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
    headers.setContentType(MediaType.parseMediaType(contentType));

    return ResponseEntity.ok()
        .headers(headers)
        .body(exportBytes);
  }
}

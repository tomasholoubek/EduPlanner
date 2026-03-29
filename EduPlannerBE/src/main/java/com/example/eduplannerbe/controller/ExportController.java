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
public class ExportController {

  private final ExportService exportService;
  private final ExportMapper exportMapper;
  private final ExportConfigService exportConfigService;

  @GetMapping("/config")
  @Operation(summary = "Get global export config")
  public ResponseEntity<ExportSettingsDto> getExportConfig() {
    return exportConfigService.getConfig()
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping("/config")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER')")
  @Operation(summary = "Create global export config")
  public ResponseEntity<ExportSettingsDto> createExportConfig(
      @RequestBody ExportSettingsDto settings) {
    return ResponseEntity.status(201).body(exportConfigService.createConfig(settings));
  }

  @PutMapping("/config")
  @PreAuthorize("hasAnyRole('ADMIN', 'HEADMASTER')")
  @Operation(summary = "Update global export config")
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
  @Operation(summary = "Preview introduction LaTeX content as PDF")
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
      summary = "Export single subject plan version",
      description = "Export a single subject plan version as PDF")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "PDF generated successfully"),
      @ApiResponse(responseCode = "404", description = "Subject plan version not found")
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
      summary = "Bulk export subject plan versions as LaTeX",
      description = "Export multiple subject plan versions as a single LaTeX source file")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "LaTeX file generated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid request"),
      @ApiResponse(responseCode = "404", description = "One or more subject plan versions not found")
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
      summary = "Bulk export subject plan versions",
      description = "Export multiple subject plan versions as a single PDF or ZIP archive with individual PDFs")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Export generated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid request"),
      @ApiResponse(responseCode = "404", description = "One or more subject plan versions not found")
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

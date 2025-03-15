package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.service.PDFGeneratorService;
import com.example.eduplannerbe.service.SubjectPlanVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/generate-pdf/subject-plan-version")
@RequiredArgsConstructor
public class PdfGeneratorController {

  private final PDFGeneratorService service;
  private final SubjectPlanVersionService subjectPlanVersionService;

  @Operation(summary = "Generate PDF from subject plan version", description = "Generates a PDF file from the specified subject plan version.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "PDF generated successfully"),
      @ApiResponse(responseCode = "404", description = "Subject plan version not found"),
      @ApiResponse(responseCode = "500", description = "Internal server error")
  })
  @PostMapping("/{subjectPlanVersionId}")
  public ResponseEntity<byte[]> generatePdfFromSubjectPlan(
      @PathVariable String subjectPlanVersionId)
      throws IOException, InterruptedException {

    byte[] pdfBytes = service.generatePdfFromSubjectPlanVersion(subjectPlanVersionId);

    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"subject-plan.pdf\"");
    headers.add(HttpHeaders.CONTENT_TYPE, "application/pdf");

    return ResponseEntity.ok().headers(headers).body(pdfBytes);
  }
}
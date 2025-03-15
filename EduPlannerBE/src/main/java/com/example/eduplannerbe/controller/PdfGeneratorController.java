package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.service.LatexGeneratorService;
import com.example.eduplannerbe.service.SubjectPlanVersionService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/pdf-generator")
@RequiredArgsConstructor
public class PdfGeneratorController {

  private final LatexGeneratorService latexGeneratorService;
  private final SubjectPlanVersionService subjectPlanVersionService;

  @GetMapping("/xd/{subjectPlanVersionId}")
  public ResponseEntity<byte[]> generatePdfFromSubjectPlan(
      @PathVariable String subjectPlanVersionId)
      throws IOException {
    // Získání SubjectPlanVersion podle ID
    SubjectPlanVersion subjectPlanVersion = subjectPlanVersionService.getSubjectPlanVersionById(
        subjectPlanVersionId);

    // Generování PDF jako byte[]
    byte[] pdfBytes = latexGeneratorService.generatePdfFromSubjectPlanVersion(subjectPlanVersionId);

    // Nastavení hlaviček pro stažení PDF souboru
    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"subject-plan.pdf\"");
    headers.add(HttpHeaders.CONTENT_TYPE, "application/pdf");

    // Vrácení PDF souboru jako ResponseEntity s příslušnými hlavičkami
    return ResponseEntity.ok()
        .headers(headers)
        .body(pdfBytes);
  }
}
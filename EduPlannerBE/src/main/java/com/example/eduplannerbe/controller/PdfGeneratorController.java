package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.service.LatexGeneratorService;
import com.example.eduplannerbe.service.SubjectPlanVersionService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
  public ResponseEntity<String> testLatexGenerator(@PathVariable String subjectPlanVersionId)
      throws IOException {
    SubjectPlanVersion subjectPlanVersion = subjectPlanVersionService.getSubjectPlanVersionById(
        subjectPlanVersionId);
    return ResponseEntity.ok(latexGeneratorService.generateLatexContent(subjectPlanVersion));
  }
}
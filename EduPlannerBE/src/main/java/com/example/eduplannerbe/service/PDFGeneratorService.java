package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service for generating PDF files from LaTeX content.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PDFGeneratorService {

  private final SubjectPlanVersionService subjectPlanVersionService;

  /**
   * Generates a PDF from a subject plan version.
   *
   * @param subjectPlanVersionId the ID of the subject plan version
   * @return the generated PDF as a byte array
   * @throws IOException if an I/O error occurs
   */
  public byte[] generatePdfFromSubjectPlanVersion(String subjectPlanVersionId)
      throws IOException, InterruptedException {
    SubjectPlanVersion subjectPlanVersion = subjectPlanVersionService.getSubjectPlanVersionById(
        subjectPlanVersionId);
    String latexContent = generateLatexContent(subjectPlanVersion);
    return compileLatexToPdf(latexContent);
  }

  /**
   * Compiles LaTeX content to a PDF.
   *
   * @param latexContent the LaTeX content to compile
   * @return the compiled PDF as a byte array
   * @throws IOException if an I/O error occurs
   */
  private byte[] compileLatexToPdf(String latexContent) throws IOException, InterruptedException {
    File tempTexFile = File.createTempFile("subject_plan_", ".tex");
    Files.write(tempTexFile.toPath(), latexContent.getBytes());

    ProcessBuilder processBuilder = new ProcessBuilder("pdflatex", "-interaction=nonstopmode",
        tempTexFile.getAbsolutePath());
    processBuilder.directory(tempTexFile.getParentFile());
    processBuilder.redirectErrorStream(true);
    Process process = processBuilder.start();

    if (!process.waitFor(60, TimeUnit.SECONDS)) {
      process.destroy();
      throw new IOException("pdflatex process timed out");
    }

    if (process.exitValue() != 0) {
      throw new IOException("pdflatex process failed");
    }

    return Files.readAllBytes(Paths.get(tempTexFile.getAbsolutePath().replace(".tex", ".pdf")));
  }

  /**
   * Generates LaTeX content from a subject plan version.
   *
   * @param subjectPlanVersion the subject plan version
   * @return the generated LaTeX content
   * @throws IOException if an I/O error occurs
   */
  public String generateLatexContent(SubjectPlanVersion subjectPlanVersion) throws IOException {
    String template = Files.readString(Paths.get("src/main/resources/latex/latex_template.tex"));

    return template
        .replace("<<PREDMET>>", subjectPlanVersion.getSubjectPlan().getSubject().getName())
        .replace("<<ROCNIK>>", subjectPlanVersion.getSubjectPlan().getGrade().getRomanNumeral())
        .replace("<<AUTOR>>", "Bc. Ondřej Dlouhý") // TODO: Replace with actual author
        .replace("<<ROK>>", String.valueOf(subjectPlanVersion.getSubjectPlan().getSchoolYear()))
        .replace("<<MESICNI_PLANY>>", generateTableRows(subjectPlanVersion.getMonthlyPlans()));
  }

  /**
   * Helper method for generating LaTeX table rows from a list of monthly plans.
   *
   * @param monthlyPlans the list of monthly plans
   * @return the generated LaTeX table rows
   */
  private String generateTableRows(List<MonthlyPlan> monthlyPlans) {
    StringBuilder tableRows = new StringBuilder();
    for (MonthlyPlan monthlyPlan : monthlyPlans) {
      tableRows.append("\\planRow{")
          .append(monthlyPlan.getMonth().getMonthName()).append("}{\\begin{itemize}\n");
      for (Topic topic : monthlyPlan.getTopics()) {
        tableRows.append("\\item ").append(topic.getTitle()).append(" - ")
            .append(topic.getEstimatedLessons()).append("h\n");
      }
      tableRows.append("\\end{itemize}}{")
          .append(monthlyPlan.getDescription()).append("}{")
          .append(monthlyPlan.getOutcome()).append("}\n");
    }
    return tableRows.toString();
  }
}
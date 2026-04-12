package com.example.eduplannerbe.service;

import com.example.eduplannerbe.dto.export.ExportSettingsDto;
import com.example.eduplannerbe.dto.export.TitlePageSettingsDto;
import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.PageOrientation;
import com.example.eduplannerbe.util.AuthUtil;
import java.io.BufferedReader;
import java.text.Normalizer;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * Service for exporting subject plan versions to PDF.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

  private final SubjectPlanVersionService subjectPlanVersionService;
  private final ApplicationContext applicationContext;

  /**
   * Exports a single subject plan version to PDF using the original template. Uses default
   * LANDSCAPE orientation.
   *
   * @param subjectPlanVersionId ID of the version to export
   * @return PDF file as byte array
   * @throws IOException          if PDF generation fails
   * @throws InterruptedException if PDF compilation is interrupted
   */
  public byte[] exportSinglePdf(String subjectPlanVersionId)
      throws IOException, InterruptedException {

    SubjectPlanVersion version = subjectPlanVersionService.getSubjectPlanVersionById(
        subjectPlanVersionId);

    String latexContent = generateSingleLatexContent(version, null);
    return compileLatexToPdf(latexContent);
  }

  /**
   * Exports multiple subject plan versions as a ZIP archive containing a main LaTeX file and
   * per-grade fragment files. Versions within each grade are sorted alphabetically by subject name.
   *
   * @param subjectPlanVersionIds list of IDs to export
   * @param settings              export settings
   * @return ZIP archive as byte array
   * @throws IOException if template reading fails
   */
  public byte[] exportAsMergedLatexZip(List<String> subjectPlanVersionIds, ExportSettingsDto settings)
      throws IOException {

    List<SubjectPlanVersion> versions = subjectPlanVersionIds.stream()
        .map(subjectPlanVersionService::getSubjectPlanVersionById)
        .toList();

    Map<String, List<SubjectPlanVersion>> bySubject = versions.stream()
        .collect(Collectors.groupingBy(v -> v.getSubjectPlan().getSubject().getName()));

    List<String> sortedSubjects = bySubject.keySet().stream()
        .sorted()
        .toList();

    String orientation = ", landscape";
    String tableColumns = "|>{{\\centering\\arraybackslash}}m{2cm}|>{{\\raggedright\\arraybackslash}}m{6cm}|>{{\\raggedright\\arraybackslash}}m{10cm}|>{{\\raggedright\\arraybackslash}}m{7cm}|";
    if (Objects.nonNull(settings) && Objects.nonNull(settings.getPageOrientation())) {
      if (settings.getPageOrientation().toString().equalsIgnoreCase("portrait")) {
        orientation = "";
        tableColumns = "|>{{\\centering\\arraybackslash}}m{1.5cm}|>{{\\raggedright\\arraybackslash}}m{4cm}|>{{\\raggedright\\arraybackslash}}m{6cm}|>{{\\raggedright\\arraybackslash}}m{4.5cm}|";
      }
    }

    String baseTemplate = loadLatexTemplate();
    baseTemplate = baseTemplate.replace("<<ORIENTATION>>", orientation);
    int documentStartIndex = baseTemplate.indexOf("\\begin{document}");
    String preamble = baseTemplate.substring(0, documentStartIndex);

    // Build main.tex
    StringBuilder mainContent = new StringBuilder();
    mainContent.append(preamble);
    mainContent.append("\\begin{document}\n\n");

    if (Boolean.TRUE.equals(settings.getIncludePageNumbers())) {
      mainContent.append("\\pagestyle{fancy}\n");
      mainContent.append("\\fancyfoot[C]{\\thepage}\n\n");
    } else {
      mainContent.append("\\pagestyle{fancy}\n");
      mainContent.append("\\fancyfoot{}\n\n");
    }

    if (Boolean.TRUE.equals(settings.getIncludeTitlePage())) {
      mainContent.append(generateTitlePageContent(settings.getTitlePageSettings(), versions));
    }

    if (Objects.nonNull(settings.getIntroductionContent()) && !settings.getIntroductionContent().isBlank()) {
      mainContent.append("\\pagestyle{empty}\n");
      mainContent.append("\\input{uvod}\n");
      mainContent.append("\\newpage\n");
      mainContent.append("\\pagestyle{fancy}\n");
    }

    for (int i = 0; i < sortedSubjects.size(); i++) {
      String filename = subjectFilename(sortedSubjects.get(i));
      mainContent.append("\\input{").append(filename).append("}\n");
      if (i < sortedSubjects.size() - 1) {
        mainContent.append("\\newpage\n");
      }
    }

    mainContent.append("\n\\end{document}\n");

    // Build ZIP
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ZipOutputStream zos = new ZipOutputStream(baos)) {
      addZipEntry(zos, "main.tex", mainContent.toString().getBytes(StandardCharsets.UTF_8));

      if (Objects.nonNull(settings.getIntroductionContent()) && !settings.getIntroductionContent().isBlank()) {
        addZipEntry(zos, "uvod.tex", settings.getIntroductionContent().getBytes(StandardCharsets.UTF_8));
      }

      for (String subjectName : sortedSubjects) {
        List<SubjectPlanVersion> subjectVersions = bySubject.get(subjectName).stream()
            .sorted(Comparator.comparingInt(v -> v.getSubjectPlan().getGrade().ordinal()))
            .toList();

        String subjectContent = generateGradeLatexFragment(subjectVersions, tableColumns);
        addZipEntry(zos, subjectFilename(subjectName) + ".tex",
            subjectContent.getBytes(StandardCharsets.UTF_8));
      }
    }

    return baos.toByteArray();
  }

  /**
   * Převede název předmětu na bezpečný název souboru pro LaTeX (bez diakritiky a speciálních znaků).
   *
   * @param subjectName název předmětu
   * @return název souboru bez přípony (např. {@code predmet_cesky_jazyk})
   */
  private String subjectFilename(String subjectName) {
    String normalized = Normalizer.normalize(subjectName.toLowerCase(), Normalizer.Form.NFD)
        .replaceAll("\\p{InCombiningDiacriticalMarks}", "");
    return "predmet_" + normalized
        .replaceAll("[^a-z0-9]", "_")
        .replaceAll("_+", "_")
        .replaceAll("^_|_$", "");
  }

  /**
   * Přidá jednu položku do ZIP archivu.
   *
   * @param zos     výstupní ZIP stream
   * @param name    název položky v archivu (název souboru)
   * @param content obsah souboru jako pole bajtů
   * @throws IOException při chybě zápisu do ZIP streamu
   */
  private void addZipEntry(ZipOutputStream zos, String name, byte[] content) throws IOException {
    zos.putNextEntry(new ZipEntry(name));
    zos.write(content);
    zos.closeEntry();
  }

  /**
   * Generates a LaTeX fragment (no preamble/document tags) for all versions of a single grade.
   */
  private String generateGradeLatexFragment(List<SubjectPlanVersion> versions, String tableColumns) {
    StringBuilder content = new StringBuilder();

    for (int i = 0; i < versions.size(); i++) {
      SubjectPlanVersion version = versions.get(i);

      content.append("% ").append(version.getSubjectPlan().getSubject().getName()).append("\n");
      content.append("\\lhead{\\textbf{Předmět: ")
          .append(escapeLatex(version.getSubjectPlan().getSubject().getName())).append("}}\n");
      content.append("\\chead{\\textbf{Ročník: ")
          .append(version.getSubjectPlan().getGrade().getRomanNumeral()).append("}}\n");
      content.append("\\rhead{\\textbf{")
          .append(escapeLatex(getUserDisplayName(version.getCreatedBy()))).append("}}\n\n");

      content.append("\\centering\n");
      content.append("\\renewcommand{\\arraystretch}{1.6}\n");
      content.append("\\setlength{\\extrarowheight}{2pt}\n");
      content.append("{\\LARGE\\textbf{Tématický plán}}\\\\\n");
      content.append("[0.3cm]{\\large ")
          .append(escapeLatex(version.getSubjectPlan().getSubject().getName()))
          .append(" --- ročník ")
          .append(version.getSubjectPlan().getGrade().getRomanNumeral())
          .append(" --- školní rok ")
          .append(version.getSubjectPlan().getSchoolYear()).append("}\n\n");
      content.append("\\vspace{0.4cm}\n\n");

      content.append("\\begin{longtable}{").append(tableColumns).append("}\n");
      content.append("\\hline\n");
      content.append(
          "\\textbf{Měsíc} & \\textbf{Témata -- hodinová dotace} & \\textbf{Popis} & \\textbf{Výstupy} \\\\[2pt]\n");
      content.append("\\hline\\hline\n");
      content.append("\\endfirsthead\n");
      content.append("\\hline\n");
      content.append(
          "\\textbf{Měsíc} & \\textbf{Témata -- hodinová dotace} & \\textbf{Popis} & \\textbf{Výstupy} \\\\[2pt]\n");
      content.append("\\hline\\hline\n");
      content.append("\\endhead\n");
      content.append("\\hline\n");
      content.append("\\endfoot\n");
      content.append("\\hline\n");
      content.append("\\endlastfoot\n\n");
      content.append(generateTableRowsForSingleTemplate(version.getMonthlyPlans()));
      content.append("\\end{longtable}\n");

      if (i < versions.size() - 1) {
        content.append("\n\\newpage\n\n");
      }
    }

    return content.toString();
  }

  /**
   * Exports multiple subject plan versions as a single merged PDF. Uses the same format as single
   * export (with headers for each plan).
   *
   * @param subjectPlanVersionIds list of IDs to export
   * @param settings              export settings
   * @return PDF file as byte array
   * @throws IOException          if PDF generation fails
   * @throws InterruptedException if PDF compilation is interrupted
   */
  public byte[] exportAsSinglePdf(List<String> subjectPlanVersionIds, ExportSettingsDto settings)
      throws IOException, InterruptedException {

    List<SubjectPlanVersion> versions = subjectPlanVersionIds.stream()
        .map(subjectPlanVersionService::getSubjectPlanVersionById)
        .toList();

    String latexContent = generateMergedLatexContentWithHeaders(versions, settings);
    return compileLatexToPdf(latexContent);
  }

  /**
   * Exports multiple subject plan versions as separate PDFs in a ZIP archive. Each PDF uses the
   * same format as single export (with headers).
   *
   * @param subjectPlanVersionIds list of IDs to export
   * @param settings              export settings (supports orientation)
   * @return ZIP file as byte array
   * @throws IOException          if PDF generation or ZIP creation fails
   * @throws InterruptedException if PDF compilation is interrupted
   */
  public byte[] exportAsZip(List<String> subjectPlanVersionIds, ExportSettingsDto settings)
      throws IOException, InterruptedException {

    ByteArrayOutputStream baos = new ByteArrayOutputStream();

    try (ZipOutputStream zos = new ZipOutputStream(baos)) {
      for (String versionId : subjectPlanVersionIds) {
        SubjectPlanVersion version = subjectPlanVersionService.getSubjectPlanVersionById(
            versionId);

        // Use the same single template format for each PDF in the ZIP
        String latexContent = generateSingleLatexContent(version, settings);
        byte[] pdfBytes = compileLatexToPdf(latexContent);

        String filename = generateFilename(version);
        ZipEntry zipEntry = new ZipEntry(filename);
        zos.putNextEntry(zipEntry);
        zos.write(pdfBytes);
        zos.closeEntry();
      }
    }

    return baos.toByteArray();
  }

  /**
   * Generates a filename for a subject plan version.
   *
   * @param version the subject plan version
   * @return filename
   */
  private String generateFilename(SubjectPlanVersion version) {
    String subject = version.getSubjectPlan().getSubject().getName();
    String grade = version.getSubjectPlan().getGrade().getRomanNumeral();
    String year = String.valueOf(version.getSubjectPlan().getSchoolYear());
    String label = version.getLabel();

    return String.format("%s_%s_%s_%s.pdf", subject, grade, year, label)
        .replaceAll("[^a-zA-Z0-9._-]", "_");
  }

  /**
   * Loads the LaTeX template from resources.
   *
   * @return LaTeX template content
   * @throws IOException if template reading fails
   */
  private String loadLatexTemplate() throws IOException {
    Resource resource = applicationContext.getResource("classpath:latex/latex_template.tex");
    try (var inputStream = resource.getInputStream()) {
      return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  /**
   * Generates LaTeX content for a single subject plan version using the original template.
   *
   * @param version  the subject plan version
   * @param settings export settings (for orientation), can be null (defaults to LANDSCAPE)
   * @return LaTeX content
   * @throws IOException if template reading fails
   */
  private String generateSingleLatexContent(SubjectPlanVersion version, ExportSettingsDto settings)
      throws IOException {
    String template = loadLatexTemplate();

    // Determine orientation and column widths
    // Default: LANDSCAPE with 25cm total width (2cm | 6cm | 10cm | 7cm)
    String orientation = ", landscape";
    String tableColumns = "|>{{\\centering\\arraybackslash}}m{2cm}|>{{\\raggedright\\arraybackslash}}m{6cm}|>{{\\raggedright\\arraybackslash}}m{10cm}|>{{\\raggedright\\arraybackslash}}m{7cm}|";

    if (Objects.nonNull(settings) && Objects.nonNull(settings.getPageOrientation())) {
      if (settings.getPageOrientation().toString().equalsIgnoreCase("portrait")) {
        // PORTRAIT: 16cm usable width (1.5cm | 4cm | 6cm | 4.5cm)
        orientation = "";
        tableColumns = "|>{{\\centering\\arraybackslash}}m{1.5cm}|>{{\\raggedright\\arraybackslash}}m{4cm}|>{{\\raggedright\\arraybackslash}}m{6cm}|>{{\\raggedright\\arraybackslash}}m{4.5cm}|";
      }
    }

    return template
        .replace("<<ORIENTATION>>", orientation)
        .replace("<<TABLE_COLUMNS>>", tableColumns)
        .replace("<<PREDMET>>", version.getSubjectPlan().getSubject().getName())
        .replace("<<ROCNIK>>", version.getSubjectPlan().getGrade().getRomanNumeral())
        .replace("<<AUTOR>>", escapeLatex(getUserDisplayName(version.getCreatedBy())))
        .replace("<<ROK>>", formatSchoolYear(version.getSubjectPlan().getSchoolYear()))
        .replace("<<MESICNI_PLANY>>",
            generateTableRowsForSingleTemplate(version.getMonthlyPlans()));
  }

  /**
   * Formátuje školní rok ve tvaru {@code RRRR/RRRR+1} (např. {@code 2024/2025}).
   *
   * @param year počáteční rok školního roku
   * @return formátovaný řetězec školního roku, nebo prázdný řetězec pro {@code null}
   */
  private String formatSchoolYear(Integer year) {
    if (Objects.isNull(year)) {
      return "";
    }
    return year + "/" + (year + 1);
  }

  /**
   * Generates LaTeX table rows for the original template format.
   *
   * @param monthlyPlans list of monthly plans
   * @return LaTeX table rows
   */
  private String generateTableRowsForSingleTemplate(List<MonthlyPlan> monthlyPlans) {
    StringBuilder tableRows = new StringBuilder();
    for (MonthlyPlan monthlyPlan : monthlyPlans) {
      tableRows.append("\\planRow{")
          .append(escapeLatex(monthlyPlan.getMonth().getMonthName())).append("}{");

      List<Topic> topics = monthlyPlan.getTopics();
      if (topics != null && !topics.isEmpty()) {
        tableRows.append("\\begin{itemize}[topsep=2pt,itemsep=1pt,parsep=0pt,leftmargin=*]\n");
        for (Topic topic : topics) {
          tableRows.append("\\item ").append(escapeLatex(topic.getTitle())).append(" -- ")
              .append(topic.getEstimatedLessons()).append("~h\n");
        }
        tableRows.append("\\end{itemize}");
      }

      tableRows.append("}{")
          .append(escapeLatex(monthlyPlan.getDescription())).append("}{")
          .append(escapeLatex(monthlyPlan.getOutcome())).append("}\n");
    }
    return tableRows.toString();
  }

  /**
   * Generates merged LaTeX content for multiple subject plan versions. Uses the same format as
   * single export with headers for each plan.
   *
   * @param versions list of versions to merge
   * @param settings export settings (supports title page and orientation)
   * @return LaTeX content
   * @throws IOException if template reading fails
   */
  private String generateMergedLatexContentWithHeaders(List<SubjectPlanVersion> versions,
      ExportSettingsDto settings) throws IOException {

    StringBuilder mergedContent = new StringBuilder();

    // Read base template
    String baseTemplate = loadLatexTemplate();

    // Determine orientation and column widths
    // Default: LANDSCAPE with 25cm total width (2cm | 6cm | 10cm | 7cm)
    String orientation = ", landscape";
    String tableColumns = "|>{{\\centering\\arraybackslash}}m{2cm}|>{{\\raggedright\\arraybackslash}}m{6cm}|>{{\\raggedright\\arraybackslash}}m{10cm}|>{{\\raggedright\\arraybackslash}}m{7cm}|";

    if (Objects.nonNull(settings) && Objects.nonNull(settings.getPageOrientation())) {
      if (settings.getPageOrientation().toString().equalsIgnoreCase("portrait")) {
        // PORTRAIT: 16cm usable width (1.5cm | 4cm | 6cm | 4.5cm)
        orientation = "";
        tableColumns = "|>{{\\centering\\arraybackslash}}m{1.5cm}|>{{\\raggedright\\arraybackslash}}m{4cm}|>{{\\raggedright\\arraybackslash}}m{6cm}|>{{\\raggedright\\arraybackslash}}m{4.5cm}|";
      }
    }

    // Apply orientation to the template
    baseTemplate = baseTemplate.replace("<<ORIENTATION>>", orientation);

    // Extract preamble (everything before \begin{document})
    int documentStartIndex = baseTemplate.indexOf("\\begin{document}");
    String preamble = baseTemplate.substring(0, documentStartIndex);

    mergedContent.append(preamble);
    mergedContent.append("\\begin{document}\n\n");

    // Set page numbering style
    if (Boolean.TRUE.equals(settings.getIncludePageNumbers())) {
      mergedContent.append("\\pagestyle{fancy}\n");
      mergedContent.append("\\fancyfoot[C]{\\thepage}\n\n");
    } else {
      mergedContent.append("\\pagestyle{fancy}\n");
      mergedContent.append("\\fancyfoot{}\n\n");
    }

    // Generate title page if enabled
    if (Boolean.TRUE.equals(settings.getIncludeTitlePage())) {
      mergedContent.append(generateTitlePageContent(settings.getTitlePageSettings(), versions));
    }

    // Generate each version with its own header
    for (int i = 0; i < versions.size(); i++) {
      SubjectPlanVersion version = versions.get(i);

      // Set header for this version (preserve footer for page numbers)
      mergedContent.append("% Header for ").append(version.getSubjectPlan().getSubject().getName())
          .append("\n");
      mergedContent.append("\\lhead{\\textbf{Předmět: ")
          .append(escapeLatex(version.getSubjectPlan().getSubject().getName())).append("}}\n");
      mergedContent.append("\\chead{\\textbf{Ročník: ")
          .append(version.getSubjectPlan().getGrade().getRomanNumeral()).append("}}\n");
      mergedContent.append("\\rhead{\\textbf{")
          .append(escapeLatex(getUserDisplayName(version.getCreatedBy()))).append("}}\n\n");

      // Add title for this plan
      mergedContent.append("\\centering\n");
      mergedContent.append("\\renewcommand{\\arraystretch}{1.5}\n");
      mergedContent.append("\\textbf{\\huge{Tématický plán - ")
          .append(version.getSubjectPlan().getSchoolYear()).append("}}\n\n");

      // Add table
      mergedContent.append("{\n");
      mergedContent.append("\\begin{longtable}{").append(tableColumns).append("}\n");
      mergedContent.append("\\hline\n");
      mergedContent.append(
          "\\textbf{Měsíc} & \\textbf{Témata - hodinová dotace} & \\textbf{Popis} & \\textbf{Výstupy} \\\\\n");
      mergedContent.append("\\hline\n");
      mergedContent.append("\\endfirsthead\n");
      mergedContent.append("\\hline\n");
      mergedContent.append(
          "\\textbf{Měsíc} & \\textbf{Témata - hodinová dotace} & \\textbf{Popis} & \\textbf{Výstupy} \\\\\n");
      mergedContent.append("\\hline\n");
      mergedContent.append("\\endhead\n\n");

      // Add monthly plans
      mergedContent.append(generateTableRowsForSingleTemplate(version.getMonthlyPlans()));

      mergedContent.append("\\end{longtable}\n");
      mergedContent.append("}\n\n");

      // Add page break between versions (except after last one)
      if (i < versions.size() - 1) {
        mergedContent.append("\\newpage\n\n");
      }
    }

    mergedContent.append("\\end{document}\n");

    return mergedContent.toString();
  }

  /**
   * Generates title page content for bulk export.
   *
   * @param settings title page settings
   * @param versions versions being exported (for default values)
   * @return LaTeX title page content
   */
  private String generateTitlePageContent(TitlePageSettingsDto settings,
      List<SubjectPlanVersion> versions) {

    StringBuilder titlePage = new StringBuilder();
    titlePage.append("\\begin{titlepage}\n");
    titlePage.append("\\centering\n");
    titlePage.append("\\vspace*{5cm}\n");

    // Title
    String title = Objects.nonNull(settings) && Objects.nonNull(settings.getTitle())
        ? settings.getTitle()
        : "Tématické plány";
    titlePage.append("\\textbf{\\Huge{").append(escapeLatex(title)).append("}}\\\\\n");
    titlePage.append("\\vspace{1cm}\n");

    // Subtitle
    if (Objects.nonNull(settings) && Objects.nonNull(settings.getSubtitle())) {
      titlePage.append("\\textbf{\\Large{").append(escapeLatex(settings.getSubtitle()))
          .append("}}\\\\\n");
      titlePage.append("\\vspace{1cm}\n");
    }

    // Author
    String author = Objects.nonNull(settings) && Objects.nonNull(settings.getAuthor())
        ? settings.getAuthor()
        : getUserDisplayName(AuthUtil.getCurrentUser());
    titlePage.append("\\vspace{2cm}\n");
    titlePage.append("\\textbf{\\large{Schválil(a): ").append(escapeLatex(author))
        .append("}}\\\\\n");

    // School
    if (Objects.nonNull(settings) && Objects.nonNull(settings.getSchool())) {
      titlePage.append("\\vspace{0.5cm}\n");
      titlePage.append("\\textbf{").append(escapeLatex(settings.getSchool())).append("}\\\\\n");
    }

    // School year
    if (Objects.nonNull(settings) && Objects.nonNull(settings.getSchoolYear())) {
      titlePage.append("\\vspace{0.5cm}\n");
      titlePage.append("\\textbf{").append(escapeLatex(settings.getSchoolYear()))
          .append("}\\\\\n");
    }

    // Additional info
    if (Objects.nonNull(settings) && Objects.nonNull(settings.getAdditionalInfo())) {
      titlePage.append("\\vspace{1cm}\n");
      titlePage.append(escapeLatex(settings.getAdditionalInfo())).append("\\\\\n");
    }

    titlePage.append("\\end{titlepage}\n");
    titlePage.append("\\newpage\n");

    return titlePage.toString();
  }

  /**
   * Vrátí zobrazované jméno uživatele. Preferuje celé jméno, jinak uživatelské jméno.
   *
   * @param user uživatel; může být {@code null}
   * @return zobrazované jméno, nebo prázdný řetězec pokud je uživatel {@code null}
   */
  private String getUserDisplayName(User user) {
    if (Objects.isNull(user)) {
      return "";
    }
    return Objects.nonNull(user.getName()) ? user.getName() : user.getUsername();
  }

  /**
   * Escapes special LaTeX characters.
   *
   * @param text text to escape
   * @return escaped text
   */
  private String escapeLatex(String text) {
    if (Objects.isNull(text)) {
      return "";
    }
    return text
        .replace("\\", "\\textbackslash{}")
        .replace("&", "\\&")
        .replace("%", "\\%")
        .replace("$", "\\$")
        .replace("#", "\\#")
        .replace("_", "\\_")
        .replace("{", "\\{")
        .replace("}", "\\}")
        .replace("~", "\\textasciitilde{}")
        .replace("^", "\\textasciicircum{}");
  }

  /**
   * Compiles the given introduction LaTeX content to PDF using the base template preamble.
   *
   * @param latexContent raw LaTeX content (without preamble or document tags)
   * @return PDF as byte array
   * @throws IOException          if compilation fails
   * @throws InterruptedException if compilation is interrupted
   */
  public byte[] previewIntroductionPdf(String latexContent, PageOrientation orientation)
      throws IOException, InterruptedException {
    String orientationValue = Objects.nonNull(orientation)
        && orientation.toString().equalsIgnoreCase("portrait") ? "" : ", landscape";
    String baseTemplate = loadLatexTemplate();
    baseTemplate = baseTemplate
        .replace("<<ORIENTATION>>", orientationValue)
        .replace("<<PREDMET>>", "")
        .replace("<<ROCNIK>>", "")
        .replace("<<AUTOR>>", "")
        .replace("<<ROK>>", "");
    int documentStartIndex = baseTemplate.indexOf("\\begin{document}");
    String preamble = baseTemplate.substring(0, documentStartIndex);

    String fullContent = preamble
        + "\\begin{document}\n"
        + "\\pagestyle{empty}\n\n"
        + latexContent
        + "\n\\end{document}\n";

    return compileLatexToPdf(fullContent);
  }

  /**
   * Compiles LaTeX content to PDF.
   *
   * @param latexContent LaTeX content to compile
   * @return PDF as byte array
   * @throws IOException          if compilation fails
   * @throws InterruptedException if compilation is interrupted
   */
  private byte[] compileLatexToPdf(String latexContent) throws IOException, InterruptedException {
    File tempTexFile = File.createTempFile("subject_plan_", ".tex");
    Files.write(tempTexFile.toPath(), latexContent.getBytes(StandardCharsets.UTF_8));

    log.info("Created temp LaTeX file: {}", tempTexFile.getAbsolutePath());

    // Run pdflatex twice for TOC to work correctly
    for (int i = 0; i < 2; i++) {
      ProcessBuilder processBuilder = new ProcessBuilder("pdflatex", "-interaction=nonstopmode",
          tempTexFile.getAbsolutePath());
      processBuilder.directory(tempTexFile.getParentFile());
      processBuilder.redirectErrorStream(true);
      Process process = processBuilder.start();

      // Capture process output
      String processOutput;
      try (BufferedReader reader = new BufferedReader(
          new InputStreamReader(process.getInputStream()))) {
        processOutput = reader.lines().collect(Collectors.joining("\n"));
      }

      if (!process.waitFor(60, TimeUnit.SECONDS)) {
        process.destroy();
        log.error("pdflatex process timed out. Output:\n{}", processOutput);
        throw new IOException("pdflatex process timed out");
      }

      if (process.exitValue() != 0) {
        log.error("pdflatex process failed with exit code {}. Output:\n{}",
            process.exitValue(), processOutput);
        throw new IOException("pdflatex process failed with exit code " + process.exitValue()
            + ". Check logs for details.");
      }

      log.debug("pdflatex run {} completed successfully", i + 1);
    }

    Path pdfPath = Paths.get(tempTexFile.getAbsolutePath().replace(".tex", ".pdf"));

    if (!Files.exists(pdfPath)) {
      log.error("PDF file was not created at expected path: {}", pdfPath);
      throw new IOException("PDF file was not generated at: " + pdfPath);
    }

    return Files.readAllBytes(pdfPath);
  }
}

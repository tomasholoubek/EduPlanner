package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LatexGeneratorService {

  public String generateLatexContent(SubjectPlanVersion subjectPlanVersion) throws IOException {
    log.info("Loading LaTeX template");

    // Load LaTeX template
    String template = new String(
        Files.readAllBytes(Paths.get("src/main/resources/latex/latex_template.tex")));

    log.info("Replacing template variables");

    // Replace template variables
    String latexContent = template
        .replace("<<PREDMET>>", subjectPlanVersion.getSubjectPlan().getSubject().getName())
        .replace("<<ROCNIK>>", subjectPlanVersion.getSubjectPlan().getGrade().toString())
        .replace("<<AUTOR>>", "Bc. Ondřej Dlouhý") // TODO: Replace with actual author
        .replace("<<ROK>>", String.valueOf(subjectPlanVersion.getSubjectPlan().getSchoolYear()))
        .replace("<<MESICNI_PLANY>>", generateTableRows(subjectPlanVersion.getMonthlyPlans()));

    return latexContent;
  }


  private String generateTableRows(List<MonthlyPlan> monthlyPlans) {
    StringBuilder tableRows = new StringBuilder();
    for (MonthlyPlan monthlyPlan : monthlyPlans) {
      tableRows.append("\\planRow{")
          .append(monthlyPlan.getMonth()).append("}{\\begin{itemize}\n");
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
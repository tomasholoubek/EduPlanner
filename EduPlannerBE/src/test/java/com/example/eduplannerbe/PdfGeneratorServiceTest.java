package com.example.eduplannerbe;

import static org.junit.jupiter.api.Assertions.assertTrue;
import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.SchoolMonth;
import com.example.eduplannerbe.service.PdfGeneratorService;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PdfGeneratorServiceTest {

  @Autowired
  private PdfGeneratorService pdfGeneratorService;

  @Test
  public void testGeneratePdf() throws IOException, InterruptedException {
    // Vytvořte testovací data
    SubjectPlan subjectPlan = new SubjectPlan();
    subjectPlan.setSubject(Subject.builder().name("Dějepis").build());
    subjectPlan.setGrade(Grade.FIRST);
    subjectPlan.setSchoolYear(2023);

    MonthlyPlan monthlyPlan = new MonthlyPlan();
    monthlyPlan.setMonth(SchoolMonth.SEPTEMBER);
    monthlyPlan.setTopics(Arrays.asList(new Topic("Algebra", 10), new Topic("Geometrie", 8)));
    monthlyPlan.setDescription("Popis měsíčního plánu");
    monthlyPlan.setOutcome("Výstupy měsíčního plánu");

    SubjectPlanVersion subjectPlanVersion = new SubjectPlanVersion();
    subjectPlanVersion.setSubjectPlan(subjectPlan);
    subjectPlanVersion.setMonthlyPlans(List.of(monthlyPlan));

    // Generujte PDF
    File pdfFile = pdfGeneratorService.generatePdf(subjectPlanVersion);

    // Ověřte, že PDF soubor existuje
    assertTrue(pdfFile.exists());
  }
}
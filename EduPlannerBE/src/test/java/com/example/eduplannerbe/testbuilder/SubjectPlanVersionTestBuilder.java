package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.SchoolMonth;
import com.example.eduplannerbe.enums.Status;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Testovací builder pro entitu SubjectPlanVersion.
 *
 * Poskytuje pomocné metody pro vytváření instancí SubjectPlanVersion v testech.
 */
public class SubjectPlanVersionTestBuilder {

  /**
   * Vytvoří minimální SubjectPlanVersion se všemi povinnými poli pro uložení do databáze.
   *
   * @param subjectPlan výukový plán (musí být nejprve uložen do databáze)
   * @param createdBy   uživatel, který verzi vytvořil (musí být nejprve uložen do databáze)
   * @return SubjectPlanVersion se základními daty
   */
  public static SubjectPlanVersion minimal(SubjectPlan subjectPlan, User createdBy) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Vytvoří SubjectPlanVersion s konkrétním stavem.
   *
   * @param subjectPlan výukový plán
   * @param createdBy   autor verze
   * @param status      stav
   * @return SubjectPlanVersion se zadaným stavem
   */
  public static SubjectPlanVersion withStatus(SubjectPlan subjectPlan, User createdBy, Status status) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(status)
        .approved(status == Status.APPROVED)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Vytvoří SubjectPlanVersion s konkrétním označením.
   *
   * @param subjectPlan výukový plán
   * @param createdBy   autor verze
   * @param label       označení verze
   * @return SubjectPlanVersion se zadaným označením
   */
  public static SubjectPlanVersion withLabel(SubjectPlan subjectPlan, User createdBy, String label) {
    return SubjectPlanVersion.builder()
        .label(label)
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Vytvoří schválenou SubjectPlanVersion.
   *
   * @param subjectPlan výukový plán
   * @param createdBy   autor verze
   * @return schválená SubjectPlanVersion
   */
  public static SubjectPlanVersion approved(SubjectPlan subjectPlan, User createdBy) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.APPROVED)
        .approved(true)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Vytvoří SubjectPlanVersion ve stavu DRAFT.
   *
   * @param subjectPlan výukový plán
   * @param createdBy   autor verze
   * @return SubjectPlanVersion ve stavu DRAFT
   */
  public static SubjectPlanVersion draft(SubjectPlan subjectPlan, User createdBy) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createDefaultMonthlyPlans())
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Vytvoří SubjectPlanVersion s vlastními měsíčními plány.
   *
   * @param subjectPlan  výukový plán
   * @param createdBy    autor verze
   * @param monthlyPlans seznam měsíčních plánů
   * @return SubjectPlanVersion se zadanými měsíčními plány
   */
  public static SubjectPlanVersion withMonthlyPlans(SubjectPlan subjectPlan, User createdBy,
                                                     List<MonthlyPlan> monthlyPlans) {
    return SubjectPlanVersion.builder()
        .label("v1.0")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(monthlyPlans)
        .createdBy(createdBy)
        .createdAt(LocalDateTime.now())
        .subjectPlan(subjectPlan)
        .build();
  }

  /**
   * Vytvoří výchozí měsíční plány pro testovací účely.
   *
   * @return seznam měsíčních plánů se základními tématy
   */
  private static List<MonthlyPlan> createDefaultMonthlyPlans() {
    List<MonthlyPlan> monthlyPlans = new ArrayList<>();

    monthlyPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .topics(List.of(
            Topic.builder()
                .title("Introduction to the subject")
                .estimatedLessons(4)
                .build()
        ))
        .description("Basic introduction and orientation")
        .outcome("Students understand basic concepts")
        .build());

    monthlyPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .topics(List.of(
            Topic.builder()
                .title("Fundamental principles")
                .estimatedLessons(8)
                .build()
        ))
        .description("Core principles and theories")
        .outcome("Students can apply fundamental principles")
        .build());

    return monthlyPlans;
  }

  /**
   * Vytvoří jednotlivý měsíční plán pro testování.
   *
   * @param month            školní měsíc
   * @param topicTitle       název tématu
   * @param estimatedLessons odhadovaný počet hodin
   * @return instance MonthlyPlan
   */
  public static MonthlyPlan createMonthlyPlan(SchoolMonth month, String topicTitle, Integer estimatedLessons) {
    return MonthlyPlan.builder()
        .month(month)
        .topics(List.of(
            Topic.builder()
                .title(topicTitle)
                .estimatedLessons(estimatedLessons)
                .build()
        ))
        .description("Test description")
        .outcome("Test outcome")
        .build();
  }
}

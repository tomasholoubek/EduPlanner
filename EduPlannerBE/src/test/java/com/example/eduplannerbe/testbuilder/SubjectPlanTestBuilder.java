package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.enums.Grade;
import java.util.ArrayList;
import java.util.List;

/**
 * Testovací builder pro entitu SubjectPlan.
 *
 * Poskytuje pomocné metody pro vytváření instancí SubjectPlan v testech.
 */
public class SubjectPlanTestBuilder {

  /**
   * Vytvoří minimální SubjectPlan se všemi povinnými poli pro uložení do databáze.
   *
   * @param subject předmět (musí být nejprve uložen do databáze)
   * @return SubjectPlan se základními daty
   */
  public static SubjectPlan minimal(Subject subject) {
    return SubjectPlan.builder()
        .schoolYear(2024)
        .subject(subject)
        .grade(Grade.FIRST)
        .versions(new ArrayList<>())
        .build();
  }

  /**
   * Vytvoří SubjectPlan s konkrétním školním rokem.
   *
   * @param subject    předmět
   * @param schoolYear školní rok
   * @return SubjectPlan se zadaným školním rokem
   */
  public static SubjectPlan withSchoolYear(Subject subject, Integer schoolYear) {
    return SubjectPlan.builder()
        .schoolYear(schoolYear)
        .subject(subject)
        .grade(Grade.FIRST)
        .versions(new ArrayList<>())
        .build();
  }

  /**
   * Vytvoří SubjectPlan s konkrétním ročníkem.
   *
   * @param subject předmět
   * @param grade   ročník
   * @return SubjectPlan se zadaným ročníkem
   */
  public static SubjectPlan withGrade(Subject subject, Grade grade) {
    return SubjectPlan.builder()
        .schoolYear(2024)
        .subject(subject)
        .grade(grade)
        .versions(new ArrayList<>())
        .build();
  }

  /**
   * Vytvoří SubjectPlan se seznamem verzí.
   *
   * @param subject  předmět
   * @param versions seznam verzí
   * @return SubjectPlan se zadanými verzemi
   */
  public static SubjectPlan withVersions(Subject subject, List<SubjectPlanVersion> versions) {
    return SubjectPlan.builder()
        .schoolYear(2024)
        .subject(subject)
        .grade(Grade.FIRST)
        .versions(versions)
        .build();
  }

  /**
   * Vytvoří SubjectPlan s vlastními parametry.
   *
   * @param subject    předmět
   * @param schoolYear školní rok
   * @param grade      ročník
   * @return SubjectPlan se zadanými parametry
   */
  public static SubjectPlan withParams(Subject subject, Integer schoolYear, Grade grade) {
    return SubjectPlan.builder()
        .schoolYear(schoolYear)
        .subject(subject)
        .grade(grade)
        .versions(new ArrayList<>())
        .build();
  }
}

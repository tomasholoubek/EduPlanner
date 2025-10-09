package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.enums.Grade;
import java.util.ArrayList;
import java.util.List;

/**
 * Test builder for SubjectPlan entity.
 *
 * Provides convenient methods to create SubjectPlan instances for testing.
 */
public class SubjectPlanTestBuilder {

  /**
   * Creates a minimal SubjectPlan with all required fields for database persistence.
   *
   * @param subject the subject (must be persisted first)
   * @return SubjectPlan with basic data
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
   * Creates a SubjectPlan with specific school year.
   *
   * @param subject the subject
   * @param schoolYear the school year
   * @return SubjectPlan with specified school year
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
   * Creates a SubjectPlan with specific grade.
   *
   * @param subject the subject
   * @param grade the grade
   * @return SubjectPlan with specified grade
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
   * Creates a SubjectPlan with versions.
   *
   * @param subject the subject
   * @param versions the list of versions
   * @return SubjectPlan with specified versions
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
   * Creates a SubjectPlan with custom parameters.
   *
   * @param subject the subject
   * @param schoolYear the school year
   * @param grade the grade
   * @return SubjectPlan with specified parameters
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

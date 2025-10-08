package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.enums.Grade;
import java.util.List;

/**
 * Test builder for Subject entity.
 *
 * Provides convenient methods to create Subject instances for testing.
 */
public class SubjectTestBuilder {

  /**
   * Creates a minimal Subject with all required fields for database persistence.
   *
   * @return Subject with basic data
   */
  public static Subject minimal() {
    return Subject.builder()
        .name("Mathematics")
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD))
        .build();
  }

  /**
   * Creates a Subject with custom name.
   *
   * @param name the subject name
   * @return Subject with specified name
   */
  public static Subject withName(String name) {
    return Subject.builder()
        .name(name)
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD))
        .build();
  }

  /**
   * Creates a Subject with specific grades.
   *
   * @param grades the list of grades
   * @return Subject with specified grades
   */
  public static Subject withGrades(List<Grade> grades) {
    return Subject.builder()
        .name("Mathematics")
        .grades(grades)
        .build();
  }

  /**
   * Creates a Subject with custom name and grades.
   *
   * @param name the subject name
   * @param grades the list of grades
   * @return Subject with specified name and grades
   */
  public static Subject withNameAndGrades(String name, List<Grade> grades) {
    return Subject.builder()
        .name(name)
        .grades(grades)
        .build();
  }

  /**
   * Creates a Czech language subject.
   *
   * @return Czech language Subject
   */
  public static Subject czech() {
    return withName("Czech Language");
  }

  /**
   * Creates an English language subject.
   *
   * @return English language Subject
   */
  public static Subject english() {
    return withName("English Language");
  }

  /**
   * Creates a Physics subject.
   *
   * @return Physics Subject
   */
  public static Subject physics() {
    return withName("Physics");
  }
}

package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.enums.Grade;
import java.util.List;

/**
 * Test builder for Subject entity.
 * <p>
 * Provides convenient methods to create Subject instances for testing.
 */
public class SubjectTestBuilder {

  /**
   * Creates a minimal Subject with all required fields for database persistence.
   *
   * @return Subject with basic data
   */
  public static Subject minimal(String name) {
    return Subject.builder()
        .name(name)
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD))
        .build();
  }
}

package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.enums.Grade;
import java.util.List;

/**
 * Testovací builder pro entitu Subject.
 * <p>
 * Poskytuje pomocné metody pro vytváření instancí Subject v testech.
 */
public class SubjectTestBuilder {

  /**
   * Vytvoří minimální Subject se všemi povinnými poli pro uložení do databáze.
   *
   * @return Subject se základními daty
   */
  public static Subject minimal(String name) {
    return Subject.builder()
        .name(name)
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD))
        .build();
  }
}

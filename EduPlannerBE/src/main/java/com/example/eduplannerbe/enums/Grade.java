package com.example.eduplannerbe.enums;

public enum Grade {
  FIRST("I."),
  SECOND("II."),
  THIRD("III."),
  FOURTH("IV.");

  private final String romanNumeral;

  Grade(String romanNumeral) {
    this.romanNumeral = romanNumeral;
  }

  public String getRomanNumeral() {
    return romanNumeral;
  }
}
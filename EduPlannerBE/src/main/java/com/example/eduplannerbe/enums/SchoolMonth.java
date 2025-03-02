package com.example.eduplannerbe.enums;

public enum SchoolMonth {
  SEPTEMBER("Září"),
  OCTOBER("Říjen"),
  NOVEMBER("Listopad"),
  DECEMBER("Prosinec"),
  JANUARY("Leden"),
  FEBRUARY("Únor"),
  MARCH("Březen"),
  APRIL("Duben"),
  MAY("Květen"),
  JUNE("Červen");

  private final String monthName;

  SchoolMonth(String monthName) {
    this.monthName = monthName;
  }

  public String getMonthName() {
    return monthName;
  }
}

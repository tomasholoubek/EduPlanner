package com.example.eduplannerbe.enums;

public enum Month {
  JANUARY("Leden"),
  FEBRUARY("Únor"),
  MARCH("Březen"),
  APRIL("Duben"),
  MAY("Květen"),
  JUNE("Červen"),
  JULY("Červenec"),
  AUGUST("Srpen"),
  SEPTEMBER("Září"),
  OCTOBER("Říjen"),
  NOVEMBER("Listopad"),
  DECEMBER("Prosinec");

  private final String monthName;

  Month(String monthName) {
    this.monthName = monthName;
  }

  public String getMonthName() {
    return monthName;
  }

}

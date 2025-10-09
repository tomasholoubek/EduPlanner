package com.example.eduplannerbe.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TimeUtil {

  private static final long MILLISECONDS_PER_HOUR = 3600000L;

  /**
   * Converts hours to milliseconds
   *
   * @param hours number of hours
   * @return milliseconds
   */
  public static long hoursToMillis(long hours) {
    return hours * MILLISECONDS_PER_HOUR;
  }
}

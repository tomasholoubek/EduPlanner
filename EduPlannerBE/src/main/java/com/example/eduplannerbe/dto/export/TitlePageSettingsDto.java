package com.example.eduplannerbe.dto.export;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for title page settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TitlePageSettingsDto {

  /**
   * Main title of the document.
   */
  private String title;

  /**
   * Subtitle of the document (optional).
   */
  private String subtitle;

  /**
   * Author name.
   */
  private String author;

  /**
   * School name (optional).
   */
  private String school;

  /**
   * School year (optional).
   */
  private String schoolYear;

  /**
   * Additional information to display on title page (optional).
   */
  private String additionalInfo;
}

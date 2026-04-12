package com.example.eduplannerbe.dto.export;

import com.example.eduplannerbe.enums.PageOrientation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for export settings.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportSettingsDto {

  /**
   * Whether to include a title page in the export.
   */
  private Boolean includeTitlePage;

  /**
   * Title page settings (optional, used only if includeTitlePage is true).
   */
  @Valid
  private TitlePageSettingsDto titlePageSettings;

  /**
   * Whether to include page numbers in the export.
   */
  private Boolean includePageNumbers;

  /**
   * Page orientation (PORTRAIT or LANDSCAPE). Default is LANDSCAPE if not specified.
   */
  private PageOrientation pageOrientation;

  /**
   * LaTeX content for the introduction page inserted before grade sections in bulk export.
   */
  private String introductionContent;
}

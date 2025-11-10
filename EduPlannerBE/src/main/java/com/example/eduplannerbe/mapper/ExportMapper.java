package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.export.ExportSettingsDto;
import com.example.eduplannerbe.enums.PageOrientation;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Mapper for export-related DTOs.
 */
@Component
public class ExportMapper {

  /**
   * Creates default ExportSettingsDto with default values if the provided settings are null.
   *
   * @param settings the provided settings (can be null)
   * @return ExportSettingsDto with default values applied
   */
  public ExportSettingsDto applyDefaultSettings(ExportSettingsDto settings) {
    if (Objects.isNull(settings)) {
      return createDefaultSettings();
    }

    // Apply defaults for null fields
    if (Objects.isNull(settings.getIncludeTitlePage())) {
      settings.setIncludeTitlePage(true);
    }
    if (Objects.isNull(settings.getIncludeTableOfContents())) {
      settings.setIncludeTableOfContents(true);
    }
    if (Objects.isNull(settings.getIncludePageNumbers())) {
      settings.setIncludePageNumbers(true);
    }
    if (Objects.isNull(settings.getPageOrientation())) {
      settings.setPageOrientation(PageOrientation.LANDSCAPE);
    }

    return settings;
  }

  /**
   * Creates default ExportSettingsDto.
   *
   * @return ExportSettingsDto with default values
   */
  private ExportSettingsDto createDefaultSettings() {
    ExportSettingsDto settings = new ExportSettingsDto();
    settings.setIncludeTitlePage(true);
    settings.setIncludeTableOfContents(true);
    settings.setIncludePageNumbers(true);
    settings.setPageOrientation(PageOrientation.LANDSCAPE);
    return settings;
  }
}

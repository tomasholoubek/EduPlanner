package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.export.ExportSettingsDto;
import com.example.eduplannerbe.dto.export.TitlePageSettingsDto;
import com.example.eduplannerbe.entity.ExportConfig;
import com.example.eduplannerbe.entity.TitlePageSettings;
import com.example.eduplannerbe.enums.PageOrientation;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Mapper for export-related DTOs and entities.
 */
@Component
public class ExportMapper {

  public ExportSettingsDto mapToDto(ExportConfig config) {
    if (Objects.isNull(config)) {
      return null;
    }

    ExportSettingsDto dto = new ExportSettingsDto();
    dto.setIncludeTitlePage(config.getIncludeTitlePage());
    dto.setIncludeTableOfContents(config.getIncludeTableOfContents());
    dto.setIncludePageNumbers(config.getIncludePageNumbers());
    dto.setPageOrientation(config.getPageOrientation());
    dto.setTitlePageSettings(mapTitlePageToDto(config.getTitlePageSettings()));
    return dto;
  }

  public void updateEntityFromDto(ExportConfig config, ExportSettingsDto dto) {
    config.setIncludeTitlePage(dto.getIncludeTitlePage());
    config.setIncludeTableOfContents(dto.getIncludeTableOfContents());
    config.setIncludePageNumbers(dto.getIncludePageNumbers());
    config.setPageOrientation(dto.getPageOrientation());
    config.setTitlePageSettings(mapTitlePageToEntity(dto.getTitlePageSettings()));
  }

  public ExportConfig mapToEntity(ExportSettingsDto dto) {
    if (Objects.isNull(dto)) {
      return null;
    }

    return ExportConfig.builder()
        .includeTitlePage(dto.getIncludeTitlePage())
        .includeTableOfContents(dto.getIncludeTableOfContents())
        .includePageNumbers(dto.getIncludePageNumbers())
        .pageOrientation(dto.getPageOrientation())
        .titlePageSettings(mapTitlePageToEntity(dto.getTitlePageSettings()))
        .build();
  }

  /**
   * Creates default ExportSettingsDto with default values if the provided settings are null.
   */
  public ExportSettingsDto applyDefaultSettings(ExportSettingsDto settings) {
    if (Objects.isNull(settings)) {
      return createDefaultSettings();
    }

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

  private TitlePageSettingsDto mapTitlePageToDto(TitlePageSettings entity) {
    if (Objects.isNull(entity)) {
      return null;
    }

    return TitlePageSettingsDto.builder()
        .title(entity.getTitle())
        .subtitle(entity.getSubtitle())
        .author(entity.getAuthor())
        .school(entity.getSchool())
        .schoolYear(entity.getSchoolYear())
        .additionalInfo(entity.getAdditionalInfo())
        .build();
  }

  private TitlePageSettings mapTitlePageToEntity(TitlePageSettingsDto dto) {
    if (Objects.isNull(dto)) {
      return null;
    }

    return TitlePageSettings.builder()
        .title(dto.getTitle())
        .subtitle(dto.getSubtitle())
        .author(dto.getAuthor())
        .school(dto.getSchool())
        .schoolYear(dto.getSchoolYear())
        .additionalInfo(dto.getAdditionalInfo())
        .build();
  }

  private ExportSettingsDto createDefaultSettings() {
    ExportSettingsDto settings = new ExportSettingsDto();
    settings.setIncludeTitlePage(true);
    settings.setIncludeTableOfContents(true);
    settings.setIncludePageNumbers(true);
    settings.setPageOrientation(PageOrientation.LANDSCAPE);
    return settings;
  }
}

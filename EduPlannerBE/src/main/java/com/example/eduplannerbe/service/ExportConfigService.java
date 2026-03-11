package com.example.eduplannerbe.service;

import com.example.eduplannerbe.dto.export.ExportSettingsDto;
import com.example.eduplannerbe.entity.ExportConfig;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.mapper.ExportMapper;
import com.example.eduplannerbe.repository.ExportConfigRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExportConfigService {

  private final ExportConfigRepository exportConfigRepository;
  private final ExportMapper exportMapper;

  public Optional<ExportSettingsDto> getConfig() {
    return exportConfigRepository.findFirstBy().map(exportMapper::mapToDto);
  }

  public ExportSettingsDto createConfig(ExportSettingsDto settings) {
    if (exportConfigRepository.findFirstBy().isPresent()) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.GENERIC_ERROR,
          "Export config already exists. Use PUT to update it.");
    }
    ExportConfig config = exportMapper.mapToEntity(settings);
    return exportMapper.mapToDto(exportConfigRepository.save(config));
  }

  public ExportSettingsDto updateConfig(ExportSettingsDto settings) {
    ExportConfig config = exportConfigRepository.findFirstBy()
        .orElseThrow(() -> new EduPlannerException(HttpStatus.NOT_FOUND,
            EduPlannerErrorKey.ENTITY_NOT_FOUND, "Export config not found. Use POST to create it."));
    exportMapper.updateEntityFromDto(config, settings);
    return exportMapper.mapToDto(exportConfigRepository.save(config));
  }
}

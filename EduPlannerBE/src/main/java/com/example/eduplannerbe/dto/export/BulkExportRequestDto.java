package com.example.eduplannerbe.dto.export;

import com.example.eduplannerbe.enums.ExportFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for bulk export request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkExportRequestDto {

  /**
   * List of subject plan version IDs to export.
   */
  @NotEmpty(message = "Subject plan version IDs list cannot be empty")
  private List<String> subjectPlanVersionIds;

  /**
   * Export format type.
   */
  @NotNull(message = "Export format is required")
  private ExportFormat exportFormat;

  /**
   * Export settings for customization.
   */
  @Valid
  private ExportSettingsDto exportSettings;
}

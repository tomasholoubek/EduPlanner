package com.example.eduplannerbe.dto.comparison;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldChangeDto {

  private boolean changed;
  private String sourceValue;
  private String targetValue;
  private List<DiffSegmentDto> diffSegments;
}

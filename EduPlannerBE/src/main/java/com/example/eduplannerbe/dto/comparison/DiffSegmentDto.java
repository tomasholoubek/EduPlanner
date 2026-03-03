package com.example.eduplannerbe.dto.comparison;

import com.example.eduplannerbe.enums.DiffSegmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiffSegmentDto {

  private DiffSegmentType type;
  private String text;
}

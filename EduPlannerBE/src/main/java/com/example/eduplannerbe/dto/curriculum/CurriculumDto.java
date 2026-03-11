package com.example.eduplannerbe.dto.curriculum;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurriculumDto {

  private String id;

  private Integer schoolYear;

  private List<CurriculumEntryDto> entries;
}

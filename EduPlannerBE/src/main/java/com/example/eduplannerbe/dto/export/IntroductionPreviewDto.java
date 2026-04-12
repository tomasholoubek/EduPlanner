package com.example.eduplannerbe.dto.export;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for previewing introduction LaTeX content as PDF.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntroductionPreviewDto {

  private String latexContent;
}

package com.example.eduplannerbe.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectDto {

  private String id;

  @NotBlank(message = "Name must not be blank")
  private String name;
}

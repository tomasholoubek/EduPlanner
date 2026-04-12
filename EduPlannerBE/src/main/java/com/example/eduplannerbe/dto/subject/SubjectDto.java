package com.example.eduplannerbe.dto.subject;

import com.example.eduplannerbe.enums.Grade;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectDto {

  private String id;

  @NotBlank(message = "Name must not be blank")
  private String name;

  private List<Grade> grades;
}

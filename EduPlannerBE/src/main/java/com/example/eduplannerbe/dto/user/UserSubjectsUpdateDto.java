package com.example.eduplannerbe.dto.user;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSubjectsUpdateDto {

  @NotNull
  private List<String> subjectIds;
}

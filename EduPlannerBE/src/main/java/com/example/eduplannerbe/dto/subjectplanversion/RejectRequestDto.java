package com.example.eduplannerbe.dto.subjectplanversion;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RejectRequestDto {

  @NotBlank(message = "Rejection reason is required")
  private String rejectionReason;
}

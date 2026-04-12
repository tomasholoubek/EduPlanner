package com.example.eduplannerbe.dto.subjectplanversion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApproveRequestDto {

  private String approvalComment;
}

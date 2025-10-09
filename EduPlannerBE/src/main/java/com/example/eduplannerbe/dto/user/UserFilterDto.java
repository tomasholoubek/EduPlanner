package com.example.eduplannerbe.dto.user;

import com.example.eduplannerbe.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFilterDto {

  private UserRole role;
  private Boolean isActive;
  private String searchQuery;
}

package com.example.eduplannerbe.dto.user;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDto {

  private String username;

  private String name;

  @Email(message = "Email must be valid")
  private String email;

  private String phone;
}

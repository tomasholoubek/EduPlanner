package com.example.eduplannerbe.dto.user;

import com.example.eduplannerbe.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateDto {

  @NotBlank(message = "Username is required")
  private String username;

  @NotBlank(message = "Name is required")
  private String name;

  @NotBlank(message = "Email is required")
  @Email(message = "Email must be valid")
  private String email;

  @NotNull(message = "Roles are required")
  private Set<UserRole> roles;

  @NotBlank(message = "Password is required")
  private String password;

  private String phone;
}

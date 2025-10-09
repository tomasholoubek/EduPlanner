package com.example.eduplannerbe.dto.auth;

import com.example.eduplannerbe.dto.user.UserDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {

  private String token;
  private String refreshToken;
  private UserDto user;
}

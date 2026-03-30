package com.example.eduplannerbe.service;

import com.example.eduplannerbe.dto.auth.AuthResponseDto;
import com.example.eduplannerbe.dto.auth.LoginRequestDto;
import com.example.eduplannerbe.dto.auth.RefreshTokenRequestDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.mapper.UserMapper;
import com.example.eduplannerbe.security.JwtTokenProvider;
import com.example.eduplannerbe.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

  private final AuthenticationManager authenticationManager;
  private final JwtTokenProvider jwtTokenProvider;
  private final UserMapper userMapper;

  /**
   * Přihlásí uživatele pomocí uživatelského jména a hesla a vrátí přístupový a obnovovací token.
   *
   * @param request DTO s přihlašovacími údaji (uživatelské jméno, heslo)
   * @return DTO s přístupovým tokenem, obnovovacím tokenem a informacemi o uživateli
   */
  public AuthResponseDto login(LoginRequestDto request) {
    log.info("Attempting login for user: {}", request.getUsername());

    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.getUsername(),
            request.getPassword()
        )
    );

    SecurityContextHolder.getContext().setAuthentication(authentication);
    User user = (User) authentication.getPrincipal();

    String token = jwtTokenProvider.generateToken(user);
    String refreshToken = jwtTokenProvider.generateRefreshToken(user);

    log.info("User {} logged in successfully", user.getUsername());

    return AuthResponseDto.builder()
        .token(token)
        .refreshToken(refreshToken)
        .user(userMapper.toDto(user))
        .build();
  }

  /**
   * Obnoví přístupový token pomocí platného obnovovacího tokenu.
   *
   * @param request DTO s obnovovacím tokenem
   * @return DTO s novým přístupovým tokenem, novým obnovovacím tokenem a informacemi o uživateli
   * @throws RuntimeException pokud je obnovovací token neplatný
   */
  public AuthResponseDto refreshToken(RefreshTokenRequestDto request) {
    String refreshToken = request.getRefreshToken();

    // Extract user details directly from refresh token
    User user = (User) jwtTokenProvider.getUserDetailsFromToken(refreshToken);

    if (user == null) {
      throw new RuntimeException("Invalid refresh token");
    }

    String newToken = jwtTokenProvider.generateToken(user);
    String newRefreshToken = jwtTokenProvider.generateRefreshToken(user);

    log.info("Token refreshed for user: {}", user.getUsername());

    return AuthResponseDto.builder()
        .token(newToken)
        .refreshToken(newRefreshToken)
        .user(userMapper.toDto(user))
        .build();
  }

  /**
   * Vrátí informace o aktuálně přihlášeném uživateli.
   *
   * @return DTO s informacemi o přihlášeném uživateli
   */
  public UserDto getCurrentUser() {
    User user = AuthUtil.getCurrentUser();
    return userMapper.toDto(user);
  }
}

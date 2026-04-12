package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.auth.AuthResponseDto;
import com.example.eduplannerbe.dto.auth.LoginRequestDto;
import com.example.eduplannerbe.dto.auth.RefreshTokenRequestDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication management endpoints")
public class AuthController {

  private final AuthService authService;

  @PostMapping("/login")
  @Operation(summary = "Přihlášení", description = "Ověří uživatelské jméno a heslo a vrátí JWT přístupový token a obnovovací token.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Přihlášení úspěšné"),
      @ApiResponse(responseCode = "401", description = "Neplatné přihlašovací údaje")
  })
  public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
    log.info("Login request for user: {}", request.getUsername());
    AuthResponseDto response = authService.login(request);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/refresh")
  @Operation(summary = "Obnovení tokenu", description = "Vygeneruje nový přístupový token pomocí platného obnovovacího tokenu.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Token obnoven"),
      @ApiResponse(responseCode = "401", description = "Neplatný nebo expirovaný obnovovací token")
  })
  public ResponseEntity<AuthResponseDto> refreshToken(@Valid @RequestBody RefreshTokenRequestDto request) {
    log.info("Token refresh request");
    AuthResponseDto response = authService.refreshToken(request);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/me")
  @Operation(summary = "Aktuální uživatel", description = "Vrátí informace o aktuálně přihlášeném uživateli na základě JWT tokenu.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Uživatel vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token")
  })
  public ResponseEntity<UserDto> getCurrentUser() {
    log.info("Get current user request");
    UserDto user = authService.getCurrentUser();
    return ResponseEntity.ok(user);
  }
}

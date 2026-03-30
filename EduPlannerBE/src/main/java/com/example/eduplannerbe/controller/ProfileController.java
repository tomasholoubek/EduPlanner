package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.profile.ChangePasswordDto;
import com.example.eduplannerbe.dto.profile.ProfileUpdateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.facade.ProfileFacade;
import com.example.eduplannerbe.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
@Tag(name = "Profile Controller", description = "API for managing user profile and password")
public class ProfileController {

  private final ProfileFacade profileFacade;

  @GetMapping
  @Operation(summary = "Získat profil přihlášeného uživatele", description = "Vrátí profil aktuálně přihlášeného uživatele.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Profil vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token")
  })
  public ResponseEntity<UserDto> getProfile() {
    String userId = AuthUtil.getCurrentUserId();
    return ResponseEntity.ok(profileFacade.getProfile(userId));
  }

  @PutMapping
  @Operation(summary = "Aktualizovat profil přihlášeného uživatele", description = "Aktualizuje jméno a e-mail aktuálně přihlášeného uživatele.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Profil aktualizován"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "409", description = "E-mail je již použit jiným uživatelem")
  })
  public ResponseEntity<UserDto> updateProfile(@Valid @RequestBody ProfileUpdateDto updateDto) {
    String userId = AuthUtil.getCurrentUserId();
    return ResponseEntity.ok(profileFacade.updateProfile(userId, updateDto));
  }

  @PostMapping("/change-password")
  @Operation(summary = "Změna hesla", description = "Změní heslo aktuálně přihlášeného uživatele po ověření stávajícího hesla.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Heslo změněno"),
      @ApiResponse(responseCode = "400", description = "Stávající heslo není správné nebo neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token")
  })
  public ResponseEntity<Void> changePassword(
      @Valid @RequestBody ChangePasswordDto changePasswordDto) {
    String userId = AuthUtil.getCurrentUserId();
    profileFacade.changePassword(userId, changePasswordDto);
    return ResponseEntity.ok().build();
  }
}

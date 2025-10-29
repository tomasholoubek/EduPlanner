package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.profile.ChangePasswordDto;
import com.example.eduplannerbe.dto.profile.ProfileUpdateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.facade.ProfileFacade;
import com.example.eduplannerbe.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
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
  private final AuthUtil authUtil;

  @GetMapping
  @Operation(summary = "Get current user profile", description = "Returns the profile of the currently authenticated user")
  public ResponseEntity<UserDto> getProfile() {
    String userId = authUtil.getCurrentUserId();
    return ResponseEntity.ok(profileFacade.getProfile(userId));
  }

  @PutMapping
  @Operation(summary = "Update current user profile", description = "Updates the profile of the currently authenticated user")
  public ResponseEntity<UserDto> updateProfile(@Valid @RequestBody ProfileUpdateDto updateDto) {
    String userId = authUtil.getCurrentUserId();
    return ResponseEntity.ok(profileFacade.updateProfile(userId, updateDto));
  }

  @PostMapping("/change-password")
  @Operation(summary = "Change password", description = "Changes the password for the currently authenticated user")
  public ResponseEntity<Void> changePassword(
      @Valid @RequestBody ChangePasswordDto changePasswordDto) {
    String userId = authUtil.getCurrentUserId();
    profileFacade.changePassword(userId, changePasswordDto);
    return ResponseEntity.ok().build();
  }
}

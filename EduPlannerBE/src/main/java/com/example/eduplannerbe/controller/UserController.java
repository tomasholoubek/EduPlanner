package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.user.UserCreateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.dto.user.UserFilterDto;
import com.example.eduplannerbe.dto.user.UserSubjectsUpdateDto;
import com.example.eduplannerbe.dto.user.UserUpdateDto;
import com.example.eduplannerbe.facade.UserFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User Controller", description = "API for managing users (Admin only)")
public class UserController {

  private final UserFacade userFacade;

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Create a new user", description = "Creates a new user (Admin only)")
  public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserCreateDto createDto) {
    return new ResponseEntity<>(userFacade.createUser(createDto), HttpStatus.CREATED);
  }

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Get all users with filters", description = "Returns a list of users with optional filters (Admin and headmaster only)")
  public ResponseEntity<List<UserDto>> getAllUsers(
      @RequestParam(required = false) String role,
      @RequestParam(required = false) Boolean isActive,
      @RequestParam(required = false) String searchQuery) {

    UserFilterDto filterDto = UserFilterDto.builder()
        .role(role != null ? com.example.eduplannerbe.enums.UserRole.valueOf(role) : null)
        .isActive(isActive)
        .searchQuery(searchQuery)
        .build();

    return ResponseEntity.ok(userFacade.getAllUsers(filterDto));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get user by ID", description = "Returns details of a user with given id")
  public ResponseEntity<UserDto> getUserById(@PathVariable String id) {
    return ResponseEntity.ok(userFacade.getUserById(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update user", description = "Updates a user's information")
  public ResponseEntity<UserDto> updateUser(@PathVariable String id,
      @Valid @RequestBody UserUpdateDto updateDto) {
    return ResponseEntity.ok(userFacade.updateUser(id, updateDto));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Delete user", description = "Deletes a user (Admin only)")
  public ResponseEntity<Void> deleteUser(@PathVariable String id) {
    userFacade.deleteUser(id);
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/{id}/activate")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Activate user", description = "Activates a user account (Admin only)")
  public ResponseEntity<UserDto> activateUser(@PathVariable String id) {
    return ResponseEntity.ok(userFacade.activateUser(id));
  }

  @PatchMapping("/{id}/deactivate")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Deactivate user", description = "Deactivates a user account (Admin only)")
  public ResponseEntity<UserDto> deactivateUser(@PathVariable String id) {
    return ResponseEntity.ok(userFacade.deactivateUser(id));
  }

  @PostMapping("/{id}/reset-password")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Reset user password", description = "Resets a user's password to a random value (Admin only)")
  public ResponseEntity<Void> resetPassword(@PathVariable String id) {
    userFacade.resetPassword(id);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{userId}/subjects/{subjectId}")
  @PreAuthorize("hasRole('HEADMASTER') or hasRole('ADMIN')")
  @Operation(summary = "Assign subject to user", description = "Assigns a subject to a user (Headmaster and Admin only)")
  public ResponseEntity<UserDto> assignSubjectToUser(@PathVariable String userId,
      @PathVariable String subjectId) {
    return ResponseEntity.ok(userFacade.assignSubjectToUser(userId, subjectId));
  }

  @DeleteMapping("/{userId}/subjects/{subjectId}")
  @PreAuthorize("hasRole('HEADMASTER') or hasRole('ADMIN')")
  @Operation(summary = "Remove subject from user", description = "Removes a subject assignment from a user (Headmaster and Admin only)")
  public ResponseEntity<UserDto> removeSubjectFromUser(@PathVariable String userId,
      @PathVariable String subjectId) {
    return ResponseEntity.ok(userFacade.removeSubjectFromUser(userId, subjectId));
  }

  @PutMapping("/{id}/subjects")
  @PreAuthorize("hasRole('HEADMASTER') or hasRole('ADMIN')")
  @Operation(summary = "Add subjects to user", description = "Adds subjects to a user without replacing existing ones (Headmaster and Admin only)")
  public ResponseEntity<UserDto> addSubjectsToUser(@PathVariable String id,
      @Valid @RequestBody UserSubjectsUpdateDto updateDto) {
    return ResponseEntity.ok(userFacade.addSubjectsToUser(id, updateDto));
  }
}

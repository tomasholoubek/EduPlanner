package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.user.UserCreateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.dto.user.UserFilterDto;
import com.example.eduplannerbe.dto.user.UserSubjectsUpdateDto;
import com.example.eduplannerbe.dto.user.UserUpdateDto;
import com.example.eduplannerbe.facade.UserFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
  @Operation(summary = "Vytvořit uživatele", description = "Vytvoří nového uživatele se zadanými rolemi. (Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Uživatel vytvořen"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "409", description = "Uživatelské jméno nebo e-mail již existuje")
  })
  public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserCreateDto createDto) {
    return new ResponseEntity<>(userFacade.createUser(createDto), HttpStatus.CREATED);
  }

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Získat všechny uživatele", description = "Vrátí seznam uživatelů s volitelným filtrováním podle role, aktivity a vyhledávacího dotazu. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Seznam uživatelů vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění")
  })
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
  @Operation(summary = "Získat uživatele podle ID", description = "Vrátí detail uživatele se zadaným ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Uživatel nalezen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<UserDto> getUserById(@PathVariable String id) {
    return ResponseEntity.ok(userFacade.getUserById(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Aktualizovat uživatele", description = "Aktualizuje informace o uživateli (jméno, e-mail, role, aktivita).")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Uživatel aktualizován"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen"),
      @ApiResponse(responseCode = "409", description = "Uživatelské jméno nebo e-mail je obsazeno")
  })
  public ResponseEntity<UserDto> updateUser(@PathVariable String id,
      @Valid @RequestBody UserUpdateDto updateDto) {
    return ResponseEntity.ok(userFacade.updateUser(id, updateDto));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Smazat uživatele", description = "Trvale odstraní uživatele ze systému. (Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Uživatel smazán"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<Void> deleteUser(@PathVariable String id) {
    userFacade.deleteUser(id);
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/{id}/activate")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Aktivovat uživatele", description = "Aktivuje uživatelský účet (isActive = true). (Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Uživatel aktivován"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<UserDto> activateUser(@PathVariable String id) {
    return ResponseEntity.ok(userFacade.activateUser(id));
  }

  @PatchMapping("/{id}/deactivate")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Deaktivovat uživatele", description = "Deaktivuje uživatelský účet (isActive = false). (Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Uživatel deaktivován"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<UserDto> deactivateUser(@PathVariable String id) {
    return ResponseEntity.ok(userFacade.deactivateUser(id));
  }

  @PostMapping("/{id}/reset-password")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Resetovat heslo uživatele", description = "Vygeneruje nové náhodné heslo a odešle ho uživateli. (Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Heslo resetováno"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<Void> resetPassword(@PathVariable String id) {
    userFacade.resetPassword(id);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{userId}/subjects/{subjectId}")
  @PreAuthorize("hasRole('HEADMASTER') or hasRole('ADMIN')")
  @Operation(summary = "Přiřadit předmět uživateli", description = "Přiřadí konkrétní předmět uživateli. Pokud již přiřazen je, operace je bezpečně ignorována. (Headmaster a Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Předmět přiřazen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<UserDto> assignSubjectToUser(@PathVariable String userId,
      @PathVariable String subjectId) {
    return ResponseEntity.ok(userFacade.assignSubjectToUser(userId, subjectId));
  }

  @DeleteMapping("/{userId}/subjects/{subjectId}")
  @PreAuthorize("hasRole('HEADMASTER') or hasRole('ADMIN')")
  @Operation(summary = "Odebrat předmět uživateli", description = "Odebere přiřazení předmětu od uživatele. Pokud přiřazení neexistuje, operace je bezpečně ignorována. (Headmaster a Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Předmět odebrán"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<UserDto> removeSubjectFromUser(@PathVariable String userId,
      @PathVariable String subjectId) {
    return ResponseEntity.ok(userFacade.removeSubjectFromUser(userId, subjectId));
  }

  @PutMapping("/{id}/subjects")
  @PreAuthorize("hasRole('HEADMASTER') or hasRole('ADMIN')")
  @Operation(summary = "Hromadné přiřazení předmětů uživateli", description = "Přidá seznam předmětů uživateli bez nahrazení stávajících. Duplicity jsou ignorovány. (Headmaster a Admin)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Předměty přiřazeny"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Uživatel nenalezen")
  })
  public ResponseEntity<UserDto> addSubjectsToUser(@PathVariable String id,
      @Valid @RequestBody UserSubjectsUpdateDto updateDto) {
    return ResponseEntity.ok(userFacade.addSubjectsToUser(id, updateDto));
  }
}

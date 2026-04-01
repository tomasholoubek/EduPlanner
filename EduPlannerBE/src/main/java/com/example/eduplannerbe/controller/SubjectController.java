package com.example.eduplannerbe.controller;

import com.example.eduplannerbe.dto.subject.SubjectDto;
import com.example.eduplannerbe.facade.SubjectFacade;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subject")
@RequiredArgsConstructor
@Tag(name = "Subject Controller", description = "API for managing subjects")
public class SubjectController {

  private final SubjectFacade facade;

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Vytvořit předmět", description = "Vytvoří nový předmět. Název musí být unikátní. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Předmět vytvořen"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "409", description = "Předmět s tímto názvem již existuje")
  })
  public ResponseEntity<SubjectDto> createSubject(@Valid @RequestBody SubjectDto subjectDto) {
    return new ResponseEntity<>(facade.createSubject(subjectDto), HttpStatus.CREATED);
  }


  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('HEADMASTER')")
  @Operation(summary = "Aktualizovat předmět", description = "Aktualizuje název a metadata předmětu. (Admin a Headmaster)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Předmět aktualizován"),
      @ApiResponse(responseCode = "400", description = "Neplatná data"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Nedostatečná oprávnění"),
      @ApiResponse(responseCode = "404", description = "Předmět nenalezen")
  })
  public ResponseEntity<SubjectDto> updateSubject(@PathVariable String id,
      @Valid @RequestBody SubjectDto subjectDto) {
    return ResponseEntity.ok(facade.updateSubject(id, subjectDto));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Získat předmět podle ID", description = "Vrátí detail předmětu se zadaným ID.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Předmět nalezen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token"),
      @ApiResponse(responseCode = "403", description = "Předmět není přiřazen přihlášenému učiteli"),
      @ApiResponse(responseCode = "404", description = "Předmět nenalezen")
  })
  public ResponseEntity<SubjectDto> getSubjectById(@PathVariable String id) {
    return ResponseEntity.ok(facade.getSubjectById(id));
  }

  @GetMapping
  @Operation(summary = "Získat všechny předměty", description = "Vrátí seznam předmětů seřazených dle české abecedy. Role TEACHER vidí pouze přiřazené předměty.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Seznam předmětů vrácen"),
      @ApiResponse(responseCode = "401", description = "Chybí nebo neplatný JWT token")
  })
  public ResponseEntity<List<SubjectDto>> getAllSubjects() {
    return ResponseEntity.ok(facade.getAllSubjects());
  }
}

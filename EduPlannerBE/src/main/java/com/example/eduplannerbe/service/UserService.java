package com.example.eduplannerbe.service;

import com.example.eduplannerbe.dto.user.UserFilterDto;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Vytvoří nového uživatele. Ověří unikátnost uživatelského jména i e-mailu.
   *
   * @param user uživatel k vytvoření (heslo musí být předem zakódováno)
   * @return uložený uživatel
   * @throws EduPlannerException pokud uživatelské jméno nebo e-mail již existuje (HTTP 409)
   */
  public User createUser(User user) {
    Optional<User> existingUserByUsername = userRepository.findByUsername(user.getUsername());
    if (existingUserByUsername.isPresent()) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.USER_ALREADY_EXISTS,
          "User with username " + user.getUsername() + " already exists");
    }

    Optional<User> existingUserByEmail = userRepository.findByEmail(user.getEmail());
    if (existingUserByEmail.isPresent()) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.USER_ALREADY_EXISTS,
          "User with email " + user.getEmail() + " already exists");
    }

    return userRepository.save(user);
  }

  /**
   * Vrátí uživatele podle ID.
   *
   * @param id ID uživatele
   * @return nalezený uživatel
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public User getUserById(String id) {
    return userRepository.findById(id).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "User with id " + id + " not found"));
  }

  /**
   * Vrátí seznam všech uživatelů volitelně filtrovaných dle role, aktivity a vyhledávacího dotazu.
   *
   * @param filterDto filtrovací kritéria; pokud je {@code null}, vrátí všechny uživatele
   * @return seznam uživatelů splňujících zadaná kritéria
   */
  public List<User> getAllUsers(UserFilterDto filterDto) {
    List<User> users = userRepository.findAll();

    if (filterDto == null) {
      return users;
    }

    return users.stream()
        .filter(user -> filterDto.getRole() == null || user.getRoles().contains(filterDto.getRole()))
        .filter(user -> filterDto.getIsActive() == null || user.getIsActive().equals(filterDto.getIsActive()))
        .filter(user -> filterDto.getSearchQuery() == null || filterDto.getSearchQuery().isEmpty() ||
            matchesSearchQuery(user, filterDto.getSearchQuery()))
        .collect(Collectors.toList());
  }

  /**
   * Ověří, zda uživatel odpovídá zadanému vyhledávacímu dotazu (jméno, e-mail nebo uživatelské jméno).
   *
   * @param user  uživatel k prověření
   * @param query vyhledávací řetězec (porovnání bez rozlišení velikosti písmen)
   * @return {@code true} pokud uživatel odpovídá dotazu
   */
  private boolean matchesSearchQuery(User user, String query) {
    String lowerQuery = query.toLowerCase();
    return (user.getName() != null && user.getName().toLowerCase().contains(lowerQuery)) ||
        (user.getEmail() != null && user.getEmail().toLowerCase().contains(lowerQuery)) ||
        (user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerQuery));
  }

  /**
   * Aktualizuje uživatele. Ověří unikátnost uživatelského jména a e-mailu (vůči ostatním uživatelům).
   *
   * @param user uživatel s aktualizovanými daty (musí obsahovat platné ID)
   * @return uložený uživatel
   * @throws EduPlannerException pokud je uživatelské jméno nebo e-mail obsazeno jiným uživatelem (HTTP 409)
   */
  public User updateUser(User user) {
    // Check if username is being changed and if it's already taken
    Optional<User> existingUserWithUsername = userRepository.findByUsername(user.getUsername());
    if (existingUserWithUsername.isPresent() && !existingUserWithUsername.get().getId().equals(user.getId())) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.USER_ALREADY_EXISTS,
          "Username " + user.getUsername() + " is already in use");
    }

    // Check if email is being changed and if it's already taken
    Optional<User> existingUserWithEmail = userRepository.findByEmail(user.getEmail());
    if (existingUserWithEmail.isPresent() && !existingUserWithEmail.get().getId().equals(user.getId())) {
      throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.USER_ALREADY_EXISTS,
          "Email " + user.getEmail() + " is already in use");
    }

    return userRepository.save(user);
  }

  /**
   * Smaže uživatele podle ID.
   *
   * @param id ID uživatele k odstranění
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public void deleteUser(String id) {
    User user = getUserById(id);
    userRepository.delete(user);
  }

  /**
   * Aktivuje uživatelský účet (nastaví {@code isActive = true}).
   *
   * @param id ID uživatele
   * @return aktualizovaný uživatel
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public User activateUser(String id) {
    User user = getUserById(id);
    user.setIsActive(true);
    return userRepository.save(user);
  }

  /**
   * Deaktivuje uživatelský účet (nastaví {@code isActive = false}).
   *
   * @param id ID uživatele
   * @return aktualizovaný uživatel
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public User deactivateUser(String id) {
    User user = getUserById(id);
    user.setIsActive(false);
    return userRepository.save(user);
  }

  /**
   * Resetuje heslo uživatele na novou hodnotu. Heslo je zakódováno před uložením.
   *
   * @param id          ID uživatele
   * @param newPassword nové heslo v plaintextu
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public void resetPassword(String id, String newPassword) {
    User user = getUserById(id);
    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);
  }

  /**
   * Přiřadí předmět uživateli. Pokud předmět již je přiřazen, operace je bez efektu.
   *
   * @param userId    ID uživatele
   * @param subjectId ID předmětu k přiřazení
   * @return aktualizovaný uživatel
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public User assignSubjectToUser(String userId, String subjectId) {
    User user = getUserById(userId);
    if (Objects.isNull(user.getSubjectIds())) {
      user.setSubjectIds(new ArrayList<>());
    }
    if (!user.getSubjectIds().contains(subjectId)) {
      user.getSubjectIds().add(subjectId);
      userRepository.save(user);
    }
    return user;
  }

  /**
   * Odebere přiřazení předmětu od uživatele. Pokud předmět přiřazen není, operace je bez efektu.
   *
   * @param userId    ID uživatele
   * @param subjectId ID předmětu k odebrání
   * @return aktualizovaný uživatel
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public User removeSubjectFromUser(String userId, String subjectId) {
    User user = getUserById(userId);
    if (Objects.nonNull(user.getSubjectIds())) {
      user.getSubjectIds().remove(subjectId);
      userRepository.save(user);
    }
    return user;
  }

  /**
   * Přiřadí seznam předmětů uživateli. Předměty, které jsou již přiřazeny, jsou přeskočeny.
   *
   * @param userId     ID uživatele
   * @param subjectIds seznam ID předmětů k přiřazení
   * @return aktualizovaný uživatel
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public User addSubjectsToUser(String userId, List<String> subjectIds) {
    User user = getUserById(userId);
    if (Objects.isNull(user.getSubjectIds())) {
      user.setSubjectIds(new ArrayList<>());
    }
    subjectIds.stream()
        .filter(id -> !user.getSubjectIds().contains(id))
        .forEach(user.getSubjectIds()::add);
    return userRepository.save(user);
  }
}

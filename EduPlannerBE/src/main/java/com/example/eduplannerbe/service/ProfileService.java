package com.example.eduplannerbe.service;

import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.UserRepository;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Vrátí profil uživatele podle ID.
   *
   * @param userId ID uživatele
   * @return entita uživatele
   * @throws EduPlannerException pokud uživatel neexistuje (HTTP 404)
   */
  public User getProfile(String userId) {
    return userRepository.findById(userId).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "User not found"));
  }

  /**
   * Aktualizuje profil uživatele. Při změně e-mailu ověří, že nový e-mail není obsazen jiným uživatelem.
   *
   * @param user          uživatel s aktualizovanými daty
   * @param originalEmail původní e-mail před změnou (pro detekci změny)
   * @return uložená entita uživatele
   * @throws EduPlannerException pokud je nový e-mail již použit jiným uživatelem (HTTP 409)
   */
  public User updateProfile(User user, String originalEmail) {
    if (Objects.nonNull(user.getEmail()) && !user.getEmail().equals(originalEmail)) {
      Optional<User> existingUserWithEmail = userRepository.findByEmail(user.getEmail());
      if (existingUserWithEmail.isPresent() && !existingUserWithEmail.get().getId()
          .equals(user.getId())) {
        throw new EduPlannerException(HttpStatus.CONFLICT, EduPlannerErrorKey.USER_ALREADY_EXISTS,
            "Email " + user.getEmail() + " is already in use");
      }
    }

    return userRepository.save(user);
  }

  /**
   * Změní heslo uživatele po ověření stávajícího hesla.
   *
   * @param userId          ID uživatele
   * @param currentPassword aktuální heslo v plaintextu
   * @param newPassword     nové heslo v plaintextu (bude zakódováno před uložením)
   * @throws EduPlannerException pokud aktuální heslo není správné (HTTP 400)
   */
  public void changePassword(String userId, String currentPassword, String newPassword) {
    User user = getProfile(userId);

    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST, EduPlannerErrorKey.INCORRECT_PASSWORD,
          "Current password is incorrect");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);
  }
}

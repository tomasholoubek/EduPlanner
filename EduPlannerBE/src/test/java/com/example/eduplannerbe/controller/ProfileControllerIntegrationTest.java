package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.profile.ChangePasswordDto;
import com.example.eduplannerbe.dto.profile.ProfileUpdateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

class ProfileControllerIntegrationTest extends AbstractIntegrationTest {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Test
  void shouldGetCurrentUserProfile() {
    // Given - Create a user
    User user = User.builder()
        .username("walter.white")
        .email("walter.white@graymatter.com")
        .password(passwordEncoder.encode("password123"))
        .name("Walter White")
        .roles(Set.of(UserRole.TEACHER))
        .phone("505-503-4455")
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    // When
    UserDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/profile")
        .header(AUTHORIZATION, getTokenForUser(savedUser))
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(savedUser.getId(), responseBody.getId());
    Assertions.assertEquals("walter.white", responseBody.getUsername());
    Assertions.assertEquals("walter.white@graymatter.com", responseBody.getEmail());
    Assertions.assertEquals("Walter White", responseBody.getName());
    Assertions.assertEquals("505-503-4455", responseBody.getPhone());
    Assertions.assertEquals(Set.of(UserRole.TEACHER), responseBody.getRoles());
    Assertions.assertTrue(responseBody.getIsActive());
  }

  @Test
  void shouldUpdateCurrentUserProfile() {
    // Given - Create a user
    User user = User.builder()
        .username("tyler.durden")
        .email("tyler.durden@paperstreet.com")
        .password(passwordEncoder.encode("password123"))
        .name("Tyler Durden")
        .roles(Set.of(UserRole.TEACHER))
        .phone("555-0199")
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    // Prepare update DTO
    ProfileUpdateDto updateDto = ProfileUpdateDto.builder()
        .name("Tyler B. Durden")
        .email("tyler.durden@fightclub.com")
        .phone("555-0142")
        .build();

    // When
    UserDto responseBody = webTestClient.put()
        .uri(apiConfig.getApiPrefix() + "/profile")
        .header(AUTHORIZATION, getTokenForUser(savedUser))
        .bodyValue(updateDto)
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(savedUser.getId(), responseBody.getId());
    Assertions.assertEquals("Tyler B. Durden", responseBody.getName());
    Assertions.assertEquals("tyler.durden@fightclub.com", responseBody.getEmail());
    Assertions.assertEquals("555-0142", responseBody.getPhone());

    // Verify in database
    User updatedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertEquals("Tyler B. Durden", updatedUser.getName());
    Assertions.assertEquals("tyler.durden@fightclub.com", updatedUser.getEmail());
    Assertions.assertEquals("555-0142", updatedUser.getPhone());
  }

  @Test
  void shouldNotUpdateProfileWithDuplicateEmail() {
    // Given - Create two users
    User user1 = User.builder()
        .username("walter.white")
        .email("walter.white@graymatter.com")
        .password(passwordEncoder.encode("password123"))
        .name("Walter White")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    userRepository.save(user1);

    User user2 = User.builder()
        .username("jesse.pinkman")
        .email("jesse.pinkman@capncook.com")
        .password(passwordEncoder.encode("password123"))
        .name("Jesse Pinkman")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser2 = userRepository.save(user2);

    // Try to update Jesse's profile with Walter's email
    ProfileUpdateDto updateDto = ProfileUpdateDto.builder()
        .name("Jesse Pinkman")
        .email("walter.white@graymatter.com")
        .build();

    // When & Then
    webTestClient.put()
        .uri(apiConfig.getApiPrefix() + "/profile")
        .header(AUTHORIZATION, getTokenForUser(savedUser2))
        .bodyValue(updateDto)
        .exchange()
        .expectStatus().isEqualTo(409); // Conflict
  }

  @Test
  void shouldChangePassword() {
    // Given - Create a user
    User user = User.builder()
        .username("walter.white")
        .email("heisenberg@empire.com")
        .password(passwordEncoder.encode("IAmTheDanger123"))
        .name("Walter White")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    // Prepare change password DTO
    ChangePasswordDto changePasswordDto = ChangePasswordDto.builder()
        .currentPassword("IAmTheDanger123")
        .newPassword("SayMyName456")
        .confirmPassword("SayMyName456")
        .build();

    // When
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/profile/change-password")
        .header(AUTHORIZATION, getTokenForUser(savedUser))
        .bodyValue(changePasswordDto)
        .exchange()
        .expectStatus().isOk();

    // Then - Verify password was changed in database
    User updatedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertTrue(passwordEncoder.matches("SayMyName456", updatedUser.getPassword()));
    Assertions.assertFalse(passwordEncoder.matches("IAmTheDanger123", updatedUser.getPassword()));
  }

  @Test
  void shouldNotChangePasswordWithIncorrectCurrentPassword() {
    // Given - Create a user
    User user = User.builder()
        .username("jesse.pinkman")
        .email("jesse@capncook.com")
        .password(passwordEncoder.encode("YeahScience123"))
        .name("Jesse Pinkman")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    // Prepare change password DTO with wrong current password
    ChangePasswordDto changePasswordDto = ChangePasswordDto.builder()
        .currentPassword("WrongPassword")
        .newPassword("Magnets456")
        .confirmPassword("Magnets456")
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/profile/change-password")
        .header(AUTHORIZATION, getTokenForUser(savedUser))
        .bodyValue(changePasswordDto)
        .exchange()
        .expectStatus().isBadRequest();

    // Verify password was NOT changed
    User unchangedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertTrue(passwordEncoder.matches("YeahScience123", unchangedUser.getPassword()));
  }

  @Test
  void shouldNotChangePasswordWhenPasswordsDoNotMatch() {
    // Given - Create a user
    User user = User.builder()
        .username("tyler.durden")
        .email("tyler@projectmayhem.com")
        .password(passwordEncoder.encode("HisNameWasRobert123"))
        .name("Tyler Durden")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    // Prepare change password DTO with mismatched passwords
    ChangePasswordDto changePasswordDto = ChangePasswordDto.builder()
        .currentPassword("HisNameWasRobert123")
        .newPassword("FirstRule456")
        .confirmPassword("SecondRule789")
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/profile/change-password")
        .header(AUTHORIZATION, getTokenForUser(savedUser))
        .bodyValue(changePasswordDto)
        .exchange()
        .expectStatus().isBadRequest();

    // Verify password was NOT changed
    User unchangedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertTrue(passwordEncoder.matches("HisNameWasRobert123", unchangedUser.getPassword()));
  }

  @Test
  void shouldNotChangePasswordWhenTooShort() {
    // Given - Create a user
    User user = User.builder()
        .username("walter.white")
        .email("walter@lospolloshermanos.com")
        .password(passwordEncoder.encode("Heisenberg123"))
        .name("Walter White")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    // Prepare change password DTO with password shorter than 8 characters
    ChangePasswordDto changePasswordDto = ChangePasswordDto.builder()
        .currentPassword("Heisenberg123")
        .newPassword("Blue")
        .confirmPassword("Blue")
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/profile/change-password")
        .header(AUTHORIZATION, getTokenForUser(savedUser))
        .bodyValue(changePasswordDto)
        .exchange()
        .expectStatus().isBadRequest();

    // Verify password was NOT changed
    User unchangedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertTrue(passwordEncoder.matches("Heisenberg123", unchangedUser.getPassword()));
  }

  @Test
  void shouldRequireAuthentication() {
    // When & Then - GET profile without token
    webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/profile")
        .exchange()
        .expectStatus().isUnauthorized();

    // When & Then - PUT profile without token
    ProfileUpdateDto updateDto = ProfileUpdateDto.builder()
        .name("Test")
        .email("test@example.com")
        .build();

    webTestClient.put()
        .uri(apiConfig.getApiPrefix() + "/profile")
        .bodyValue(updateDto)
        .exchange()
        .expectStatus().isUnauthorized();

    // When & Then - POST change password without token
    ChangePasswordDto changePasswordDto = ChangePasswordDto.builder()
        .currentPassword("old")
        .newPassword("newPassword123")
        .confirmPassword("newPassword123")
        .build();

    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/profile/change-password")
        .bodyValue(changePasswordDto)
        .exchange()
        .expectStatus().isUnauthorized();
  }
}

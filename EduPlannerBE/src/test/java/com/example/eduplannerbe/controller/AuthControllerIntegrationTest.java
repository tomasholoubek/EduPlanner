package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.auth.AuthResponseDto;
import com.example.eduplannerbe.dto.auth.LoginRequestDto;
import com.example.eduplannerbe.dto.auth.RefreshTokenRequestDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.UserRepository;
import com.example.eduplannerbe.testdata.UserTestBuilder;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class AuthControllerIntegrationTest extends AbstractIntegrationTest {

  @Autowired
  private UserRepository userRepository;

  @Test
  void shouldLoginWithValidCredentials() {
    // Given - Create a user in database
    User user = UserTestBuilder.customUser("testuser", "test@example.com", "password123",
        Set.of(UserRole.TEACHER));
    userRepository.save(user);

    LoginRequestDto loginRequest = LoginRequestDto.builder()
        .username("testuser")
        .password("password123")
        .build();

    // When
    AuthResponseDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/login")
        .bodyValue(loginRequest)
        .exchange()
        .expectStatus().isOk()
        .expectBody(AuthResponseDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertNotNull(responseBody.getToken());
    Assertions.assertNotNull(responseBody.getRefreshToken());
    Assertions.assertNotNull(responseBody.getUser());
    Assertions.assertEquals("testuser", responseBody.getUser().getUsername());
    Assertions.assertEquals("test@example.com", responseBody.getUser().getEmail());
    Assertions.assertTrue(responseBody.getUser().getRoles().contains(UserRole.TEACHER));
  }

  @Test
  void shouldFailLoginWithInvalidCredentials() {
    // Given - Create a user in database
    User user = UserTestBuilder.customUser("testuser", "test@example.com", "password123",
        Set.of(UserRole.TEACHER));
    userRepository.save(user);

    LoginRequestDto loginRequest = LoginRequestDto.builder()
        .username("testuser")
        .password("wrongpassword")
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/login")
        .bodyValue(loginRequest)
        .exchange()
        .expectStatus().isUnauthorized();
  }

  @Test
  void shouldFailLoginWithNonExistentUser() {
    // Given
    LoginRequestDto loginRequest = LoginRequestDto.builder()
        .username("nonexistent")
        .password("password123")
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/login")
        .bodyValue(loginRequest)
        .exchange()
        .expectStatus().isUnauthorized();
  }

  @Test
  void shouldRefreshTokenWithValidRefreshToken() {
    // Given - Create a user and get tokens
    User user = UserTestBuilder.customUser("testuser", "test@example.com", "password123",
        Set.of(UserRole.TEACHER));
    userRepository.save(user);

    LoginRequestDto loginRequest = LoginRequestDto.builder()
        .username("testuser")
        .password("password123")
        .build();

    AuthResponseDto loginResponse = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/login")
        .bodyValue(loginRequest)
        .exchange()
        .expectBody(AuthResponseDto.class)
        .returnResult()
        .getResponseBody();

    RefreshTokenRequestDto refreshRequest = RefreshTokenRequestDto.builder()
        .refreshToken(loginResponse.getRefreshToken())
        .build();

    // When
    AuthResponseDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/refresh")
        .bodyValue(refreshRequest)
        .exchange()
        .expectStatus().isOk()
        .expectBody(AuthResponseDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertNotNull(responseBody.getToken());
    Assertions.assertNotNull(responseBody.getRefreshToken());
    Assertions.assertNotNull(responseBody.getUser());
    Assertions.assertEquals("testuser", responseBody.getUser().getUsername());
  }

  @Test
  void shouldFailRefreshTokenWithInvalidToken() {
    // Given
    RefreshTokenRequestDto refreshRequest = RefreshTokenRequestDto.builder()
        .refreshToken("invalid-token")
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/refresh")
        .bodyValue(refreshRequest)
        .exchange()
        .expectStatus().isUnauthorized();
  }

  @Test
  void shouldGetCurrentUserWithValidToken() {
    // Given - Create a user and login
    User user = UserTestBuilder.customUser("testuser", "test@example.com", "password123",
        Set.of(UserRole.TEACHER, UserRole.HEADMASTER));
    userRepository.save(user);

    LoginRequestDto loginRequest = LoginRequestDto.builder()
        .username("testuser")
        .password("password123")
        .build();

    AuthResponseDto loginResponse = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/login")
        .bodyValue(loginRequest)
        .exchange()
        .expectBody(AuthResponseDto.class)
        .returnResult()
        .getResponseBody();

    // When
    UserDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/auth/me")
        .header(AUTHORIZATION, "Bearer " + loginResponse.getToken())
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals("testuser", responseBody.getUsername());
    Assertions.assertEquals("test@example.com", responseBody.getEmail());
    Assertions.assertEquals(2, responseBody.getRoles().size());
    Assertions.assertTrue(responseBody.getRoles().contains(UserRole.TEACHER));
    Assertions.assertTrue(responseBody.getRoles().contains(UserRole.HEADMASTER));
  }

  @Test
  void shouldFailGetCurrentUserWithoutToken() {
    // When & Then
    webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/auth/me")
        .exchange()
        .expectStatus().isUnauthorized();
  }

  @Test
  void shouldFailGetCurrentUserWithInvalidToken() {
    // When & Then
    webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/auth/me")
        .header(AUTHORIZATION, "Bearer invalid-token")
        .exchange()
        .expectStatus().isUnauthorized();
  }

  @Test
  void shouldLoginWithMultipleRoles() {
    // Given - Create a user with multiple roles
    User user = UserTestBuilder.customUser("admin", "admin@example.com", "admin123",
        Set.of(UserRole.TEACHER, UserRole.HEADMASTER, UserRole.ADMIN));
    userRepository.save(user);

    LoginRequestDto loginRequest = LoginRequestDto.builder()
        .username("admin")
        .password("admin123")
        .build();

    // When
    AuthResponseDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/login")
        .bodyValue(loginRequest)
        .exchange()
        .expectStatus().isOk()
        .expectBody(AuthResponseDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(3, responseBody.getUser().getRoles().size());
    Assertions.assertTrue(responseBody.getUser().getRoles().contains(UserRole.TEACHER));
    Assertions.assertTrue(responseBody.getUser().getRoles().contains(UserRole.HEADMASTER));
    Assertions.assertTrue(responseBody.getUser().getRoles().contains(UserRole.ADMIN));
  }

  @Test
  void shouldFailLoginWithEmptyCredentials() {
    // Given
    LoginRequestDto loginRequest = LoginRequestDto.builder()
        .username("")
        .password("")
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/auth/login")
        .bodyValue(loginRequest)
        .exchange()
        .expectStatus().isBadRequest();
  }
}

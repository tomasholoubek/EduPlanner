package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.user.UserCreateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.dto.user.UserUpdateDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserControllerIntegrationTest extends AbstractIntegrationTest {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private SubjectRepository subjectRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Test
  void shouldCreateUser() {
    // Given
    UserCreateDto createDto = UserCreateDto.builder()
        .username("john.doe")
        .name("John Doe")
        .email("john.doe@example.com")
        .password("password123")
        .roles(Set.of(UserRole.TEACHER))
        .phone("123456789")
        .build();

    // When
    UserDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/users")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .bodyValue(createDto)
        .exchange()
        .expectStatus().isCreated()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertNotNull(responseBody.getId());
    Assertions.assertEquals("John Doe", responseBody.getName());
    Assertions.assertEquals("john.doe@example.com", responseBody.getEmail());
    Assertions.assertEquals(Set.of(UserRole.TEACHER), responseBody.getRoles());
    Assertions.assertEquals("123456789", responseBody.getPhone());
    Assertions.assertTrue(responseBody.getIsActive());
    Assertions.assertNotNull(responseBody.getCreatedAt());

    // Verify in database
    User savedUser = userRepository.findByEmail("john.doe@example.com").orElseThrow();
    Assertions.assertEquals("John Doe", savedUser.getName());
    Assertions.assertTrue(passwordEncoder.matches("password123", savedUser.getPassword()));
  }

  @Test
  void shouldNotCreateUserWithDuplicateEmail() {
    // Given - Create first user
    User existingUser = User.builder()
        .username("existing_user")
        .email("existing@example.com")
        .password("password")
        .name("Existing User")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    userRepository.save(existingUser);

    // Try to create second user with same email
    UserCreateDto createDto = UserCreateDto.builder()
        .username("john.doe")
        .name("John Doe")
        .email("existing@example.com")
        .password("password123")
        .roles(Set.of(UserRole.TEACHER))
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/users")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .bodyValue(createDto)
        .exchange()
        .expectStatus().isEqualTo(409); // Conflict
  }

  @Test
  void shouldGetUserById() {
    // Given - Create a user
    User user = User.builder()
        .username("testuser")
        .email("test@example.com")
        .password("password")
        .name("Test User")
        .roles(Set.of(UserRole.TEACHER))
        .phone("987654321")
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    // When
    UserDto responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/users/{id}", savedUser.getId())
        .header(AUTHORIZATION, getToken())
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(savedUser.getId(), responseBody.getId());
    Assertions.assertEquals("Test User", responseBody.getName());
    Assertions.assertEquals("test@example.com", responseBody.getEmail());
  }

  @Test
  void shouldUpdateUser() {
    // Given - Create a user
    User user = User.builder()
        .username("updateuser")
        .email("update@example.com")
        .password("password")
        .name("Original Name")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
    User savedUser = userRepository.save(user);

    UserUpdateDto updateDto = UserUpdateDto.builder()
        .username("updated_username")
        .name("Updated Name")
        .email("updated@example.com")
        .phone("111222333")
        .build();

    // When
    UserDto responseBody = webTestClient.put()
        .uri(apiConfig.getApiPrefix() + "/users/{id}", savedUser.getId())
        .header(AUTHORIZATION, getToken())
        .bodyValue(updateDto)
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals("Updated Name", responseBody.getName());
    Assertions.assertEquals("updated@example.com", responseBody.getEmail());
    Assertions.assertEquals("111222333", responseBody.getPhone());

    // Verify in database
    User updatedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertEquals("Updated Name", updatedUser.getName());
    Assertions.assertEquals("updated@example.com", updatedUser.getEmail());
  }

  @Test
  void shouldGetAllUsersWithoutFilters() {
    // Given - Create multiple users
    User teacher1 = createTestUser("teacher1@example.com", "Teacher 1", UserRole.TEACHER, true);
    User teacher2 = createTestUser("teacher2@example.com", "Teacher 2", UserRole.TEACHER, false);
    User admin = createTestUser("admin@example.com", "Admin User", UserRole.ADMIN, true);

    userRepository.saveAll(List.of(teacher1, teacher2, admin));

    // When
    List<UserDto> responseBody = webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/users")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(3, responseBody.size());
  }

  @Test
  void shouldFilterUsersByRole() {
    // Given - Create multiple users
    User teacher1 = createTestUser("teacher1@example.com", "Teacher 1", UserRole.TEACHER, true);
    User teacher2 = createTestUser("teacher2@example.com", "Teacher 2", UserRole.TEACHER, true);
    User admin = createTestUser("admin@example.com", "Admin User", UserRole.ADMIN, true);

    userRepository.saveAll(List.of(teacher1, teacher2, admin));

    // When - Filter by TEACHER role
    List<UserDto> responseBody = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/users")
            .queryParam("role", "TEACHER")
            .build())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(2, responseBody.size());
    Assertions.assertTrue(responseBody.stream()
        .allMatch(user -> user.getRoles().contains(UserRole.TEACHER)));
  }

  @Test
  void shouldFilterUsersByActiveStatus() {
    // Given - Create multiple users
    User activeUser = createTestUser("active@example.com", "Active User", UserRole.TEACHER, true);
    User inactiveUser = createTestUser("inactive@example.com", "Inactive User", UserRole.TEACHER, false);

    userRepository.saveAll(List.of(activeUser, inactiveUser));

    // When - Filter by active status
    List<UserDto> responseBody = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/users")
            .queryParam("isActive", "true")
            .build())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(1, responseBody.size());
    Assertions.assertTrue(responseBody.get(0).getIsActive());
  }

  @Test
  void shouldFilterUsersBySearchQuery() {
    // Given - Create multiple users
    User john = createTestUser("john@example.com", "John Doe", UserRole.TEACHER, true);
    User jane = createTestUser("jane@example.com", "Jane Smith", UserRole.TEACHER, true);

    userRepository.saveAll(List.of(john, jane));

    // When - Search by name
    List<UserDto> responseBody = webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(apiConfig.getApiPrefix() + "/users")
            .queryParam("searchQuery", "john")
            .build())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk()
        .expectBodyList(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertEquals(1, responseBody.size());
    Assertions.assertTrue(responseBody.get(0).getName().toLowerCase().contains("john"));
  }

  @Test
  void shouldActivateUser() {
    // Given - Create an inactive user
    User user = createTestUser("inactive@example.com", "Inactive User", UserRole.TEACHER, false);
    User savedUser = userRepository.save(user);

    // When
    UserDto responseBody = webTestClient.patch()
        .uri(apiConfig.getApiPrefix() + "/users/{id}/activate", savedUser.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.getIsActive());

    // Verify in database
    User activatedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertTrue(activatedUser.getIsActive());
  }

  @Test
  void shouldDeactivateUser() {
    // Given - Create an active user
    User user = createTestUser("active@example.com", "Active User", UserRole.TEACHER, true);
    User savedUser = userRepository.save(user);

    // When
    UserDto responseBody = webTestClient.patch()
        .uri(apiConfig.getApiPrefix() + "/users/{id}/deactivate", savedUser.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertFalse(responseBody.getIsActive());

    // Verify in database
    User deactivatedUser = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertFalse(deactivatedUser.getIsActive());
  }

  @Test
  void shouldDeleteUser() {
    // Given - Create a user
    User user = createTestUser("delete@example.com", "Delete User", UserRole.TEACHER, true);
    User savedUser = userRepository.save(user);

    // When
    webTestClient.delete()
        .uri(apiConfig.getApiPrefix() + "/users/{id}", savedUser.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isNoContent();

    // Then - Verify deleted from database
    Assertions.assertFalse(userRepository.findById(savedUser.getId()).isPresent());
  }

  @Test
  void shouldResetPassword() {
    // Given - Create a user
    User user = createTestUser("reset@example.com", "Reset User", UserRole.TEACHER, true);
    User savedUser = userRepository.save(user);
    String oldPassword = savedUser.getPassword();

    // When
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/users/{id}/reset-password", savedUser.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .exchange()
        .expectStatus().isOk();

    // Then - Verify password changed
    User userAfterReset = userRepository.findById(savedUser.getId()).orElseThrow();
    Assertions.assertNotEquals(oldPassword, userAfterReset.getPassword());
  }

  @Test
  void shouldReturnNotFoundForNonExistentUser() {
    // When & Then
    webTestClient.get()
        .uri(apiConfig.getApiPrefix() + "/users/{id}", "nonexistent-id")
        .header(AUTHORIZATION, getToken())
        .exchange()
        .expectStatus().isNotFound();
  }

  @Test
  void shouldAssignSubjectToUser() {
    // Given
    User teacher = createTestUser("teacher@example.com", "Teacher", UserRole.TEACHER, true);
    User savedTeacher = userRepository.save(teacher);

    Subject subject = subjectRepository.save(Subject.builder()
        .name("Mathematics")
        .grades(List.of(Grade.FIRST))
        .build());

    // When
    UserDto responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/users/{userId}/subjects/{subjectId}",
            savedTeacher.getId(), subject.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.HEADMASTER)))
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertNotNull(responseBody.getSubjectIds());
    Assertions.assertTrue(responseBody.getSubjectIds().contains(subject.getId()));

    User updatedUser = userRepository.findById(savedTeacher.getId()).orElseThrow();
    Assertions.assertTrue(updatedUser.getSubjectIds().contains(subject.getId()));
  }

  @Test
  void shouldRemoveSubjectFromUser() {
    // Given - Teacher already has subject assigned
    Subject subject = subjectRepository.save(Subject.builder()
        .name("Mathematics")
        .grades(List.of(Grade.FIRST))
        .build());

    User teacher = User.builder()
        .username("teacher")
        .email("teacher@example.com")
        .password(passwordEncoder.encode("password"))
        .name("Teacher")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .subjectIds(new java.util.ArrayList<>(List.of(subject.getId())))
        .build();
    User savedTeacher = userRepository.save(teacher);

    // When
    UserDto responseBody = webTestClient.delete()
        .uri(apiConfig.getApiPrefix() + "/users/{userId}/subjects/{subjectId}",
            savedTeacher.getId(), subject.getId())
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.HEADMASTER)))
        .exchange()
        .expectStatus().isOk()
        .expectBody(UserDto.class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.getSubjectIds() == null
        || !responseBody.getSubjectIds().contains(subject.getId()));

    User updatedUser = userRepository.findById(savedTeacher.getId()).orElseThrow();
    Assertions.assertFalse(updatedUser.getSubjectIds().contains(subject.getId()));
  }

  @Test
  void shouldReturnForbiddenWhenTeacherAssignsSubject() {
    // Given
    User teacher = createTestUser("teacher@example.com", "Teacher", UserRole.TEACHER, true);
    User savedTeacher = userRepository.save(teacher);

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/users/{userId}/subjects/{subjectId}",
            savedTeacher.getId(), "some-subject-id")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .exchange()
        .expectStatus().isForbidden();
  }

  // Note: Security test for @PreAuthorize is handled by Spring Security
  // The @PreAuthorize annotation on the controller methods ensures only ADMIN can create users

  private User createTestUser(String email, String name, UserRole role, boolean isActive) {
    // Generate username from email (part before @)
    String username = email.split("@")[0];
    return User.builder()
        .username(username)
        .email(email)
        .password(passwordEncoder.encode("password"))
        .name(name)
        .roles(Set.of(role))
        .isActive(isActive)
        .createdAt(LocalDateTime.now())
        .build();
  }
}

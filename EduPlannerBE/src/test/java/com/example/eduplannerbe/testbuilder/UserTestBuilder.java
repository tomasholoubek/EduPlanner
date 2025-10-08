package com.example.eduplannerbe.testbuilder;

import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import java.util.Set;

/**
 * Test builder for User entity.
 *
 * Provides convenient methods to create User instances for testing.
 */
public class UserTestBuilder {

  /**
   * Creates a minimal User with all required fields for database persistence.
   *
   * @return User with basic TEACHER role
   */
  public static User minimal() {
    return User.builder()
        .username("test@example.com")
        .email("test@example.com")
        .password("$2a$10$test.hashed.password") // BCrypt encoded password
        .roles(Set.of(UserRole.TEACHER))
        .build();
  }

  /**
   * Creates a User with specific role.
   *
   * @param role the user role
   * @return User with specified role
   */
  public static User withRole(UserRole role) {
    return User.builder()
        .username("user_" + role.name().toLowerCase() + "@example.com")
        .email("user_" + role.name().toLowerCase() + "@example.com")
        .password("$2a$10$test.hashed.password")
        .roles(Set.of(role))
        .build();
  }

  /**
   * Creates a User with ADMIN role.
   *
   * @return User with ADMIN role
   */
  public static User admin() {
    return withRole(UserRole.ADMIN);
  }

  /**
   * Creates a User with HEADMASTER role.
   *
   * @return User with HEADMASTER role
   */
  public static User headmaster() {
    return withRole(UserRole.HEADMASTER);
  }

  /**
   * Creates a User with TEACHER role.
   *
   * @return User with TEACHER role
   */
  public static User teacher() {
    return withRole(UserRole.TEACHER);
  }

  /**
   * Creates a User with custom username and email.
   *
   * @param username the username
   * @param email the email
   * @return User with specified username and email
   */
  public static User withUsernameAndEmail(String username, String email) {
    return User.builder()
        .username(username)
        .email(email)
        .password("$2a$10$test.hashed.password")
        .roles(Set.of(UserRole.TEACHER))
        .build();
  }

  /**
   * Creates a User with multiple roles.
   *
   * @param roles the set of roles
   * @return User with specified roles
   */
  public static User withRoles(Set<UserRole> roles) {
    return User.builder()
        .username("multi_role@example.com")
        .email("multi_role@example.com")
        .password("$2a$10$test.hashed.password")
        .roles(roles)
        .build();
  }
}

package com.example.eduplannerbe.testdata;

import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserTestBuilder {

  private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public static User minimal() {
    return User.builder()
        .username("testuser")
        .email("testuser@example.com")
        .password(passwordEncoder.encode("password123"))
        .roles(Set.of(UserRole.TEACHER))
        .name("Full Name")
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
  }

  public static User withRole(UserRole role) {
    return User.builder()
        .username("user_" + role.name().toLowerCase())
        .email(role.name().toLowerCase() + "@example.com")
        .password(passwordEncoder.encode("password123"))
        .roles(Set.of(role))
        .name("Full Name")
        .isActive(true)
        .createdAt(LocalDateTime.now())
        .build();
  }

  public static User customUser(String username, String email, String password,
      Set<UserRole> roles) {
    return User.builder()
        .username(username)
        .email(email)
        .password(passwordEncoder.encode(password))
        .roles(roles)
        .name("Full Name")
        .isActive(true)
        .createdAt(LocalDateTime.now())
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
}

package com.example.eduplannerbe.testdata;

import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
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
        .build();
  }

  public static User withRole(UserRole role) {
    return User.builder()
        .username("user_" + role.name().toLowerCase())
        .email(role.name().toLowerCase() + "@example.com")
        .password(passwordEncoder.encode("password123"))
        .roles(Set.of(role))
        .build();
  }

  public static User teacher() {
    return withRole(UserRole.TEACHER);
  }

  public static User headmaster() {
    return withRole(UserRole.HEADMASTER);
  }

  public static User admin() {
    return withRole(UserRole.ADMIN);
  }

  public static User withUsernameAndPassword(String username, String password) {
    return User.builder()
        .username(username)
        .email(username + "@example.com")
        .password(passwordEncoder.encode(password))
        .roles(Set.of(UserRole.TEACHER))
        .build();
  }

  public static User customUser(String username, String email, String password, Set<UserRole> roles) {
    return User.builder()
        .username(username)
        .email(email)
        .password(passwordEncoder.encode(password))
        .roles(roles)
        .build();
  }
}

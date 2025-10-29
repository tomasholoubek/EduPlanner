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

  public User getProfile(String userId) {
    return userRepository.findById(userId).orElseThrow(() ->
        new EduPlannerException(HttpStatus.NOT_FOUND, EduPlannerErrorKey.ENTITY_NOT_FOUND,
            "User not found"));
  }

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

  public void changePassword(String userId, String currentPassword, String newPassword) {
    User user = getProfile(userId);

    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST, EduPlannerErrorKey.INVALID_CREDENTIALS,
          "Current password is incorrect");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);
  }
}

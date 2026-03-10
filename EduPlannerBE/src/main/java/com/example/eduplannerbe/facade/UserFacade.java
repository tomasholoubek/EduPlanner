package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.user.UserCreateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.dto.user.UserFilterDto;
import com.example.eduplannerbe.dto.user.UserSubjectsUpdateDto;
import com.example.eduplannerbe.dto.user.UserUpdateDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.mapper.UserMapper;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.service.UserService;
import java.security.SecureRandom;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserFacade {

  private final UserService userService;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final SubjectRepository subjectRepository;

  public UserDto createUser(UserCreateDto createDto) {
    String encodedPassword = passwordEncoder.encode(createDto.getPassword());
    User user = userMapper.toEntity(createDto, encodedPassword);
    User savedUser = userService.createUser(user);
    return toEnrichedDto(savedUser);
  }

  public UserDto getUserById(String id) {
    User user = userService.getUserById(id);
    return toEnrichedDto(user);
  }

  public List<UserDto> getAllUsers(UserFilterDto filterDto) {
    return userService.getAllUsers(filterDto).stream()
        .map(this::toEnrichedDto)
        .toList();
  }

  public UserDto updateUser(String id, UserUpdateDto updateDto) {
    User user = userService.getUserById(id);
    userMapper.updateEntity(user, updateDto);
    User updatedUser = userService.updateUser(user);
    return toEnrichedDto(updatedUser);
  }

  public void deleteUser(String id) {
    userService.deleteUser(id);
  }

  public UserDto activateUser(String id) {
    User user = userService.activateUser(id);
    return toEnrichedDto(user);
  }

  public UserDto deactivateUser(String id) {
    User user = userService.deactivateUser(id);
    return toEnrichedDto(user);
  }

  public void resetPassword(String id) {
    String newPassword = generateRandomPassword();
    userService.resetPassword(id, newPassword);
    // TODO: In a real application, this password should be sent to the user via email
    // For now, we just reset it to a random value
  }

  public UserDto assignSubjectToUser(String userId, String subjectId) {
    return toEnrichedDto(userService.assignSubjectToUser(userId, subjectId));
  }

  public UserDto removeSubjectFromUser(String userId, String subjectId) {
    return toEnrichedDto(userService.removeSubjectFromUser(userId, subjectId));
  }

  public UserDto addSubjectsToUser(String userId, UserSubjectsUpdateDto updateDto) {
    User user = userService.addSubjectsToUser(userId, updateDto.getSubjectIds());
    return toEnrichedDto(user);
  }

  private UserDto toEnrichedDto(User user) {
    List<Subject> subjects = Objects.isNull(user.getSubjectIds()) || user.getSubjectIds().isEmpty()
        ? List.of()
        : subjectRepository.findAllById(user.getSubjectIds());
    return userMapper.toDto(user, subjects);
  }

  private String generateRandomPassword() {
    String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
    SecureRandom random = new SecureRandom();
    StringBuilder password = new StringBuilder();
    for (int i = 0; i < 12; i++) {
      password.append(chars.charAt(random.nextInt(chars.length())));
    }
    return password.toString();
  }
}

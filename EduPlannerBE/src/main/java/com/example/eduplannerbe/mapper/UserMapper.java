package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.user.UserCreateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.dto.user.UserUpdateDto;
import com.example.eduplannerbe.entity.User;
import java.time.LocalDateTime;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

  public UserDto toDto(User user) {
    if (user == null) {
      return null;
    }

    return UserDto.builder()
        .id(user.getId())
        .username(user.getUsername())
        .email(user.getEmail())
        .roles(user.getRoles())
        .name(user.getName())
        .phone(user.getPhone())
        .isActive(user.getIsActive())
        .createdAt(user.getCreatedAt())
        .subjectIds(user.getSubjectIds())
        .build();
  }

  public User toEntity(UserCreateDto createDto, String encodedPassword) {
    if (createDto == null) {
      return null;
    }

    return User.builder()
        .username(createDto.getUsername())
        .email(createDto.getEmail())
        .password(encodedPassword)
        .roles(createDto.getRoles())
        .name(createDto.getName())
        .phone(createDto.getPhone())
        .isActive(true) // New users are active by default
        .createdAt(LocalDateTime.now())
        .build();
  }

  public void updateEntity(User user, UserUpdateDto updateDto) {
    if (user == null || updateDto == null) {
      return;
    }

    if (!Objects.isNull(updateDto.getUsername())) {
      user.setUsername(updateDto.getUsername());
    }
    if (!Objects.isNull(updateDto.getName())) {
      user.setName(updateDto.getName());
    }
    if (!Objects.isNull(updateDto.getEmail())) {
      user.setEmail(updateDto.getEmail());
    }
    if (!Objects.isNull(updateDto.getPhone())) {
      user.setPhone(updateDto.getPhone());
    }
  }
}

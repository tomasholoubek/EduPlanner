package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.subject.SubjectDto;
import com.example.eduplannerbe.dto.user.UserCreateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.dto.user.UserUpdateDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

  private final SubjectMapper subjectMapper;

  public UserDto toDto(User user, List<Subject> subjects) {
    if (Objects.isNull(user)) {
      return null;
    }

    List<SubjectDto> subjectDtos = Objects.isNull(subjects) ? List.of() :
        subjects.stream().map(subjectMapper::mapToDto).toList();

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
        .subjects(subjectDtos)
        .build();
  }

  public UserDto toDto(User user) {
    return toDto(user, List.of());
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

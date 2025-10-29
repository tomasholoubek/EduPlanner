package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.profile.ProfileUpdateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.entity.User;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class ProfileMapper {

  public UserDto toDto(User user) {
    if (Objects.isNull(user)) {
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
        .build();
  }

  public void updateEntity(User user, ProfileUpdateDto updateDto) {
    if (Objects.isNull(user) || Objects.isNull(updateDto)) {
      return;
    }

    if (Objects.nonNull(updateDto.getName())) {
      user.setName(updateDto.getName());
    }
    if (Objects.nonNull(updateDto.getEmail())) {
      user.setEmail(updateDto.getEmail());
    }
    if (Objects.nonNull(updateDto.getPhone())) {
      user.setPhone(updateDto.getPhone());
    }
  }
}

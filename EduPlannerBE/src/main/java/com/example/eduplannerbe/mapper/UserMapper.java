package com.example.eduplannerbe.mapper;

import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.entity.User;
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
        .build();
  }
}

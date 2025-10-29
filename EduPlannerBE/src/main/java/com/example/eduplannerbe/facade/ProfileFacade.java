package com.example.eduplannerbe.facade;

import com.example.eduplannerbe.dto.profile.ChangePasswordDto;
import com.example.eduplannerbe.dto.profile.ProfileUpdateDto;
import com.example.eduplannerbe.dto.user.UserDto;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.mapper.ProfileMapper;
import com.example.eduplannerbe.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProfileFacade {

  private final ProfileService profileService;
  private final ProfileMapper profileMapper;

  public UserDto getProfile(String userId) {
    User user = profileService.getProfile(userId);
    return profileMapper.toDto(user);
  }

  public UserDto updateProfile(String userId, ProfileUpdateDto updateDto) {
    User user = profileService.getProfile(userId);
    String originalEmail = user.getEmail();
    profileMapper.updateEntity(user, updateDto);
    User updatedUser = profileService.updateProfile(user, originalEmail);
    return profileMapper.toDto(updatedUser);
  }

  public void changePassword(String userId, ChangePasswordDto changePasswordDto) {
    if (!changePasswordDto.getNewPassword().equals(changePasswordDto.getConfirmPassword())) {
      throw new EduPlannerException(HttpStatus.BAD_REQUEST, EduPlannerErrorKey.PASSWORD_MISMATCH,
          "New password and confirmation password do not match");
    }

    profileService.changePassword(userId, changePasswordDto.getCurrentPassword(),
        changePasswordDto.getNewPassword());
  }
}

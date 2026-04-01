package com.example.eduplannerbe.dto.user;

import com.example.eduplannerbe.dto.subject.SubjectDto;
import com.example.eduplannerbe.enums.UserRole;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

  private String id;
  private String username;
  private String email;
  private Set<UserRole> roles;
  private String name;
  private String phone;
  private Boolean isActive;
  private LocalDateTime createdAt;
  private List<String> subjectIds;
  private List<SubjectDto> subjects;
}

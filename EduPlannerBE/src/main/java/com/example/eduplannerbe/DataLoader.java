package com.example.eduplannerbe;

import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.time.Year;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader {

  private final UserRepository userRepository;
  private final SubjectRepository subjectRepository;
  private final SubjectPlanRepository subjectPlanRepository;
  private final SubjectPlanVersionRepository subjectPlanVersionRepository;

  @PostConstruct
  public void init() {
    userRepository.deleteAll();
    subjectRepository.deleteAll();
    subjectPlanRepository.deleteAll();
    subjectPlanVersionRepository.deleteAll();

    User user1 = userRepository.save(User.builder()
        .id("testUser1")
        .username("admin")
        .password("password") //TODO: use hashed values
        .email("admin@example.com")
        .roles(Set.of(UserRole.ADMIN))
        .build());

    User user2 = userRepository.save(User.builder()
        .id("testUser2")
        .username("headmaster")
        .password("password")
        .email("headmaster@example.com")
        .roles(Set.of(UserRole.HEADMASTER))
        .build());

    User user3 = userRepository.save(User.builder()
        .id("testUser3")
        .username("teacher")
        .password("password")
        .email("teacher@example.com")
        .roles(Set.of(UserRole.TEACHER))
        .build());

    Subject subject1 = subjectRepository.save(Subject.builder()
        .name("Český jazyk")
        .build());

    Subject subject2 = subjectRepository.save(Subject.builder()
        .name("Anglický jazyk")
        .build());

    Subject subject3 = subjectRepository.save(Subject.builder()
        .name("Zeměpis")
        .build());

    Subject subject4 = subjectRepository.save(Subject.builder()
        .name("Tělocvik")
        .build());

    Subject subject5 = subjectRepository.save(Subject.builder()
        .name("Biologie")
        .build());

    Subject subject6 = subjectRepository.save(Subject.builder()
        .name("Matematika")
        .build());

    //Creates subject plans for the current and next school year for all grades
    int currentYear = Year.now().getValue();
    for (Subject subject : subjectRepository.findAll()) {
      for (int year = currentYear; year <= currentYear + 1; year++) {
        for (Grade grade : Grade.values()) {
          subjectPlanRepository.save(SubjectPlan.builder()
              .subject(subject)
              .schoolYear(year)
              .grade(grade)
              .build());
        }
      }
    }
  }
}
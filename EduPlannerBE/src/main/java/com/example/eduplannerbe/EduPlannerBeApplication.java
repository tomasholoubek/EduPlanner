package com.example.eduplannerbe;

import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.UserRepository;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.annotation.Bean;

//FIXME: delete before implementing security
@SpringBootApplication(exclude = SecurityAutoConfiguration.class)
public class EduPlannerBeApplication {

  public static void main(String[] args) {
    SpringApplication.run(EduPlannerBeApplication.class, args);
  }

  @Bean
  CommandLineRunner commandLineRunner(UserRepository userRepository) {
    return args -> {
      User user = User.builder()
          .username("admin")
          .password("password")
          .email("admin@admin.com")
          .roles(Set.of(UserRole.ADMIN))
          .build();

      userRepository.save(user);
    };
  }
}

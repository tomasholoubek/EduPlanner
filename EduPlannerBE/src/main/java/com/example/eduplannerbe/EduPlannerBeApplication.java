package com.example.eduplannerbe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

//FIXME: delete before implementing security
@SpringBootApplication(exclude = SecurityAutoConfiguration.class)
public class EduPlannerBeApplication {

  public static void main(String[] args) {
    SpringApplication.run(EduPlannerBeApplication.class, args);
  }
}

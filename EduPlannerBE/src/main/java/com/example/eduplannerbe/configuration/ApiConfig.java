package com.example.eduplannerbe.configuration;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class ApiConfig {

  @Value("${api.prefix:/api}")
  private String apiPrefix;
}

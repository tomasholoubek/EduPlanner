package com.example.eduplannerbe.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

  private final ApiConfig apiConfig;

  /**
   * Configures a path prefix for all controllers annotated with {@link RestController}. The prefix
   * is retrieved from the {@link ApiConfig} bean.
   *
   * @param configurer the {@link PathMatchConfigurer} to customize path matching options
   */
  @Override
  public void configurePathMatch(PathMatchConfigurer configurer) {
    configurer.addPathPrefix(apiConfig.getApiPrefix(),
        c -> c.isAnnotationPresent(RestController.class));
  }
}

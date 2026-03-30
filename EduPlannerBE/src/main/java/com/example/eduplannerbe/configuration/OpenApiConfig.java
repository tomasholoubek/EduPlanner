package com.example.eduplannerbe.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .info(new Info()
            .title("EduPlanner API")
            .version("1.0")
            .description("""
                REST API pro správu vzdělávacích plánů.

                **Autentizace:** Všechny endpointy kromě `/api/auth/login` a `/api/auth/refresh` \
                vyžadují JWT Bearer token. Token získejte voláním `POST /api/auth/login` \
                a předejte ho v hlavičce `Authorization: Bearer <token>`.

                **Role:**
                - `ADMIN` – plný přístup ke správě uživatelů a systémovým operacím
                - `HEADMASTER` – správa osnov, schvalování plánů, správa předmětů
                - `TEACHER` – vytváření a správa vlastních plánů, přístup jen k přiřazeným předmětům
                """)
            .contact(new Contact()
                .name("EduPlanner Team")))
        .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
        .components(new Components()
            .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                .name(SECURITY_SCHEME_NAME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("JWT přístupový token získaný z endpointu /api/auth/login")));
  }
}

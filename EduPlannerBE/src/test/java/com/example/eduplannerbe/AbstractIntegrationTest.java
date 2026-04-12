package com.example.eduplannerbe;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.configuration.ApiConfig;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.security.JwtTokenProvider;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MongoDBContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient(timeout = "60000")
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

  protected static final String AUTHORIZATION_HEADER = AUTHORIZATION;

  static final MongoDBContainer mongoDBContainer;

  static {
    mongoDBContainer = new MongoDBContainer("mongo:7.0")
        .withReuse(true);
    mongoDBContainer.start();
  }

  @Autowired
  protected WebTestClient webTestClient;
  @Autowired
  protected MongoTemplate mongoTemplate;
  @Autowired
  protected JwtTokenProvider jwtTokenProvider;
  @Autowired
  protected ApiConfig apiConfig;

  @DynamicPropertySource
  static void registerMongoProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    // Explicitly set key paths for IDE test execution
    registry.add("jwt.private-key", () -> "classpath:keys/private.pem");
    registry.add("jwt.public-key", () -> "classpath:keys/public.pem");
  }

  @BeforeEach
  void cleanDatabase() {
    mongoTemplate.getDb().listCollectionNames()
        .forEach(collectionName -> mongoTemplate.dropCollection(collectionName));
  }

  /**
   * Vytvoří JWT autentizační token pro testovací účely s výchozí rolí TEACHER. Token je soběstačný
   * a nevyžaduje existenci uživatele v databázi.
   *
   * @return Bearer token string
   */
  protected String getToken() {
    return getTokenWithRoles(Set.of(UserRole.TEACHER));
  }

  /**
   * Vytvoří JWT autentizační token pro testovací účely se zadanými rolemi. Token je soběstačný a
   * nevyžaduje existenci uživatele v databázi.
   *
   * @param roles role uživatele vložené do tokenu
   * @return Bearer token string
   */
  protected String getTokenWithRoles(Set<UserRole> roles) {

    User user = User.builder()
        .username("username")
        .email("test@example.com")
        .roles(roles)
        .isActive(true)
        .build();

    String token = jwtTokenProvider.generateToken(user);
    return "Bearer " + token;
  }

  /**
   * Vytvoří JWT autentizační token pro konkrétního uživatele z databáze. Použijte, když servisní
   * vrstva potřebuje přistupovat k aktuálnímu uživateli s ID.
   *
   * @param user entita uživatele (musí být uložena v databázi s ID)
   * @return Bearer token string
   */
  protected String getTokenForUser(User user) {
    String token = jwtTokenProvider.generateToken(user);
    return "Bearer " + token;
  }

  /**
   * Vytvoří JWT token pro konkrétního uloženého uživatele s přepsanými ID předmětů. Použijte, když
   * uživatel již existuje v databázi, ale token potřebuje přístup k předmětům.
   *
   * @param user       uložená entita uživatele (musí mít ID)
   * @param subjectIds ID předmětů vložená do tokenu
   * @return Bearer token string
   */
  protected String getTokenForUserWithSubjects(User user, List<String> subjectIds) {
    User userWithSubjects = user.toBuilder()
        .subjectIds(subjectIds)
        .build();
    String token = jwtTokenProvider.generateToken(userWithSubjects);
    return "Bearer " + token;
  }

  /**
   * Vytvoří JWT autentizační token se zadanými rolemi a přiřazenými předměty. Použijte pro
   * testování přístupového řízení k předmětům pro roli TEACHER.
   *
   * @param roles      role uživatele vložené do tokenu
   * @param subjectIds seznam ID předmětů přiřazených uživateli
   * @return Bearer token string
   */
  protected String getTokenWithRolesAndSubjects(Set<UserRole> roles, List<String> subjectIds) {
    User user = User.builder()
        .username("username")
        .email("test@example.com")
        .roles(roles)
        .isActive(true)
        .subjectIds(subjectIds)
        .build();

    String token = jwtTokenProvider.generateToken(user);
    return "Bearer " + token;
  }
}

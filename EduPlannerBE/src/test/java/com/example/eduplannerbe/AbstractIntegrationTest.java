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
   * Creates a JWT authentication token for testing purposes with default TEACHER role. The token is
   * self-contained and does not require a user to exist in the database.
   *
   * @return a Bearer token string
   */
  protected String getToken() {
    return getTokenWithRoles(Set.of(UserRole.TEACHER));
  }

  /**
   * Creates a JWT authentication token for testing purposes with the specified roles. The token is
   * self-contained and does not require a user to exist in the database.
   *
   * @param roles the user roles to include in the token
   * @return a Bearer token string
   */
  protected String getTokenWithRoles(Set<UserRole> roles) {

    User user = User.builder()
        .username("username")
        .email("test@example.com")
        .roles(roles)
        .isActive(true)
        .build();

    // Generate JWT token (no need to save user to database)
    String token = jwtTokenProvider.generateToken(user);
    return "Bearer " + token;
  }

  /**
   * Creates a JWT authentication token for a specific user from the database.
   * Use this when the service layer needs to access the current user with ID.
   *
   * @param user the user entity (must be persisted in database with ID)
   * @return a Bearer token string
   */
  protected String getTokenForUser(User user) {
    String token = jwtTokenProvider.generateToken(user);
    return "Bearer " + token;
  }

  /**
   * Creates a JWT token for a specific persisted user but with overridden subject IDs.
   * Use this when the user already exists in DB but needs subject access for the token.
   *
   * @param user       the persisted user entity (must have ID)
   * @param subjectIds the subject IDs to embed in the token
   * @return a Bearer token string
   */
  protected String getTokenForUserWithSubjects(User user, List<String> subjectIds) {
    User userWithSubjects = user.toBuilder()
        .subjectIds(subjectIds)
        .build();
    String token = jwtTokenProvider.generateToken(userWithSubjects);
    return "Bearer " + token;
  }

  /**
   * Creates a JWT authentication token with specified roles and subject assignments.
   * Use this when testing subject access control for TEACHER role.
   *
   * @param roles      the user roles to include in the token
   * @param subjectIds the list of subject IDs the user is assigned to
   * @return a Bearer token string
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

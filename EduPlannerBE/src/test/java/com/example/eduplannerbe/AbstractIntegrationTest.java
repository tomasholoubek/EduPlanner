package com.example.eduplannerbe;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.security.JwtTokenProvider;
import com.example.eduplannerbe.testdata.UserTestBuilder;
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
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
@AutoConfigureWebTestClient(timeout = "60000")
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

  protected static final String AUTHORIZATION_HEADER = AUTHORIZATION;

  @Container
  static final MongoDBContainer mongoDBContainer =
      new MongoDBContainer("mongo:7.0")
          .withReuse(true);

  @Autowired
  protected WebTestClient webTestClient;
  @Autowired
  protected MongoTemplate mongoTemplate;
  @Autowired
  protected JwtTokenProvider jwtTokenProvider;

  @DynamicPropertySource
  static void registerMongoProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    // Explicitly set key paths for IDE test execution
    registry.add("jwt.private-key", () -> "classpath:keys/private.pem");
    registry.add("jwt.public-key", () -> "classpath:keys/public.pem");
  }

  @BeforeEach
  void cleanDatabase() {
    // Clean all collections before each test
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
    String username = "test-user-" + String.join("-", roles.stream()
        .map(Enum::name)
        .sorted()
        .toArray(String[]::new));

    // Create a temporary User object just for token generation
    User testUser = UserTestBuilder.customUser(username, username + "@test.com", "password", roles);

    // Generate JWT token (no need to save user to database)
    String token = jwtTokenProvider.generateToken(testUser);

    return "Bearer " + token;
  }
}

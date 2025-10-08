package com.example.eduplannerbe;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.enums.UserRole;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
public abstract class AbstractIntegrationTest {

  protected static final String AUTHORIZATION_HEADER = AUTHORIZATION;

  @Container
  static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

  @Autowired
  protected WebTestClient webTestClient;

  @Autowired
  protected MongoTemplate mongoTemplate;

  @DynamicPropertySource
  static void setProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
  }

  @BeforeEach
  void cleanDatabase() {
    // Clean all collections before each test
    mongoTemplate.getDb().listCollectionNames()
        .forEach(collectionName -> mongoTemplate.dropCollection(collectionName));
  }

  /**
   * Creates a mock authentication token for testing purposes. This is a placeholder implementation
   * until JWT authentication is implemented in EP-BE-1.
   *
   * @param roles the user roles to include in the token
   * @return a mock Bearer token string
   */
  protected String getTokenWithRoles(UserRole... roles) {
    // TODO: Replace with actual JWT token generation in EP-BE-1
    // For now, return a mock token that will be accepted by security configuration
    Set<UserRole> roleSet = Set.of(roles);
    return "Bearer mock-token-" + String.join("-", roleSet.stream()
        .map(Enum::name)
        .toArray(String[]::new));
  }
}

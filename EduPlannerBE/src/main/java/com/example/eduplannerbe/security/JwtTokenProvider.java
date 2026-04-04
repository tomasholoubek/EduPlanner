package com.example.eduplannerbe.security;

import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.util.TimeUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

  private static final String CLAIM_ROLES = "roles";
  private static final String CLAIM_EMAIL = "email";
  private static final String CLAIM_USER_ID = "userId";
  private static final String CLAIM_NAME = "name";
  private static final String CLAIM_SUBJECT_IDS = "subjectIds";

  @Value("${jwt.private-key}")
  private String privateKeyPath;

  @Value("${jwt.public-key}")
  private String publicKeyPath;

  @Value("${jwt.expiration-hours}")
  private long jwtExpirationHours;

  @Value("${jwt.refresh-expiration-hours}")
  private long refreshExpirationHours;

  private final ResourceLoader resourceLoader;

  private PrivateKey privateKey;
  private PublicKey publicKey;

  public JwtTokenProvider(ResourceLoader resourceLoader) {
    this.resourceLoader = resourceLoader;
  }

  @PostConstruct
  public void init() throws Exception {
    this.privateKey = loadPrivateKey();
    this.publicKey = loadPublicKey();
  }

  public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  public String generateToken(UserDetails userDetails) {
    return generateToken(new HashMap<>(), userDetails);
  }

  public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
    return buildToken(extraClaims, userDetails, TimeUtil.hoursToMillis(jwtExpirationHours));
  }

  public String generateRefreshToken(UserDetails userDetails) {
    return buildToken(new HashMap<>(), userDetails, TimeUtil.hoursToMillis(refreshExpirationHours));
  }

  private String buildToken(
      Map<String, Object> extraClaims,
      UserDetails userDetails,
      long expiration
  ) {
    // Add roles to JWT claims
    List<String> roles = userDetails.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .collect(Collectors.toList());
    extraClaims.put(CLAIM_ROLES, roles);

    // Add email, userId, name and subjectIds to JWT claims if User instance
    if (userDetails instanceof User user) {
      extraClaims.put(CLAIM_EMAIL, user.getEmail());
      extraClaims.put(CLAIM_USER_ID, user.getId());
      extraClaims.put(CLAIM_NAME, user.getName());
      extraClaims.put(CLAIM_SUBJECT_IDS, user.getSubjectIds() != null ? user.getSubjectIds() : List.of());
    }

    return Jwts
        .builder()
        .claims(extraClaims)
        .subject(userDetails.getUsername())
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + expiration))
        .signWith(privateKey, SignatureAlgorithm.RS256)
        .compact();
  }

  public boolean isTokenValid(String token, UserDetails userDetails) {
    final String username = extractUsername(token);
    return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
  }

  /**
   * Extracts user details directly from JWT token without database lookup.
   * Returns null if token is invalid or expired.
   *
   * @param token JWT token
   * @return UserDetails object or null if token is invalid
   */
  public UserDetails getUserDetailsFromToken(String token) {
    try {
      if (isTokenExpired(token)) {
        return null;
      }

      Claims claims = extractAllClaims(token);
      String username = claims.getSubject();
      String email = claims.get(CLAIM_EMAIL, String.class);
      String userId = claims.get(CLAIM_USER_ID, String.class);
      String name = claims.get(CLAIM_NAME, String.class);

      @SuppressWarnings("unchecked")
      List<String> roleStrings = claims.get(CLAIM_ROLES, List.class);

      @SuppressWarnings("unchecked")
      List<String> subjectIds = claims.get(CLAIM_SUBJECT_IDS, List.class);

      // Convert role strings back to UserRole enum (remove "ROLE_" prefix)
      Set<UserRole> roles = roleStrings.stream()
          .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role)
          .map(UserRole::valueOf)
          .collect(Collectors.toSet());

      // Create a User object from token data
      return User.builder()
          .id(userId)
          .username(username)
          .email(email)
          .name(name)
          .password("") // Password not needed for authentication from token
          .roles(roles)
          .subjectIds(subjectIds)
          .build();
    } catch (Exception e) {
      return null;
    }
  }

  private boolean isTokenExpired(String token) {
    return extractExpiration(token).before(new Date());
  }

  private Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
  }

  private Claims extractAllClaims(String token) {
    return Jwts
        .parser()
        .verifyWith(publicKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private PrivateKey loadPrivateKey() throws Exception {
    Resource resource = resourceLoader.getResource(privateKeyPath);
    String key = new String(resource.getInputStream().readAllBytes())
        .replace("-----BEGIN PRIVATE KEY-----", "")
        .replace("-----END PRIVATE KEY-----", "")
        .replaceAll("\\s", "");

    byte[] keyBytes = Base64.getDecoder().decode(key);
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
    return keyFactory.generatePrivate(spec);
  }

  private PublicKey loadPublicKey() throws Exception {
    Resource resource = resourceLoader.getResource(publicKeyPath);
    String key = new String(resource.getInputStream().readAllBytes())
        .replace("-----BEGIN PUBLIC KEY-----", "")
        .replace("-----END PUBLIC KEY-----", "")
        .replaceAll("\\s", "");

    byte[] keyBytes = Base64.getDecoder().decode(key);
    X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
    return keyFactory.generatePublic(spec);
  }
}

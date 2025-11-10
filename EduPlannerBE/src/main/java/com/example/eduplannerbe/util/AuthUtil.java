package com.example.eduplannerbe.util;

import com.example.eduplannerbe.entity.User;
import lombok.experimental.UtilityClass;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility class for authentication-related operations. Provides methods to retrieve the currently
 * authenticated user from the SecurityContext.
 */
@UtilityClass
public class AuthUtil {

  /**
   * Gets the currently authenticated user from the SecurityContext. The user object is populated
   * from the JWT token and includes all necessary fields (ID, username, email, roles).
   *
   * @return the currently authenticated User entity
   * @throws org.springframework.security.core.AuthenticationException if no user is authenticated
   */
  public static User getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()
        || authentication.getPrincipal().equals("anonymousUser")) {
      throw new AuthenticationCredentialsNotFoundException(
          "User not authenticated");
    }

    if (!(authentication.getPrincipal() instanceof User user)) {
      throw new AuthenticationCredentialsNotFoundException(
          "Invalid authentication principal");
    }

    return user;
  }

  /**
   * Gets the ID of the currently authenticated user.
   *
   * @return the user ID
   * @throws RuntimeException if no user is authenticated or user is not found in database
   */
  public static String getCurrentUserId() {
    return getCurrentUser().getId();
  }

  /**
   * Gets the username of the currently authenticated user from the SecurityContext. This method is
   * lightweight as it doesn't require a database lookup.
   *
   * @return the username of the authenticated user, or "anonymous" if not authenticated
   */
  public static String getCurrentUsername() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.isAuthenticated()) {
      return authentication.getName();
    }
    return "anonymous";
  }
}

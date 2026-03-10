package com.example.eduplannerbe.util;

import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.UserRole;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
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
   * Gets the subject IDs assigned to the currently authenticated user from the JWT token.
   * Returns an empty list for non-TEACHER roles or if no subjects are assigned.
   *
   * @return list of subject IDs from JWT claims
   */
  public static List<String> getCurrentUserSubjectIds() {
    User currentUser = getCurrentUser();
    if (Objects.isNull(currentUser.getSubjectIds())) {
      return Collections.emptyList();
    }
    return currentUser.getSubjectIds();
  }

  /**
   * Returns true if the currently authenticated user has the TEACHER role.
   */
  public static boolean isCurrentUserTeacher() {
    return getCurrentUser().getRoles().contains(UserRole.TEACHER);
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

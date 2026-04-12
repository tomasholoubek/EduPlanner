package com.example.eduplannerbe.security;

import com.example.eduplannerbe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  /**
   * Načte uživatele podle uživatelského jména pro potřeby Spring Security autentizace.
   *
   * @param username uživatelské jméno
   * @return {@link UserDetails} reprezentující nalezeného uživatele
   * @throws UsernameNotFoundException pokud uživatel s daným jménem neexistuje
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return userRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
  }
}

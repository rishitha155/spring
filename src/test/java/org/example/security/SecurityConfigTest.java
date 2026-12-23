package org.example.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SecurityConfigTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    // Test 1: BCrypt should encode passwords
    @Test
    void passwordEncoder_shouldEncodePassword() {

        String rawPassword = "test123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    // Test 2: USER should have ROLE_USER
    @Test
    void user_shouldHaveUserRole() {

        UserDetails user = userDetailsService.loadUserByUsername("user");

        assertEquals("user", user.getUsername());

        assertTrue(user.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")));

        assertTrue(passwordEncoder.matches(
                "user123", user.getPassword()));
    }

    // Test 3: ADMIN should have ROLE_ADMIN
    @Test
    void admin_shouldHaveAdminRole() {

        UserDetails admin = userDetailsService.loadUserByUsername("admin");

        assertEquals("admin", admin.getUsername());

        assertTrue(admin.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")));

        assertTrue(passwordEncoder.matches(
                "admin123", admin.getPassword()));
    }

    // Test 4: Incorrect password should not match
    @Test
    void passwordEncoder_shouldRejectIncorrectPassword() {

        UserDetails user = userDetailsService.loadUserByUsername("user");

        assertFalse(passwordEncoder.matches(
                "wrongPassword", user.getPassword()));
    }

    // Test 5: Unknown username should throw exception
    @Test
    void unknownUser_shouldThrowException() {

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("unknown")
        );
    }
}

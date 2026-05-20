package com.piggymetrics.auth.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private User user;

    @BeforeEach
    public void setUp() {
        user = new User();
    }

    @Test
    public void testSetAndGetUsername() {
        user.setUsername("testuser");
        assertEquals("testuser", user.getUsername());
    }

    @Test
    public void testSetUsernameToNull() {
        user.setUsername(null);
        assertNull(user.getUsername());
    }

    @Test
    public void testSetUsernameToEmptyString() {
        user.setUsername("");
        assertEquals("", user.getUsername());
    }

    @Test
    public void testSetAndGetPassword() {
        user.setPassword("securepassword");
        assertEquals("securepassword", user.getPassword());
    }

    @Test
    public void testSetPasswordToNull() {
        user.setPassword(null);
        assertNull(user.getPassword());
    }

    @Test
    public void testSetPasswordToEmptyString() {
        user.setPassword("");
        assertEquals("", user.getPassword());
    }

    @Test
    public void testGetAuthoritiesReturnsNull() {
        assertNull(user.getAuthorities());
    }

    @Test
    public void testIsAccountNonExpiredReturnsTrue() {
        assertTrue(user.isAccountNonExpired());
    }

    @Test
    public void testIsAccountNonLockedReturnsTrue() {
        assertTrue(user.isAccountNonLocked());
    }

    @Test
    public void testIsCredentialsNonExpiredReturnsTrue() {
        assertTrue(user.isCredentialsNonExpired());
    }

    @Test
    public void testIsEnabledReturnsTrue() {
        assertTrue(user.isEnabled());
    }

    @Test
    public void testDefaultUsernameIsNull() {
        User newUser = new User();
        assertNull(newUser.getUsername());
    }

    @Test
    public void testDefaultPasswordIsNull() {
        User newUser = new User();
        assertNull(newUser.getPassword());
    }

    @Test
    public void testSetUsernameOverwritesPreviousValue() {
        user.setUsername("firstuser");
        assertEquals("firstuser", user.getUsername());
        user.setUsername("seconduser");
        assertEquals("seconduser", user.getUsername());
    }

    @Test
    public void testSetPasswordOverwritesPreviousValue() {
        user.setPassword("firstpassword");
        assertEquals("firstpassword", user.getPassword());
        user.setPassword("secondpassword");
        assertEquals("secondpassword", user.getPassword());
    }

    @Test
    public void testUsernameAndPasswordAreIndependent() {
        user.setUsername("myuser");
        user.setPassword("mypassword");
        assertEquals("myuser", user.getUsername());
        assertEquals("mypassword", user.getPassword());
    }

    @Test
    public void testUserImplementsUserDetails() {
        assertTrue(user instanceof org.springframework.security.core.userdetails.UserDetails);
    }

    @Test
    public void testAllAccountStatusMethodsReturnTrue() {
        assertTrue(user.isAccountNonExpired());
        assertTrue(user.isAccountNonLocked());
        assertTrue(user.isCredentialsNonExpired());
        assertTrue(user.isEnabled());
    }

    @Test
    public void testSetUsernameWithSpecialCharacters() {
        user.setUsername("user@domain.com");
        assertEquals("user@domain.com", user.getUsername());
    }

    @Test
    public void testSetPasswordWithSpecialCharacters() {
        user.setPassword("P@$$w0rd!#%");
        assertEquals("P@$$w0rd!#%", user.getPassword());
    }

    @Test
    public void testGetAuthoritiesAlwaysReturnsNull() {
        user.setUsername("anyuser");
        user.setPassword("anypassword");
        assertNull(user.getAuthorities());
    }
}
package com.piggymetrics.account.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private User user;
    private Validator validator;

    @BeforeEach
    public void setUp() {
        user = new User();
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // --- getUsername / setUsername ---

    @Test
    public void testSetAndGetUsername_validValue() {
        user.setUsername("john_doe");
        assertEquals("john_doe", user.getUsername());
    }

    @Test
    public void testSetUsername_overwritesPreviousValue() {
        user.setUsername("firstUser");
        user.setUsername("secondUser");
        assertEquals("secondUser", user.getUsername());
    }

    @Test
    public void testGetUsername_defaultIsNull() {
        assertNull(user.getUsername());
    }

    @Test
    public void testSetUsername_null() {
        user.setUsername(null);
        assertNull(user.getUsername());
    }

    // --- getPassword / setPassword ---

    @Test
    public void testSetAndGetPassword_validValue() {
        user.setPassword("securePass123");
        assertEquals("securePass123", user.getPassword());
    }

    @Test
    public void testSetPassword_overwritesPreviousValue() {
        user.setPassword("oldPassword");
        user.setPassword("newPassword");
        assertEquals("newPassword", user.getPassword());
    }

    @Test
    public void testGetPassword_defaultIsNull() {
        assertNull(user.getPassword());
    }

    @Test
    public void testSetPassword_null() {
        user.setPassword(null);
        assertNull(user.getPassword());
    }

    // --- Validation: username constraints ---

    @Test
    public void testValidation_validUsernameAndPassword() {
        user.setUsername("validUser");
        user.setPassword("validPassword123");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertTrue(violations.isEmpty(), "Expected no violations for valid user");
    }

    @Test
    public void testValidation_usernameNull_shouldFail() {
        user.setUsername(null);
        user.setPassword("validPassword123");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertFalse(violations.isEmpty(), "Expected violations when username is null");
        boolean hasUsernameViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("username"));
        assertTrue(hasUsernameViolation, "Expected violation on username field");
    }

    @Test
    public void testValidation_usernameTooShort_shouldFail() {
        user.setUsername("ab"); // less than 3
        user.setPassword("validPassword123");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertFalse(violations.isEmpty(), "Expected violations when username is too short");
        boolean hasUsernameViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("username"));
        assertTrue(hasUsernameViolation, "Expected violation on username field for short value");
    }

    @Test
    public void testValidation_usernameTooLong_shouldFail() {
        user.setUsername("thisUsernameIsWayTooLong123"); // more than 20
        user.setPassword("validPassword123");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertFalse(violations.isEmpty(), "Expected violations when username is too long");
        boolean hasUsernameViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("username"));
        assertTrue(hasUsernameViolation, "Expected violation on username field for long value");
    }

    @Test
    public void testValidation_usernameMinBoundary_shouldPass() {
        user.setUsername("abc"); // exactly 3
        user.setPassword("validPassword123");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        boolean hasUsernameViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("username"));
        assertFalse(hasUsernameViolation, "Expected no username violation at min boundary (3 chars)");
    }

    @Test
    public void testValidation_usernameMaxBoundary_shouldPass() {
        user.setUsername("12345678901234567890"); // exactly 20
        user.setPassword("validPassword123");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        boolean hasUsernameViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("username"));
        assertFalse(hasUsernameViolation, "Expected no username violation at max boundary (20 chars)");
    }

    // --- Validation: password constraints ---

    @Test
    public void testValidation_passwordNull_shouldFail() {
        user.setUsername("validUser");
        user.setPassword(null);
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertFalse(violations.isEmpty(), "Expected violations when password is null");
        boolean hasPasswordViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("password"));
        assertTrue(hasPasswordViolation, "Expected violation on password field");
    }

    @Test
    public void testValidation
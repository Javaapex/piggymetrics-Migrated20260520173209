package com.piggymetrics.auth.service;

import com.piggymetrics.auth.domain.User;
import com.piggymetrics.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setPassword("plainpassword");
    }

    @Test
    void create_ShouldSaveUser_WhenUserDoesNotExist() {
        when(repository.findById("testuser")).thenReturn(Optional.empty());

        userService.create(testUser);

        verify(repository, times(1)).save(testUser);
    }

    @Test
    void create_ShouldThrowIllegalArgumentException_WhenUserAlreadyExists() {
        User existingUser = new User();
        existingUser.setUsername("testuser");
        existingUser.setPassword("somepassword");

        when(repository.findById("testuser")).thenReturn(Optional.of(existingUser));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.create(testUser)
        );

        assertEquals("user already exists: testuser", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void create_ShouldEncodePassword_BeforeSaving() {
        when(repository.findById("testuser")).thenReturn(Optional.empty());

        String originalPassword = "plainpassword";
        testUser.setPassword(originalPassword);

        userService.create(testUser);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertNotEquals(originalPassword, savedUser.getPassword());

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches(originalPassword, savedUser.getPassword()));
    }

    @Test
    void create_ShouldNotSaveUser_WhenDuplicateUsernameProvided() {
        User duplicate = new User();
        duplicate.setUsername("duplicateUser");
        duplicate.setPassword("password123");

        when(repository.findById("duplicateUser")).thenReturn(Optional.of(duplicate));

        assertThrows(IllegalArgumentException.class, () -> userService.create(duplicate));

        verify(repository, never()).save(any());
    }

    @Test
    void create_ShouldSaveUserWithHashedPassword_NotPlainText() {
        when(repository.findById("testuser")).thenReturn(Optional.empty());

        testUser.setPassword("mySecretPassword");

        userService.create(testUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());

        String savedPassword = captor.getValue().getPassword();
        assertNotNull(savedPassword);
        assertNotEquals("mySecretPassword", savedPassword);
        assertTrue(savedPassword.startsWith("$2a$") || savedPassword.startsWith("$2b$"),
                "Password should be BCrypt encoded");
    }

    @Test
    void create_ShouldCallFindById_WithCorrectUsername() {
        when(repository.findById("testuser")).thenReturn(Optional.empty());

        userService.create(testUser);

        verify(repository, times(1)).findById("testuser");
    }

    @Test
    void create_ExceptionMessage_ShouldContainUsername_WhenUserExists() {
        String username = "existingUser";
        User existing = new User();
        existing.setUsername(username);
        existing.setPassword("password");

        when(repository.findById(username)).thenReturn(Optional.of(existing));

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword("newpassword");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.create(newUser)
        );

        assertTrue(ex.getMessage().contains(username),
                "Exception message should contain the duplicate username");
    }

    @Test
    void create_ShouldModifyUserPassword_ToEncodedValue() {
        when(repository.findById("testuser")).thenReturn(Optional.empty());

        String rawPassword = "rawPassword123";
        testUser.setPassword(rawPassword);

        userService.create(testUser);

        assertNotEquals(rawPassword, testUser.getPassword(),
                "Password on user object should be replaced with encoded value");
    }
}
package com.piggymetrics.auth.controller;

import com.piggymetrics.auth.domain.User;
import com.piggymetrics.auth.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private Principal mockPrincipal;
    private User testUser;

    @BeforeEach
    void setUp() {
        mockPrincipal = mock(Principal.class);
        when(mockPrincipal.getName()).thenReturn("testuser");

        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setPassword("testpassword");
    }

    @Test
    void getUser_shouldReturnSamePrincipal() {
        Principal result = userController.getUser(mockPrincipal);
        assertSame(mockPrincipal, result);
    }

    @Test
    void getUser_shouldReturnPrincipalWithCorrectName() {
        Principal result = userController.getUser(mockPrincipal);
        assertNotNull(result);
        assertEquals("testuser", result.getName());
    }

    @Test
    void getUser_shouldReturnNullWhenPrincipalIsNull() {
        Principal result = userController.getUser(null);
        assertNull(result);
    }

    @Test
    void getUser_shouldNotInteractWithUserService() {
        userController.getUser(mockPrincipal);
        verifyNoInteractions(userService);
    }

    @Test
    void createUser_shouldCallUserServiceCreate() {
        userController.createUser(testUser);
        verify(userService, times(1)).create(testUser);
    }

    @Test
    void createUser_shouldPassCorrectUserToService() {
        User specificUser = new User();
        specificUser.setUsername("specificUser");
        specificUser.setPassword("specificPassword");

        userController.createUser(specificUser);

        verify(userService).create(specificUser);
    }

    @Test
    void createUser_shouldNotReturnAnyValue() {
        doNothing().when(userService).create(any(User.class));
        assertDoesNotThrow(() -> userController.createUser(testUser));
        verify(userService).create(testUser);
    }

    @Test
    void createUser_shouldPropagateExceptionFromService() {
        doThrow(new RuntimeException("Service error")).when(userService).create(any(User.class));
        assertThrows(RuntimeException.class, () -> userController.createUser(testUser));
    }

    @Test
    void createUser_shouldCallServiceExactlyOnce() {
        userController.createUser(testUser);
        verify(userService, times(1)).create(any(User.class));
        verifyNoMoreInteractions(userService);
    }

    @Test
    void createUser_withDifferentUsers_shouldCallServiceForEach() {
        User user1 = new User();
        user1.setUsername("user1");
        user1.setPassword("password1");

        User user2 = new User();
        user2.setUsername("user2");
        user2.setPassword("password2");

        userController.createUser(user1);
        userController.createUser(user2);

        verify(userService, times(1)).create(user1);
        verify(userService, times(1)).create(user2);
        verify(userService, times(2)).create(any(User.class));
    }

    @Test
    void getUser_withDifferentPrincipals_shouldReturnCorrectPrincipal() {
        Principal anotherPrincipal = mock(Principal.class);
        when(anotherPrincipal.getName()).thenReturn("anotherUser");

        Principal result1 = userController.getUser(mockPrincipal);
        Principal result2 = userController.getUser(anotherPrincipal);

        assertEquals("testuser", result1.getName());
        assertEquals("anotherUser", result2.getName());
        assertNotSame(result1, result2);
    }
}
package com.piggymetrics.auth.service.security;

import com.piggymetrics.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MongoUserDetailsServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private MongoUserDetailsService mongoUserDetailsService;

    private org.springframework.security.core.userdetails.User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new org.springframework.security.core.userdetails.User(
                "testuser",
                "password",
                java.util.Collections.emptyList()
        );
    }

    @Test
    void loadUserByUsername_whenUserExists_returnsUserDetails() {
        when(repository.findById("testuser")).thenReturn(Optional.of(mockUser));

        UserDetails result = mongoUserDetailsService.loadUserByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("password", result.getPassword());
        verify(repository, times(1)).findById("testuser");
    }

    @Test
    void loadUserByUsername_whenUserDoesNotExist_throwsUsernameNotFoundException() {
        when(repository.findById("unknownuser")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> mongoUserDetailsService.loadUserByUsername("unknownuser")
        );

        assertEquals("unknownuser", exception.getMessage());
        verify(repository, times(1)).findById("unknownuser");
    }

    @Test
    void loadUserByUsername_whenUsernameIsNull_throwsUsernameNotFoundException() {
        when(repository.findById(null)).thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> mongoUserDetailsService.loadUserByUsername(null)
        );

        verify(repository, times(1)).findById(null);
    }

    @Test
    void loadUserByUsername_whenUsernameIsEmpty_throwsUsernameNotFoundException() {
        when(repository.findById("")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> mongoUserDetailsService.loadUserByUsername("")
        );

        assertEquals("", exception.getMessage());
        verify(repository, times(1)).findById("");
    }

    @Test
    void loadUserByUsername_whenUserExists_returnsCorrectUserDetails() {
        org.springframework.security.core.userdetails.User anotherUser =
                new org.springframework.security.core.userdetails.User(
                        "admin",
                        "adminpass",
                        java.util.Collections.singletonList(
                                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                );

        when(repository.findById("admin")).thenReturn(Optional.of(anotherUser));

        UserDetails result = mongoUserDetailsService.loadUserByUsername("admin");

        assertNotNull(result);
        assertEquals("admin", result.getUsername());
        assertEquals("adminpass", result.getPassword());
        assertFalse(result.getAuthorities().isEmpty());
        assertEquals(1, result.getAuthorities().size());
        verify(repository, times(1)).findById("admin");
    }

    @Test
    void loadUserByUsername_repositoryCalledExactlyOnce() {
        when(repository.findById("testuser")).thenReturn(Optional.of(mockUser));

        mongoUserDetailsService.loadUserByUsername("testuser");

        verify(repository, times(1)).findById("testuser");
        verifyNoMoreInteractions(repository);
    }

    @Test
    void loadUserByUsername_exceptionMessageMatchesUsername() {
        String username = "missingUser";
        when(repository.findById(username)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> mongoUserDetailsService.loadUserByUsername(username)
        );

        assertEquals(username, exception.getMessage());
    }
}
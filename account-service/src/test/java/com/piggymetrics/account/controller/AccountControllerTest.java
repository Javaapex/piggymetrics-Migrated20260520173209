package com.piggymetrics.account.controller;

import com.piggymetrics.account.domain.Account;
import com.piggymetrics.account.domain.User;
import com.piggymetrics.account.service.AccountService;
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
public class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private Account mockAccount;
    private User mockUser;
    private Principal mockPrincipal;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockUser = new User();
        mockPrincipal = mock(Principal.class);
    }

    // Tests for getAccountByName

    @Test
    void getAccountByName_returnsAccountFromService() {
        String name = "demo";
        when(accountService.findByName(name)).thenReturn(mockAccount);

        Account result = accountController.getAccountByName(name);

        assertNotNull(result);
        assertEquals(mockAccount, result);
        verify(accountService, times(1)).findByName(name);
    }

    @Test
    void getAccountByName_withDifferentName_returnsCorrectAccount() {
        String name = "john";
        Account johnAccount = new Account();
        when(accountService.findByName(name)).thenReturn(johnAccount);

        Account result = accountController.getAccountByName(name);

        assertEquals(johnAccount, result);
        verify(accountService).findByName("john");
    }

    @Test
    void getAccountByName_whenServiceReturnsNull_returnsNull() {
        String name = "nonexistent";
        when(accountService.findByName(name)).thenReturn(null);

        Account result = accountController.getAccountByName(name);

        assertNull(result);
        verify(accountService).findByName(name);
    }

    @Test
    void getAccountByName_serviceThrowsException_propagatesException() {
        String name = "errorUser";
        when(accountService.findByName(name)).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> accountController.getAccountByName(name));
        verify(accountService).findByName(name);
    }

    // Tests for getCurrentAccount

    @Test
    void getCurrentAccount_returnsPrincipalAccount() {
        String principalName = "currentUser";
        when(mockPrincipal.getName()).thenReturn(principalName);
        when(accountService.findByName(principalName)).thenReturn(mockAccount);

        Account result = accountController.getCurrentAccount(mockPrincipal);

        assertNotNull(result);
        assertEquals(mockAccount, result);
        verify(accountService, times(1)).findByName(principalName);
    }

    @Test
    void getCurrentAccount_usesPrincipalNameToFindAccount() {
        String principalName = "specificUser";
        Account specificAccount = new Account();
        when(mockPrincipal.getName()).thenReturn(principalName);
        when(accountService.findByName(principalName)).thenReturn(specificAccount);

        Account result = accountController.getCurrentAccount(mockPrincipal);

        assertEquals(specificAccount, result);
        verify(mockPrincipal, atLeastOnce()).getName();
        verify(accountService).findByName(principalName);
    }

    @Test
    void getCurrentAccount_whenServiceReturnsNull_returnsNull() {
        String principalName = "userWithNoAccount";
        when(mockPrincipal.getName()).thenReturn(principalName);
        when(accountService.findByName(principalName)).thenReturn(null);

        Account result = accountController.getCurrentAccount(mockPrincipal);

        assertNull(result);
        verify(accountService).findByName(principalName);
    }

    @Test
    void getCurrentAccount_serviceThrowsException_propagatesException() {
        String principalName = "errorUser";
        when(mockPrincipal.getName()).thenReturn(principalName);
        when(accountService.findByName(principalName)).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () -> accountController.getCurrentAccount(mockPrincipal));
    }

    // Tests for saveCurrentAccount

    @Test
    void saveCurrentAccount_callsServiceWithPrincipalNameAndAccount() {
        String principalName = "currentUser";
        when(mockPrincipal.getName()).thenReturn(principalName);

        accountController.saveCurrentAccount(mockPrincipal, mockAccount);

        verify(accountService, times(1)).saveChanges(principalName, mockAccount);
    }

    @Test
    void saveCurrentAccount_usesPrincipalNameCorrectly() {
        String principalName = "anotherUser";
        Account anotherAccount = new Account();
        when(mockPrincipal.getName()).thenReturn(principalName);

        accountController.saveCurrentAccount(mockPrincipal, anotherAccount);

        verify(accountService).saveChanges(eq(principalName), eq(anotherAccount));
        verify(mockPrincipal, atLeastOnce()).getName();
    }

    @Test
    void saveCurrentAccount_serviceThrowsException_propagatesException() {
        String principalName = "errorUser";
        when(mockPrincipal.getName()).thenReturn(principalName);
        doThrow(new RuntimeException("Save failed")).when(account
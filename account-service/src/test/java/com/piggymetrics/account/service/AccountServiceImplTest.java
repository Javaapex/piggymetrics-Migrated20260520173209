package com.piggymetrics.account.service;

import com.piggymetrics.account.client.AuthServiceClient;
import com.piggymetrics.account.client.StatisticsServiceClient;
import com.piggymetrics.account.domain.Account;
import com.piggymetrics.account.domain.Currency;
import com.piggymetrics.account.domain.Saving;
import com.piggymetrics.account.domain.User;
import com.piggymetrics.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {

    @Mock
    private StatisticsServiceClient statisticsClient;

    @Mock
    private AuthServiceClient authClient;

    @Mock
    private AccountRepository repository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private User testUser;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testUser");
        testUser.setPassword("testPassword");

        testAccount = new Account();
        testAccount.setName("testUser");
        testAccount.setLastSeen(new Date());

        Saving saving = new Saving();
        saving.setAmount(new BigDecimal(0));
        saving.setCurrency(Currency.getDefault());
        saving.setInterest(new BigDecimal(0));
        saving.setDeposit(false);
        saving.setCapitalization(false);
        testAccount.setSaving(saving);
    }

    // ===================== findByName tests =====================

    @Test
    void findByName_shouldReturnAccountWhenFound() {
        when(repository.findByName("testUser")).thenReturn(testAccount);

        Account result = accountService.findByName("testUser");

        assertNotNull(result);
        assertEquals("testUser", result.getName());
        verify(repository, times(1)).findByName("testUser");
    }

    @Test
    void findByName_shouldReturnNullWhenNotFound() {
        when(repository.findByName("nonExistent")).thenReturn(null);

        Account result = accountService.findByName("nonExistent");

        assertNull(result);
        verify(repository, times(1)).findByName("nonExistent");
    }

    @Test
    void findByName_shouldThrowExceptionWhenNameIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> accountService.findByName(""));
        verify(repository, never()).findByName(any());
    }

    @Test
    void findByName_shouldThrowExceptionWhenNameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> accountService.findByName(null));
        verify(repository, never()).findByName(any());
    }

    // ===================== create tests =====================

    @Test
    void create_shouldCreateNewAccountSuccessfully() {
        when(repository.findByName("testUser")).thenReturn(null);
        doNothing().when(authClient).createUser(testUser);
        when(repository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.create(testUser);

        assertNotNull(result);
        assertEquals("testUser", result.getName());
        assertNotNull(result.getLastSeen());
        assertNotNull(result.getSaving());
        verify(authClient, times(1)).createUser(testUser);
        verify(repository, times(1)).save(any(Account.class));
    }

    @Test
    void create_shouldInitializeSavingWithDefaultValues() {
        when(repository.findByName("testUser")).thenReturn(null);
        doNothing().when(authClient).createUser(testUser);
        when(repository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.create(testUser);

        Saving saving = result.getSaving();
        assertNotNull(saving);
        assertEquals(new BigDecimal(0), saving.getAmount());
        assertEquals(Currency.getDefault(), saving.getCurrency());
        assertEquals(new BigDecimal(0), saving.getInterest());
        assertFalse(saving.isDeposit());
        assertFalse(saving.isCapitalization());
    }

    @Test
    void create_shouldThrowExceptionWhenAccountAlreadyExists() {
        when(repository.findByName("testUser")).thenReturn(testAccount);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> accountService.create(testUser));

        assertTrue(exception.getMessage().contains("account already exists"));
        assertTrue(exception.getMessage().contains("testUser"));
        verify(authClient, never()).createUser(any());
        verify(repository, never()).save(any());
    }

    @Test
    void create_shouldCallAuthClientBeforeSavingAccount() {
        when(repository.findByName("testUser")).thenReturn(null);
        doNothing().when(authClient).createUser(testUser);

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        when(repository.save(accountCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0
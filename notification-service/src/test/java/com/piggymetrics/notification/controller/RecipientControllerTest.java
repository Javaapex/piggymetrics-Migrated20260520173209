package com.piggymetrics.notification.controller;

import com.piggymetrics.notification.domain.Recipient;
import com.piggymetrics.notification.service.RecipientService;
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
public class RecipientControllerTest {

    @Mock
    private RecipientService recipientService;

    @InjectMocks
    private RecipientController recipientController;

    private Principal principal;
    private Recipient recipient;

    @BeforeEach
    void setUp() {
        principal = mock(Principal.class);
        recipient = new Recipient();
        recipient.setAccountName("testUser");
    }

    @Test
    void getCurrentNotificationsSettings_returnsRecipientFromService() {
        when(principal.getName()).thenReturn("testUser");
        when(recipientService.findByAccountName("testUser")).thenReturn(recipient);

        Object result = recipientController.getCurrentNotificationsSettings(principal);

        assertNotNull(result);
        assertEquals(recipient, result);
        verify(recipientService, times(1)).findByAccountName("testUser");
    }

    @Test
    void getCurrentNotificationsSettings_callsServiceWithPrincipalName() {
        when(principal.getName()).thenReturn("anotherUser");
        Recipient anotherRecipient = new Recipient();
        anotherRecipient.setAccountName("anotherUser");
        when(recipientService.findByAccountName("anotherUser")).thenReturn(anotherRecipient);

        Object result = recipientController.getCurrentNotificationsSettings(principal);

        assertNotNull(result);
        assertEquals(anotherRecipient, result);
        verify(recipientService).findByAccountName("anotherUser");
        verify(principal, atLeastOnce()).getName();
    }

    @Test
    void getCurrentNotificationsSettings_returnsNullWhenServiceReturnsNull() {
        when(principal.getName()).thenReturn("unknownUser");
        when(recipientService.findByAccountName("unknownUser")).thenReturn(null);

        Object result = recipientController.getCurrentNotificationsSettings(principal);

        assertNull(result);
        verify(recipientService).findByAccountName("unknownUser");
    }

    @Test
    void getCurrentNotificationsSettings_propagatesExceptionFromService() {
        when(principal.getName()).thenReturn("testUser");
        when(recipientService.findByAccountName("testUser")).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () ->
                recipientController.getCurrentNotificationsSettings(principal));

        verify(recipientService).findByAccountName("testUser");
    }

    @Test
    void saveCurrentNotificationsSettings_returnsSavedRecipient() {
        when(principal.getName()).thenReturn("testUser");
        when(recipientService.save("testUser", recipient)).thenReturn(recipient);

        Object result = recipientController.saveCurrentNotificationsSettings(principal, recipient);

        assertNotNull(result);
        assertEquals(recipient, result);
        verify(recipientService, times(1)).save("testUser", recipient);
    }

    @Test
    void saveCurrentNotificationsSettings_callsServiceWithCorrectArguments() {
        String accountName = "specificUser";
        Recipient newRecipient = new Recipient();
        newRecipient.setAccountName(accountName);

        when(principal.getName()).thenReturn(accountName);
        when(recipientService.save(accountName, newRecipient)).thenReturn(newRecipient);

        Object result = recipientController.saveCurrentNotificationsSettings(principal, newRecipient);

        assertNotNull(result);
        assertEquals(newRecipient, result);
        verify(recipientService).save(accountName, newRecipient);
        verify(principal, atLeastOnce()).getName();
    }

    @Test
    void saveCurrentNotificationsSettings_propagatesExceptionFromService() {
        when(principal.getName()).thenReturn("testUser");
        when(recipientService.save("testUser", recipient)).thenThrow(new RuntimeException("Save failed"));

        assertThrows(RuntimeException.class, () ->
                recipientController.saveCurrentNotificationsSettings(principal, recipient));

        verify(recipientService).save("testUser", recipient);
    }

    @Test
    void saveCurrentNotificationsSettings_returnsUpdatedRecipientFromService() {
        Recipient updatedRecipient = new Recipient();
        updatedRecipient.setAccountName("testUser");

        when(principal.getName()).thenReturn("testUser");
        when(recipientService.save("testUser", recipient)).thenReturn(updatedRecipient);

        Object result = recipientController.saveCurrentNotificationsSettings(principal, recipient);

        assertNotNull(result);
        assertEquals(updatedRecipient, result);
        verify(recipientService).save("testUser", recipient);
    }

    @Test
    void getCurrentNotificationsSettings_usesExactPrincipalName() {
        String exactName = "user@example.com";
        when(principal.getName()).thenReturn(exactName);
        Recipient expectedRecipient = new Recipient();
        expectedRecipient.setAccountName(exactName);
        when(recipientService.findByAccountName(exactName)).thenReturn(expectedRecipient);

        Object result = recipientController.getCurrentNotificationsSettings(principal);

        assertEquals(expectedRecipient, result);
        verify(recipientService, never()).findByAccountName("wrongName");
        verify
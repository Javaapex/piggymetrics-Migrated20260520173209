package com.piggymetrics.notification.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class NotificationSettingsTest {

    private NotificationSettings notificationSettings;

    @BeforeEach
    public void setUp() {
        notificationSettings = new NotificationSettings();
    }

    // Tests for getActive / setActive

    @Test
    public void testSetAndGetActive_True() {
        notificationSettings.setActive(true);
        assertEquals(Boolean.TRUE, notificationSettings.getActive());
    }

    @Test
    public void testSetAndGetActive_False() {
        notificationSettings.setActive(false);
        assertEquals(Boolean.FALSE, notificationSettings.getActive());
    }

    @Test
    public void testSetAndGetActive_Null() {
        notificationSettings.setActive(null);
        assertNull(notificationSettings.getActive());
    }

    @Test
    public void testGetActive_DefaultIsNull() {
        NotificationSettings fresh = new NotificationSettings();
        assertNull(fresh.getActive());
    }

    // Tests for getFrequency / setFrequency

    @Test
    public void testSetAndGetFrequency_Weekly() {
        notificationSettings.setFrequency(Frequency.WEEKLY);
        assertEquals(Frequency.WEEKLY, notificationSettings.getFrequency());
    }

    @Test
    public void testSetAndGetFrequency_Monthly() {
        notificationSettings.setFrequency(Frequency.MONTHLY);
        assertEquals(Frequency.MONTHLY, notificationSettings.getFrequency());
    }

    @Test
    public void testSetAndGetFrequency_Null() {
        notificationSettings.setFrequency(null);
        assertNull(notificationSettings.getFrequency());
    }

    @Test
    public void testGetFrequency_DefaultIsNull() {
        NotificationSettings fresh = new NotificationSettings();
        assertNull(fresh.getFrequency());
    }

    @Test
    public void testSetFrequency_OverwritesPreviousValue() {
        notificationSettings.setFrequency(Frequency.WEEKLY);
        assertEquals(Frequency.WEEKLY, notificationSettings.getFrequency());
        notificationSettings.setFrequency(Frequency.MONTHLY);
        assertEquals(Frequency.MONTHLY, notificationSettings.getFrequency());
    }

    // Tests for getLastNotified / setLastNotified

    @Test
    public void testSetAndGetLastNotified_SpecificDate() {
        Date date = new Date(1_000_000L);
        notificationSettings.setLastNotified(date);
        assertEquals(date, notificationSettings.getLastNotified());
    }

    @Test
    public void testSetAndGetLastNotified_Null() {
        notificationSettings.setLastNotified(null);
        assertNull(notificationSettings.getLastNotified());
    }

    @Test
    public void testGetLastNotified_DefaultIsNull() {
        NotificationSettings fresh = new NotificationSettings();
        assertNull(fresh.getLastNotified());
    }

    @Test
    public void testSetLastNotified_OverwritesPreviousValue() {
        Date firstDate = new Date(1_000_000L);
        Date secondDate = new Date(2_000_000L);
        notificationSettings.setLastNotified(firstDate);
        assertEquals(firstDate, notificationSettings.getLastNotified());
        notificationSettings.setLastNotified(secondDate);
        assertEquals(secondDate, notificationSettings.getLastNotified());
    }

    @Test
    public void testSetLastNotified_CurrentTime() {
        Date now = new Date();
        notificationSettings.setLastNotified(now);
        assertEquals(now.getTime(), notificationSettings.getLastNotified().getTime());
    }

    // Tests for combined state

    @Test
    public void testFullyPopulatedSettings() {
        Date date = new Date(5_000_000L);
        notificationSettings.setActive(true);
        notificationSettings.setFrequency(Frequency.WEEKLY);
        notificationSettings.setLastNotified(date);

        assertEquals(Boolean.TRUE, notificationSettings.getActive());
        assertEquals(Frequency.WEEKLY, notificationSettings.getFrequency());
        assertEquals(date, notificationSettings.getLastNotified());
    }

    @Test
    public void testSettingsWithActiveFalseAndNoLastNotified() {
        notificationSettings.setActive(false);
        notificationSettings.setFrequency(Frequency.MONTHLY);

        assertEquals(Boolean.FALSE, notificationSettings.getActive());
        assertEquals(Frequency.MONTHLY, notificationSettings.getFrequency());
        assertNull(notificationSettings.getLastNotified());
    }

    @Test
    public void testSetActive_TogglesCorrectly() {
        notificationSettings.setActive(true);
        assertTrue(notificationSettings.getActive());
        notificationSettings.setActive(false);
        assertFalse(notificationSettings.getActive());
    }

    @Test
    public void testLastNotified_ReturnsSameReference() {
        Date date = new Date(9_999_999L);
        notificationSettings.setLastNotified(date);
        assertSame(date, notificationSettings.getLastNotified());
    }
}
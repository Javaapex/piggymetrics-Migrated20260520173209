package com.piggymetrics.account.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class SavingTest {

    private Saving saving;

    @BeforeEach
    void setUp() {
        saving = new Saving();
    }

    // --- getAmount / setAmount ---

    @Test
    void testSetAndGetAmount_positiveValue() {
        BigDecimal amount = new BigDecimal("1500.75");
        saving.setAmount(amount);
        assertEquals(new BigDecimal("1500.75"), saving.getAmount());
    }

    @Test
    void testSetAndGetAmount_zero() {
        saving.setAmount(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, saving.getAmount());
    }

    @Test
    void testSetAndGetAmount_negativeValue() {
        BigDecimal negative = new BigDecimal("-250.00");
        saving.setAmount(negative);
        assertEquals(new BigDecimal("-250.00"), saving.getAmount());
    }

    @Test
    void testSetAmount_null() {
        saving.setAmount(null);
        assertNull(saving.getAmount());
    }

    @Test
    void testGetAmount_defaultIsNull() {
        assertNull(saving.getAmount());
    }

    // --- getCurrency / setCurrency ---

    @Test
    void testSetAndGetCurrency_usd() {
        saving.setCurrency(Currency.USD);
        assertEquals(Currency.USD, saving.getCurrency());
    }

    @Test
    void testSetAndGetCurrency_eur() {
        saving.setCurrency(Currency.EUR);
        assertEquals(Currency.EUR, saving.getCurrency());
    }

    @Test
    void testSetCurrency_null() {
        saving.setCurrency(null);
        assertNull(saving.getCurrency());
    }

    @Test
    void testGetCurrency_defaultIsNull() {
        assertNull(saving.getCurrency());
    }

    @Test
    void testSetCurrency_overwritesPreviousValue() {
        saving.setCurrency(Currency.USD);
        saving.setCurrency(Currency.EUR);
        assertEquals(Currency.EUR, saving.getCurrency());
    }

    // --- getInterest / setInterest ---

    @Test
    void testSetAndGetInterest_typicalRate() {
        BigDecimal interest = new BigDecimal("3.5");
        saving.setInterest(interest);
        assertEquals(new BigDecimal("3.5"), saving.getInterest());
    }

    @Test
    void testSetAndGetInterest_zero() {
        saving.setInterest(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, saving.getInterest());
    }

    @Test
    void testSetInterest_null() {
        saving.setInterest(null);
        assertNull(saving.getInterest());
    }

    @Test
    void testGetInterest_defaultIsNull() {
        assertNull(saving.getInterest());
    }

    @Test
    void testSetInterest_highPrecision() {
        BigDecimal highPrecision = new BigDecimal("0.123456789");
        saving.setInterest(highPrecision);
        assertEquals(new BigDecimal("0.123456789"), saving.getInterest());
    }

    // --- getDeposit / setDeposit ---

    @Test
    void testSetAndGetDeposit_true() {
        saving.setDeposit(Boolean.TRUE);
        assertTrue(saving.getDeposit());
    }

    @Test
    void testSetAndGetDeposit_false() {
        saving.setDeposit(Boolean.FALSE);
        assertFalse(saving.getDeposit());
    }

    @Test
    void testSetDeposit_null() {
        saving.setDeposit(null);
        assertNull(saving.getDeposit());
    }

    @Test
    void testGetDeposit_defaultIsNull() {
        assertNull(saving.getDeposit());
    }

    @Test
    void testSetDeposit_overwritesPreviousValue() {
        saving.setDeposit(Boolean.TRUE);
        saving.setDeposit(Boolean.FALSE);
        assertFalse(saving.getDeposit());
    }

    // --- getCapitalization / setCapitalization ---

    @Test
    void testSetAndGetCapitalization_true() {
        saving.setCapitalization(Boolean.TRUE);
        assertTrue(saving.getCapitalization());
    }

    @Test
    void testSetAndGetCapitalization_false() {
        saving.setCapitalization(Boolean.FALSE);
        assertFalse(saving.getCapitalization());
    }

    @Test
    void testSetCapitalization_null() {
        saving.setCapitalization(null);
        assertNull(saving.getCapitalization());
    }

    @Test
    void testGetCapitalization_defaultIsNull() {
        assertNull(saving.getCapitalization());
    }

    @Test
    void testSetCapitalization_overwritesPreviousValue() {
        saving.setCapitalization(Boolean.FALSE);
        saving.setCapitalization(Boolean.TRUE);
        assertTrue(saving.getCapitalization());
    }

    // --- Combined / integration-style tests ---

    @Test
    void testFullyPopulatedSaving() {
        saving.setAmount(new BigDecimal("10000.00"));
        saving.setCurrency(Currency.USD);
        saving.setInterest(new BigDecimal("5.0"));
        saving.setDeposit(Boolean.TRUE);
        saving.setCapitalization(Boolean.TRUE);

        assertEquals(new BigDecimal("10000.00"), saving.getAmount());
        assertEquals(Currency.USD, saving.getCurrency());
        assertEquals(new BigDecimal("5.0"), saving.getInterest());
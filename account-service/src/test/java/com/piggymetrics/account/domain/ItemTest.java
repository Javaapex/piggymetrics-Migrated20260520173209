package com.piggymetrics.account.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    private Item item;

    @BeforeEach
    public void setUp() {
        item = new Item();
    }

    // --- title tests ---

    @Test
    public void testSetAndGetTitle_normalValue() {
        item.setTitle("Groceries");
        assertEquals("Groceries", item.getTitle());
    }

    @Test
    public void testSetAndGetTitle_minLengthValue() {
        item.setTitle("A");
        assertEquals("A", item.getTitle());
    }

    @Test
    public void testSetAndGetTitle_maxLengthValue() {
        String maxTitle = "12345678901234567890"; // 20 chars
        item.setTitle(maxTitle);
        assertEquals(maxTitle, item.getTitle());
    }

    @Test
    public void testSetTitle_nullValue() {
        item.setTitle(null);
        assertNull(item.getTitle());
    }

    @Test
    public void testSetTitle_emptyString() {
        item.setTitle("");
        assertEquals("", item.getTitle());
    }

    @Test
    public void testSetTitle_overwritesPreviousValue() {
        item.setTitle("First");
        item.setTitle("Second");
        assertEquals("Second", item.getTitle());
    }

    // --- amount tests ---

    @Test
    public void testSetAndGetAmount_positiveValue() {
        BigDecimal amount = new BigDecimal("100.50");
        item.setAmount(amount);
        assertEquals(new BigDecimal("100.50"), item.getAmount());
    }

    @Test
    public void testSetAndGetAmount_zeroValue() {
        BigDecimal amount = BigDecimal.ZERO;
        item.setAmount(amount);
        assertEquals(BigDecimal.ZERO, item.getAmount());
    }

    @Test
    public void testSetAndGetAmount_largeValue() {
        BigDecimal amount = new BigDecimal("9999999.99");
        item.setAmount(amount);
        assertEquals(new BigDecimal("9999999.99"), item.getAmount());
    }

    @Test
    public void testSetAmount_nullValue() {
        item.setAmount(null);
        assertNull(item.getAmount());
    }

    @Test
    public void testSetAmount_negativeValue() {
        BigDecimal amount = new BigDecimal("-50.00");
        item.setAmount(amount);
        assertEquals(new BigDecimal("-50.00"), item.getAmount());
    }

    @Test
    public void testSetAmount_overwritesPreviousValue() {
        item.setAmount(new BigDecimal("10.00"));
        item.setAmount(new BigDecimal("20.00"));
        assertEquals(new BigDecimal("20.00"), item.getAmount());
    }

    // --- currency tests ---

    @Test
    public void testSetAndGetCurrency_USD() {
        item.setCurrency(Currency.USD);
        assertEquals(Currency.USD, item.getCurrency());
    }

    @Test
    public void testSetAndGetCurrency_EUR() {
        item.setCurrency(Currency.EUR);
        assertEquals(Currency.EUR, item.getCurrency());
    }

    @Test
    public void testSetCurrency_nullValue() {
        item.setCurrency(null);
        assertNull(item.getCurrency());
    }

    @Test
    public void testSetCurrency_overwritesPreviousValue() {
        item.setCurrency(Currency.USD);
        item.setCurrency(Currency.EUR);
        assertEquals(Currency.EUR, item.getCurrency());
    }

    // --- period tests ---

    @Test
    public void testSetAndGetPeriod_day() {
        item.setPeriod(TimePeriod.DAY);
        assertEquals(TimePeriod.DAY, item.getPeriod());
    }

    @Test
    public void testSetAndGetPeriod_month() {
        item.setPeriod(TimePeriod.MONTH);
        assertEquals(TimePeriod.MONTH, item.getPeriod());
    }

    @Test
    public void testSetAndGetPeriod_year() {
        item.setPeriod(TimePeriod.YEAR);
        assertEquals(TimePeriod.YEAR, item.getPeriod());
    }

    @Test
    public void testSetPeriod_nullValue() {
        item.setPeriod(null);
        assertNull(item.getPeriod());
    }

    @Test
    public void testSetPeriod_overwritesPreviousValue() {
        item.setPeriod(TimePeriod.DAY);
        item.setPeriod(TimePeriod.YEAR);
        assertEquals(TimePeriod.YEAR, item.getPeriod());
    }

    // --- icon tests ---

    @Test
    public void testSetAndGetIcon_normalValue() {
        item.setIcon("icon-food");
        assertEquals("icon-food", item.getIcon());
    }

    @Test
    public void testSetIcon_nullValue() {
        item.setIcon(null);
        assertNull(item.getIcon());
    }

    @Test
    public void testSetIcon_emptyString() {
        item.setIcon("");
        assertEquals("", item.getIcon());
    }

    @Test
    public void testSetIcon_overwritesPreviousValue() {
        item.setIcon("icon-old");
        item.setIcon("icon-new");
        assertEquals("icon-new", item.getIcon());
    }

    // --- default state tests ---

    @Test
    public void testDefaultState_allFieldsNull() {
        Item newItem = new Item();
        assertNull(newItem.getTitle());
        assertNull(newItem.getAmount());
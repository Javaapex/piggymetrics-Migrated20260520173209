package com.piggymetrics.account.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account();
    }

    // --- getName / setName ---

    @Test
    void testSetAndGetName_normalValue() {
        account.setName("john");
        assertEquals("john", account.getName());
    }

    @Test
    void testSetAndGetName_nullValue() {
        account.setName(null);
        assertNull(account.getName());
    }

    @Test
    void testSetAndGetName_emptyString() {
        account.setName("");
        assertEquals("", account.getName());
    }

    // --- getLastSeen / setLastSeen ---

    @Test
    void testSetAndGetLastSeen_specificDate() {
        Date now = new Date();
        account.setLastSeen(now);
        assertEquals(now, account.getLastSeen());
    }

    @Test
    void testSetAndGetLastSeen_nullDate() {
        account.setLastSeen(null);
        assertNull(account.getLastSeen());
    }

    @Test
    void testSetAndGetLastSeen_pastDate() {
        Date past = new Date(0L); // epoch
        account.setLastSeen(past);
        assertEquals(new Date(0L), account.getLastSeen());
    }

    // --- getIncomes / setIncomes ---

    @Test
    void testSetAndGetIncomes_nonEmptyList() {
        Item item1 = new Item();
        Item item2 = new Item();
        List<Item> incomes = Arrays.asList(item1, item2);
        account.setIncomes(incomes);
        assertEquals(2, account.getIncomes().size());
        assertSame(item1, account.getIncomes().get(0));
        assertSame(item2, account.getIncomes().get(1));
    }

    @Test
    void testSetAndGetIncomes_emptyList() {
        account.setIncomes(Collections.emptyList());
        assertNotNull(account.getIncomes());
        assertTrue(account.getIncomes().isEmpty());
    }

    @Test
    void testSetAndGetIncomes_nullList() {
        account.setIncomes(null);
        assertNull(account.getIncomes());
    }

    // --- getExpenses / setExpenses ---

    @Test
    void testSetAndGetExpenses_nonEmptyList() {
        Item item = new Item();
        List<Item> expenses = Collections.singletonList(item);
        account.setExpenses(expenses);
        assertEquals(1, account.getExpenses().size());
        assertSame(item, account.getExpenses().get(0));
    }

    @Test
    void testSetAndGetExpenses_emptyList() {
        account.setExpenses(Collections.emptyList());
        assertNotNull(account.getExpenses());
        assertTrue(account.getExpenses().isEmpty());
    }

    @Test
    void testSetAndGetExpenses_nullList() {
        account.setExpenses(null);
        assertNull(account.getExpenses());
    }

    // --- getSaving / setSaving ---

    @Test
    void testSetAndGetSaving_nonNullSaving() {
        Saving saving = new Saving();
        account.setSaving(saving);
        assertSame(saving, account.getSaving());
    }

    @Test
    void testSetAndGetSaving_nullSaving() {
        account.setSaving(null);
        assertNull(account.getSaving());
    }

    @Test
    void testSetAndGetSaving_replaceSaving() {
        Saving saving1 = new Saving();
        Saving saving2 = new Saving();
        account.setSaving(saving1);
        account.setSaving(saving2);
        assertSame(saving2, account.getSaving());
        assertNotSame(saving1, account.getSaving());
    }

    // --- getNote / setNote ---

    @Test
    void testSetAndGetNote_normalNote() {
        account.setNote("This is a note");
        assertEquals("This is a note", account.getNote());
    }

    @Test
    void testSetAndGetNote_emptyNote() {
        account.setNote("");
        assertEquals("", account.getNote());
    }

    @Test
    void testSetAndGetNote_nullNote() {
        account.setNote(null);
        assertNull(account.getNote());
    }

    @Test
    void testSetAndGetNote_longNote() {
        String longNote = "a".repeat(20_000);
        account.setNote(longNote);
        assertEquals(20_000, account.getNote().length());
        assertEquals(longNote, account.getNote());
    }

    // --- Default state ---

    @Test
    void testDefaultState_allFieldsNull() {
        Account freshAccount = new Account();
        assertNull(freshAccount.getName());
        assertNull(freshAccount.getLastSeen());
        assertNull(freshAccount.getIncomes());
        assertNull(freshAccount.getExpenses());
        assertNull(freshAccount.getSaving());
        assertNull(freshAccount.getNote());
    }

    // --- Overwrite behavior ---

    @Test
    void testSetName_overwriteExistingValue() {
        account.setName("first");
        account.setName("second");
        assertEquals("second", account.getName());
    }

    @Test
    void testSetLastSeen_overwriteExistingValue() {
        Date first = new Date(1000L);
        Date second = new Date(2000L);
        account.setLastSeen(first);
        account.setLastSeen
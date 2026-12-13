/*
 * InventoryLogicTest.java
 * Unit tests for the plain Java parts of the app that run without the
 * emulator: the SHA-256 password hash and the low stock check.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InventoryLogicTest {

    // The hash of "password" should match the known SHA-256 value
    @Test
    public void hashPassword_matchesKnownSha256() {
        assertEquals("5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8",
                InventoryDatabase.hashPassword("password"));
    }

    // Two different passwords should never give the same hash
    @Test
    public void hashPassword_differentPasswordsGiveDifferentHashes() {
        assertNotEquals(InventoryDatabase.hashPassword("parts123"),
                InventoryDatabase.hashPassword("parts124"));
    }

    // 2, 1, and 0 are low stock. 3 and up are not.
    @Test
    public void isLowStock_usesThresholdOfTwo() {
        assertTrue(SmsAlertHelper.isLowStock(0));
        assertTrue(SmsAlertHelper.isLowStock(1));
        assertTrue(SmsAlertHelper.isLowStock(2));
        assertFalse(SmsAlertHelper.isLowStock(3));
        assertFalse(SmsAlertHelper.isLowStock(12));
    }
}

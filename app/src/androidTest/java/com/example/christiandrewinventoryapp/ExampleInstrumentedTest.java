/*
 * ExampleInstrumentedTest.java
 * Test that runs on the emulator or a phone. It checks that the app
 * loads with the right package name.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    // Makes sure the app under test is the inventory app
    @Test
    public void useAppContext() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.christiandrewinventoryapp", appContext.getPackageName());
    }
}

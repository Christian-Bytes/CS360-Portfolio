/*
 * SmsAlertHelper.java
 * Everything for the low stock text alerts in one place. It saves the
 * on/off choice and phone number in SharedPreferences, checks the SEND_SMS
 * permission, and sends the text with SmsManager.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

public final class SmsAlertHelper {

    // A part at this quantity or lower counts as low stock. 0 is out of stock.
    public static final int LOW_STOCK_THRESHOLD = 2;

    // Tag for Logcat so the SMS lines are easy to find
    private static final String TAG = "InventorySms";

    // SharedPreferences file and keys for the SMS settings
    private static final String PREFS_NAME = "sms_settings";
    private static final String KEY_ALERTS_ON = "alerts_on";
    private static final String KEY_PHONE_NUMBER = "phone_number";

    // Only static methods here, so nobody needs to make one of these
    private SmsAlertHelper() {
    }

    // True when a quantity is at or below the low stock line
    public static boolean isLowStock(int quantity) {
        return quantity <= LOW_STOCK_THRESHOLD;
    }

    // Checks if the user has given the app SEND_SMS permission
    public static boolean hasSmsPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // Saves whether alerts are on and which number to text
    public static void saveSettings(Context context, boolean alertsOn, String phoneNumber) {
        getPrefs(context).edit()
                .putBoolean(KEY_ALERTS_ON, alertsOn)
                .putString(KEY_PHONE_NUMBER, phoneNumber)
                .apply();
    }

    // True only if the user turned alerts on AND the permission is still granted.
    // The permission can be taken away in Settings, so it gets checked every time.
    public static boolean alertsReady(Context context) {
        return getPrefs(context).getBoolean(KEY_ALERTS_ON, false)
                && !getPhoneNumber(context).isEmpty()
                && hasSmsPermission(context);
    }

    // Returns the saved phone number, or an empty string if none is saved
    public static String getPhoneNumber(Context context) {
        return getPrefs(context).getString(KEY_PHONE_NUMBER, "");
    }

    // Sends a low stock text for this part if alerts are ready.
    // Returns true if the text was handed off to the phone to send.
    public static boolean sendLowStockAlert(Context context, InventoryItem item) {
        // No permission, alerts off, or no number means no text. The app just keeps going.
        if (!alertsReady(context)) {
            Log.i(TAG, "Alert skipped for " + item.getName() + ", SMS alerts are off");
            return false;
        }

        // Out of stock gets its own message so it stands out
        String message;
        if (item.getQuantity() == 0) {
            message = context.getString(R.string.sms_out_of_stock_message,
                    item.getName(), item.getPartNumber(), item.getLocation());
        } else {
            message = context.getString(R.string.sms_low_stock_message,
                    item.getName(), item.getPartNumber(), item.getQuantity());
        }

        try {
            // Newer way to get SmsManager (API 31 and up). minSdk is 34 so this always works.
            SmsManager smsManager = context.getSystemService(SmsManager.class);
            if (smsManager == null) {
                Log.e(TAG, "This device has no SmsManager");
                return false;
            }
            smsManager.sendTextMessage(getPhoneNumber(context), null, message, null, null);
            Log.i(TAG, "Sent alert: " + message);
            return true;
        } catch (SecurityException | IllegalArgumentException e) {
            // Catch it so a bad number or a lost permission never crashes the app
            Log.e(TAG, "Could not send the alert", e);
            return false;
        }
    }

    // Opens the SharedPreferences file for the SMS settings
    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}

/*
 * SmsPermissionActivity.java
 * The SMS Alerts screen. The user types the phone number for alerts and
 * taps Allow to get the Android SEND_SMS permission prompt, or Not Now to
 * skip it. The choice and number are saved, and the app works either way.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import android.Manifest;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

public class SmsPermissionActivity extends AppCompatActivity {

    // Screen views
    private EditText phoneNumberText;
    private Button buttonAllowSms;
    private TextView textSmsStatus;

    // Shows the Android permission prompt and gets back the user's answer
    private final ActivityResultLauncher<String> smsPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    turnAlertsOn();
                } else {
                    // Denied. Save alerts as off and keep the app working without SMS.
                    SmsAlertHelper.saveSettings(this, false, getPhoneNumber());
                    showStatus(getString(R.string.sms_status_denied), R.color.out_of_stock_red);
                }
            });

    // Sets up the screen and shows the current SMS status
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sms_permission);

        // Pads the screen so nothing hides under the status bar or nav bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // The back arrow on the toolbar goes back to the grid
        MaterialToolbar toolbar = findViewById(R.id.toolbarSms);
        toolbar.setNavigationOnClickListener(v -> finish());

        phoneNumberText = findViewById(R.id.phoneNumberText);
        buttonAllowSms = findViewById(R.id.buttonAllowSms);
        Button buttonNotNow = findViewById(R.id.buttonNotNow);
        textSmsStatus = findViewById(R.id.textSmsStatus);

        // Fill in the number from last time, if there is one
        phoneNumberText.setText(SmsAlertHelper.getPhoneNumber(this));

        // Allow stays off until a phone number is typed in
        phoneNumberText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                buttonAllowSms.setEnabled(!getPhoneNumber().isEmpty());
            }
        });
        buttonAllowSms.setEnabled(!getPhoneNumber().isEmpty());

        buttonAllowSms.setOnClickListener(v -> {
            if (SmsAlertHelper.hasSmsPermission(this)) {
                // Already allowed, so just save the number
                turnAlertsOn();
            } else {
                smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
            }
        });

        // Not Now turns alerts off. Nothing else in the app changes.
        buttonNotNow.setOnClickListener(v -> {
            SmsAlertHelper.saveSettings(this, false, getPhoneNumber());
            showStatus(getString(R.string.sms_status_off), R.color.out_of_stock_red);
        });

        showCurrentStatus();
    }

    // Saves alerts as on with the typed number and shows the green status
    private void turnAlertsOn() {
        SmsAlertHelper.saveSettings(this, true, getPhoneNumber());
        showStatus(getString(R.string.sms_status_granted, getPhoneNumber()), R.color.status_green);
    }

    // Shows the status that matches what is saved and the real permission
    private void showCurrentStatus() {
        if (SmsAlertHelper.alertsReady(this)) {
            showStatus(getString(R.string.sms_status_granted, getPhoneNumber()), R.color.status_green);
        } else {
            showStatus(getString(R.string.sms_status_unknown), R.color.text_gray);
        }
    }

    // Puts a status message on the screen in the given color
    private void showStatus(String message, int colorId) {
        textSmsStatus.setText(message);
        textSmsStatus.setTextColor(ContextCompat.getColor(this, colorId));
    }

    // Phone number from the box with spaces trimmed off
    private String getPhoneNumber() {
        return phoneNumberText.getText().toString().trim();
    }
}

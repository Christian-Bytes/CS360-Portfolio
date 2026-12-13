/*
 * LoginActivity.java
 * First screen of the app. The user types a username and password, then
 * taps Login to check them against the users table, or Create Account to
 * save a new login. Both buttons stay off until both boxes are filled in.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    // Key used to pass the username to the inventory screen
    public static final String EXTRA_USERNAME = "com.example.christiandrewinventoryapp.USERNAME";

    // Screen views
    private EditText usernameText;
    private EditText passwordText;
    private Button buttonLogin;
    private Button buttonCreateAccount;
    private TextView textLoginMessage;

    // Database with the users table
    private InventoryDatabase database;

    // Sets up the screen, the database, and the button listeners
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Pads the screen so nothing hides under the status bar or nav bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = new InventoryDatabase(this);

        usernameText = findViewById(R.id.usernameText);
        passwordText = findViewById(R.id.passwordText);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);
        textLoginMessage = findViewById(R.id.textLoginMessage);

        // Watches both boxes and turns the buttons on only when both have text
        TextWatcher fieldWatcher = new TextWatcher() {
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
                updateButtons();
            }
        };
        usernameText.addTextChangedListener(fieldWatcher);
        passwordText.addTextChangedListener(fieldWatcher);
        updateButtons();

        buttonLogin.setOnClickListener(v -> attemptLogin());
        buttonCreateAccount.setOnClickListener(v -> createAccount());
    }

    // Closes the database when the screen goes away
    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    // Turns Login and Create Account on only when both boxes are filled in
    private void updateButtons() {
        boolean filledIn = !getUsername().isEmpty() && !getPassword().isEmpty();
        buttonLogin.setEnabled(filledIn);
        buttonCreateAccount.setEnabled(filledIn);
    }

    // Checks the username and password against the users table
    private void attemptLogin() {
        String username = getUsername();
        String password = getPassword();

        if (!database.userExists(username)) {
            showMessage(getString(R.string.login_no_account, username), true);
        } else if (!database.checkLogin(username, password)) {
            showMessage(getString(R.string.login_wrong_password), true);
            passwordText.setText("");
        } else {
            // Login worked. Go to the grid and close this screen so Back
            // does not come back to the login.
            Intent intent = new Intent(LoginActivity.this, InventoryActivity.class);
            intent.putExtra(EXTRA_USERNAME, username);
            startActivity(intent);
            finish();
        }
    }

    // Saves a new username and password if the username is not taken yet
    private void createAccount() {
        String username = getUsername();
        String password = getPassword();

        if (database.userExists(username)) {
            showMessage(getString(R.string.login_user_exists, username), true);
        } else if (database.addUser(username, password)) {
            showMessage(getString(R.string.login_account_created, username), false);
        } else {
            showMessage(getString(R.string.login_create_failed), true);
        }
    }

    // Shows a message under the password box. Errors are red, good news is green.
    private void showMessage(String message, boolean isError) {
        int color = isError ? R.color.out_of_stock_red : R.color.status_green;
        textLoginMessage.setTextColor(ContextCompat.getColor(this, color));
        textLoginMessage.setText(message);
        textLoginMessage.setVisibility(View.VISIBLE);
    }

    // Username with spaces trimmed off the ends
    private String getUsername() {
        return usernameText.getText().toString().trim();
    }

    // Password exactly as typed
    private String getPassword() {
        return passwordText.getText().toString();
    }
}

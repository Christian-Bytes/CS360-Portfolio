/*
 * AddItemActivity.java
 * Screen for adding a new part. Save stays off until the name, part
 * number, quantity, and location are all filled in, then it writes the
 * part to the items table and goes back to the grid.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

public class AddItemActivity extends AppCompatActivity {

    // Form fields
    private EditText partNameText;
    private EditText partNumberText;
    private EditText quantityText;
    private EditText locationText;
    private Button buttonSave;

    // Database with the items table
    private InventoryDatabase database;

    // Sets up the form, the TextWatcher, and the Save button
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_item);

        // Pads the screen so nothing hides under the status bar or nav bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = new InventoryDatabase(this);

        // The back arrow on the toolbar goes back to the grid without saving
        MaterialToolbar toolbar = findViewById(R.id.toolbarAddItem);
        toolbar.setNavigationOnClickListener(v -> finish());

        partNameText = findViewById(R.id.partNameText);
        partNumberText = findViewById(R.id.partNumberText);
        quantityText = findViewById(R.id.quantityText);
        locationText = findViewById(R.id.locationText);
        buttonSave = findViewById(R.id.buttonSave);

        // Re-checks the form every time any field changes
        TextWatcher formWatcher = new TextWatcher() {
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
                buttonSave.setEnabled(isFormValid());
            }
        };
        partNameText.addTextChangedListener(formWatcher);
        partNumberText.addTextChangedListener(formWatcher);
        quantityText.addTextChangedListener(formWatcher);
        locationText.addTextChangedListener(formWatcher);
        buttonSave.setEnabled(false);

        buttonSave.setOnClickListener(v -> saveItem());
    }

    // Closes the database when the screen goes away
    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    // The form is good when every field has text and the quantity is a real number
    private boolean isFormValid() {
        return !textOf(partNameText).isEmpty()
                && !textOf(partNumberText).isEmpty()
                && !textOf(locationText).isEmpty()
                && readQuantity() >= 0;
    }

    // Create: adds the new part to the items table and goes back to the grid
    private void saveItem() {
        if (!isFormValid()) {
            return;
        }

        long newId = database.addItem(textOf(partNameText), textOf(partNumberText),
                textOf(locationText), readQuantity());

        if (newId == -1) {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, getString(R.string.item_added, textOf(partNameText)),
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    // Turns the quantity box into a number. Gives -1 if it is blank or too big.
    private int readQuantity() {
        try {
            return Integer.parseInt(textOf(quantityText));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Text from a box with the extra spaces trimmed off
    private String textOf(EditText field) {
        return field.getText().toString().trim();
    }
}

/*
 * InventoryActivity.java
 * The main inventory screen. It reads every part from the database and
 * shows them in a RecyclerView grid. The -/+ buttons update the quantity in
 * the database right away, Delete removes a part after a confirm box, and a
 * low stock text goes out when a part drops to 2 or less (if SMS is on).
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.ItemActionListener {

    // One part per grid row so every column lines up under the header
    private static final int GRID_SPAN_COUNT = 1;

    // Screen views
    private RecyclerView recyclerInventory;
    private TextView textEmptyInventory;
    private TextView textSmsSummary;

    // Database with the items table
    private InventoryDatabase database;

    // Adapter that fills the grid
    private InventoryAdapter adapter;

    // Sets up the screen, the grid, and the bottom buttons
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inventory);

        // Pads the screen so nothing hides under the status bar or nav bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = new InventoryDatabase(this);

        // Shows who is signed in under the toolbar title
        String username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        if (username != null) {
            MaterialToolbar toolbar = findViewById(R.id.toolbarInventory);
            toolbar.setSubtitle(getString(R.string.signed_in_as, username));
        }

        recyclerInventory = findViewById(R.id.recyclerInventory);
        textEmptyInventory = findViewById(R.id.textEmptyInventory);
        textSmsSummary = findViewById(R.id.textSmsSummary);
        recyclerInventory.setLayoutManager(new GridLayoutManager(this, GRID_SPAN_COUNT));

        Button buttonAddItem = findViewById(R.id.buttonAddItem);
        Button buttonSmsAlerts = findViewById(R.id.buttonSmsAlerts);

        buttonAddItem.setOnClickListener(v ->
                startActivity(new Intent(InventoryActivity.this, AddItemActivity.class)));
        buttonSmsAlerts.setOnClickListener(v ->
                startActivity(new Intent(InventoryActivity.this, SmsPermissionActivity.class)));
    }

    // Reloads the grid every time this screen comes back, like after Add Item
    @Override
    protected void onResume() {
        super.onResume();
        loadInventory();
        updateSmsSummary();
    }

    // Closes the database when the screen goes away
    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    // Read: gets all parts from the database and puts them in the grid
    private void loadInventory() {
        List<InventoryItem> items = database.getAllItems();
        adapter = new InventoryAdapter(items, this);
        recyclerInventory.setAdapter(adapter);
        updateEmptyMessage();
    }

    // Shows the "no parts yet" message when the grid is empty
    private void updateEmptyMessage() {
        boolean isEmpty = adapter.getItemCount() == 0;
        textEmptyInventory.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerInventory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    // Shows if text alerts are on or off above the grid
    private void updateSmsSummary() {
        if (SmsAlertHelper.alertsReady(this)) {
            textSmsSummary.setText(getString(R.string.sms_summary_on, SmsAlertHelper.getPhoneNumber(this)));
        } else {
            textSmsSummary.setText(R.string.sms_summary_off);
        }
    }

    // Update: + adds one and saves it right away
    @Override
    public void onIncrease(InventoryItem item, int position) {
        saveQuantity(item, position, item.getQuantity() + 1);
    }

    // Update: - takes one away, saves it, and sends a text if it is now low
    @Override
    public void onDecrease(InventoryItem item, int position) {
        if (item.getQuantity() == 0) {
            return;
        }
        if (saveQuantity(item, position, item.getQuantity() - 1)
                && SmsAlertHelper.isLowStock(item.getQuantity())) {
            // Only tries to text if alerts are on. Otherwise the grid label is enough.
            if (SmsAlertHelper.sendLowStockAlert(this, item)) {
                Toast.makeText(this, getString(R.string.sms_alert_sent, item.getName()),
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Saves the new quantity to the database, then redraws just that row.
    // Returns true if the database saved it.
    private boolean saveQuantity(InventoryItem item, int position, int newQuantity) {
        if (database.updateQuantity(item.getId(), newQuantity)) {
            item.setQuantity(newQuantity);
            adapter.notifyItemChanged(position);
            return true;
        }
        Toast.makeText(this, R.string.update_failed, Toast.LENGTH_SHORT).show();
        return false;
    }

    // Delete: asks first so a part isn't removed by a stray tap
    @Override
    public void onDelete(InventoryItem item, int position) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(getString(R.string.delete_confirm_message, item.getName(), item.getPartNumber()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (database.deleteItem(item.getId())) {
                        adapter.removeItem(position);
                        updateEmptyMessage();
                        Toast.makeText(this, getString(R.string.item_deleted, item.getName()),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

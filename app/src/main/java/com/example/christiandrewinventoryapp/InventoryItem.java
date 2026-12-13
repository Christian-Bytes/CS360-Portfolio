/*
 * InventoryItem.java
 * Holds one auto part from the items table: its id, name, part number,
 * location, and quantity. The grid uses a list of these.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

public class InventoryItem {

    // Row id from the database, used to update or delete the right part
    private final long id;

    // Part name, like Alternator
    private final String name;

    // Part number, like ALT-100
    private final String partNumber;

    // Where the part sits in the shop, like Aisle 3, Bin 2
    private final String location;

    // How many are on the shelf. Not final because +/- changes it.
    private int quantity;

    // Builds an item with everything from one database row
    public InventoryItem(long id, String name, String partNumber, String location, int quantity) {
        this.id = id;
        this.name = name;
        this.partNumber = partNumber;
        this.location = location;
        this.quantity = quantity;
    }

    // Returns the row id
    public long getId() {
        return id;
    }

    // Returns the part name
    public String getName() {
        return name;
    }

    // Returns the part number
    public String getPartNumber() {
        return partNumber;
    }

    // Returns the shelf location
    public String getLocation() {
        return location;
    }

    // Returns the current quantity
    public int getQuantity() {
        return quantity;
    }

    // Changes the quantity after +/- is tapped
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}

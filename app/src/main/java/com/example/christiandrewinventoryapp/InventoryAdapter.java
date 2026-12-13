/*
 * InventoryAdapter.java
 * Connects the list of parts to the RecyclerView grid. Each part gets a row
 * with its name, part number, location, and quantity, plus Delete and -/+
 * buttons. The buttons tell InventoryActivity what was tapped.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ItemViewHolder> {

    // What the activity does when a row button is tapped
    public interface ItemActionListener {
        // Called when + is tapped
        void onIncrease(InventoryItem item, int position);

        // Called when - is tapped
        void onDecrease(InventoryItem item, int position);

        // Called when Delete is tapped
        void onDelete(InventoryItem item, int position);
    }

    // The parts shown in the grid
    private final List<InventoryItem> items;

    // The activity that handles the button taps
    private final ItemActionListener listener;

    // Takes the list of parts and who to tell about button taps
    public InventoryAdapter(List<InventoryItem> items, ItemActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    // Builds a new row view from item_inventory_row.xml
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View rowView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory_row, parent, false);
        return new ItemViewHolder(rowView);
    }

    // Fills one row with the part at this position
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        InventoryItem item = items.get(position);
        Context context = holder.itemView.getContext();

        holder.textName.setText(item.getName());
        holder.textPartNumber.setText(item.getPartNumber());
        holder.textLocation.setText(item.getLocation());
        holder.textQuantity.setText(String.valueOf(item.getQuantity()));

        // Every other row is light blue so the rows are easier to follow
        int rowColor = (position % 2 == 0) ? R.color.row_white : R.color.row_light;
        holder.itemView.setBackgroundColor(ContextCompat.getColor(context, rowColor));

        // Out of stock and low stock get an icon and words, not just a color
        if (item.getQuantity() == 0) {
            holder.textStockStatus.setText(R.string.out_of_stock);
            holder.textStockStatus.setVisibility(View.VISIBLE);
            holder.imageStockWarning.setVisibility(View.VISIBLE);
        } else if (SmsAlertHelper.isLowStock(item.getQuantity())) {
            holder.textStockStatus.setText(R.string.low_stock);
            holder.textStockStatus.setVisibility(View.VISIBLE);
            holder.imageStockWarning.setVisibility(View.VISIBLE);
        } else {
            holder.textStockStatus.setVisibility(View.GONE);
            holder.imageStockWarning.setVisibility(View.GONE);
        }

        // Minus is grayed out at 0 so the count can't go negative
        holder.buttonMinus.setEnabled(item.getQuantity() > 0);

        // Screen readers say which part each button is for
        holder.buttonMinus.setContentDescription(
                context.getString(R.string.decrease_description, item.getName()));
        holder.buttonPlus.setContentDescription(
                context.getString(R.string.increase_description, item.getName()));
        holder.buttonDelete.setContentDescription(
                context.getString(R.string.delete_description, item.getName()));

        // getBindingAdapterPosition() gives the row's current spot, which can
        // change after a delete, so it is read when the button is tapped
        holder.buttonPlus.setOnClickListener(v -> {
            int spot = holder.getBindingAdapterPosition();
            if (spot != RecyclerView.NO_POSITION) {
                listener.onIncrease(items.get(spot), spot);
            }
        });

        holder.buttonMinus.setOnClickListener(v -> {
            int spot = holder.getBindingAdapterPosition();
            if (spot != RecyclerView.NO_POSITION) {
                listener.onDecrease(items.get(spot), spot);
            }
        });

        holder.buttonDelete.setOnClickListener(v -> {
            int spot = holder.getBindingAdapterPosition();
            if (spot != RecyclerView.NO_POSITION) {
                listener.onDelete(items.get(spot), spot);
            }
        });
    }

    // Tells the grid how many rows there are
    @Override
    public int getItemCount() {
        return items.size();
    }

    // Takes a part out of the list after it is deleted from the database
    public void removeItem(int position) {
        items.remove(position);
        notifyItemRemoved(position);

        // The rows below move up, so redraw them to fix the row colors
        notifyItemRangeChanged(position, items.size() - position);
    }

    // Holds the views for one row so findViewById only runs once per row
    public static class ItemViewHolder extends RecyclerView.ViewHolder {

        // Grid cells
        private final TextView textName;
        private final TextView textPartNumber;
        private final TextView textLocation;
        private final TextView textQuantity;

        // Low stock icon and label
        private final ImageView imageStockWarning;
        private final TextView textStockStatus;

        // Row buttons
        private final Button buttonDelete;
        private final Button buttonMinus;
        private final Button buttonPlus;

        // Finds every view in the row
        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textItemName);
            textPartNumber = itemView.findViewById(R.id.textItemPartNumber);
            textLocation = itemView.findViewById(R.id.textItemLocation);
            textQuantity = itemView.findViewById(R.id.textItemQuantity);
            imageStockWarning = itemView.findViewById(R.id.imageStockWarning);
            textStockStatus = itemView.findViewById(R.id.textStockStatus);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteItem);
            buttonMinus = itemView.findViewById(R.id.buttonMinus);
            buttonPlus = itemView.findViewById(R.id.buttonPlus);
        }
    }
}

package com.example.applicationmealmate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GroceryAdapter extends RecyclerView.Adapter<GroceryAdapter.GroceryViewHolder> {

    private List<String> groceryList;
    private List<String> purchasedItems;
    private List<String> deletedItems;
    public GroceryAdapter(List<String> groceryList) {
        this.groceryList = groceryList;
        this.purchasedItems = new ArrayList<>();
        this.deletedItems = new ArrayList<>();
    }

    @NonNull
    @Override
    public GroceryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grocery_ingredient, parent, false); // Updated to the new layout
        return new GroceryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroceryViewHolder holder, int position) {
        String ingredient = groceryList.get(position);
        holder.groceryItemTextView.setText(ingredient);

        // Handle the purchased checkbox state
        holder.purchasedCheckbox.setOnCheckedChangeListener(null);
        holder.purchasedCheckbox.setChecked(purchasedItems.contains(ingredient));

        holder.purchasedCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!purchasedItems.contains(ingredient)) {
                    purchasedItems.add(ingredient);
                }
            } else {
                purchasedItems.remove(ingredient);
            }
        });
        // Handle delete button click
        holder.deleteButton.setOnClickListener(v -> {
            deletedItems.add(ingredient);
            groceryList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, groceryList.size());
        });
    }

    @Override
    public int getItemCount() {
        return groceryList.size();
    }

    public List<String> getFilteredGroceryList() {
        List<String> filteredList = new ArrayList<>(groceryList);
        filteredList.removeAll(deletedItems);
        filteredList.removeAll(purchasedItems);
        return filteredList;
    }

    public static class GroceryViewHolder extends RecyclerView.ViewHolder {
        TextView groceryItemTextView;
        CheckBox purchasedCheckbox;
        ImageButton deleteButton;
        public GroceryViewHolder(@NonNull View itemView) {
            super(itemView);
            groceryItemTextView = itemView.findViewById(R.id.groceryItemTextView);
            purchasedCheckbox = itemView.findViewById(R.id.purchasedCheckbox);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}

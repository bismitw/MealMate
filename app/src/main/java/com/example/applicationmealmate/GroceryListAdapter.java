package com.example.applicationmealmate;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GroceryListAdapter extends RecyclerView.Adapter<GroceryListAdapter.GroceryListViewHolder> {

    private Map<String, List<String>> allMealsGroceryMap;
    private Context context;

    public GroceryListAdapter(Map<String, List<String>> allMealsGroceryMap) {
        this.allMealsGroceryMap = allMealsGroceryMap;
    }

    @NonNull
    @Override
    public GroceryListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item_grocery_meal layout for multiple saved meal grocery lists
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grocery_meal, parent, false);
        context = parent.getContext();
        return new GroceryListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroceryListViewHolder holder, int position) {
        List<String> mealNames = new ArrayList<>(allMealsGroceryMap.keySet());
        String mealName = mealNames.get(position);
        List<String> groceryItems = allMealsGroceryMap.get(mealName);

        holder.mealNameTextView.setText(mealName);

        // Setting up the inner RecyclerView for the meal's grocery items
        GroceryAdapter groceryAdapter = new GroceryAdapter(groceryItems);
        holder.mealGroceryRecyclerView.setLayoutManager(new LinearLayoutManager(context));
        holder.mealGroceryRecyclerView.setAdapter(groceryAdapter);

        // Share button click listener for sharing the specific meal's grocery list
        holder.mealShareButton.setOnClickListener(v -> {
            StringBuilder listString = new StringBuilder("Grocery List for " + mealName + ":\n");
            for (String item : groceryItems) {
                listString.append("- ").append(item).append("\n");
            }

            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, listString.toString());
            sendIntent.setType("text/plain");

            Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
            context.startActivity(shareIntent);
        });
    }

    @Override
    public int getItemCount() {
        return allMealsGroceryMap.size();
    }

    public static class GroceryListViewHolder extends RecyclerView.ViewHolder {
        TextView mealNameTextView;
        RecyclerView mealGroceryRecyclerView;
        Button mealShareButton;

        public GroceryListViewHolder(@NonNull View itemView) {
            super(itemView);
            mealNameTextView = itemView.findViewById(R.id.mealNameTextView);
            mealGroceryRecyclerView = itemView.findViewById(R.id.mealGroceryRecyclerView);
            mealShareButton = itemView.findViewById(R.id.mealShareButton);
        }
    }
}

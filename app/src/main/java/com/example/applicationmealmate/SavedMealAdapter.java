package com.example.applicationmealmate;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;
import java.util.List;

public class SavedMealAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_MEAL = 1;
    private final Context context;
    private final List<Object> itemList;

    public SavedMealAdapter(Context context, List<Object> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    @Override
    public int getItemViewType(int position) {
        return itemList.get(position) instanceof String ? TYPE_HEADER : TYPE_MEAL;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.header_item, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.meal_saved, parent, false);
            return new MealViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            String day = (String) itemList.get(position);
            ((HeaderViewHolder) holder).headerTextView.setText(day);
            Log.d("SavedMealAdapter", "Binding header: " + day);
        } else if (holder instanceof MealViewHolder) {
            Meal meal = (Meal) itemList.get(position);
            MealViewHolder mealHolder = (MealViewHolder) holder;

            mealHolder.mealName.setText(meal.getName());
            Log.d("SavedMealAdapter", "Binding meal: " + meal.getName() + " under " + meal.getSelectedDay());

            // Load image with placeholder
            Glide.with(context)
                    .load(meal.getImageUrl())
                    .apply(new RequestOptions().placeholder(R.drawable.placeholder_image).error(R.drawable.placeholder_image))
                    .into(mealHolder.mealImage);

            // Handle "Details" button click
            mealHolder.detailsButton.setOnClickListener(v -> {
                Intent intent = new Intent(context, MealDetailActivity.class);
                intent.putExtra("meal_name", meal.getName());
                intent.putExtra("meal_ingredients", meal.getIngredients());
                intent.putExtra("meal_recipe", meal.getRecipe());
                intent.putExtra("meal_image", meal.getImageUrl());
                intent.putExtra("is_saved_meal", true); // To hide "Save" button in MealDetailActivity
                context.startActivity(intent);
            });

// Handle "Grocery" button click
            mealHolder.groceryButton.setOnClickListener(v -> {
                Intent intent = new Intent(context, GroceryActivity.class);
                intent.putExtra("meal_name", meal.getName());

                // Split the ingredients string into an ArrayList
                String ingredientsString = meal.getIngredients();
                ArrayList<String> ingredients = new ArrayList<>();

                if (ingredientsString != null && !ingredientsString.isEmpty()) {
                    // Split ingredients by commas and trim any extra spaces
                    String[] ingredientArray = ingredientsString.split(",");
                    for (String ingredient : ingredientArray) {
                        ingredients.add(ingredient.trim());
                    }

                    Log.d("SavedMealAdapter", "Passing ingredients: " + ingredients);
                    intent.putStringArrayListExtra("meal_ingredients", ingredients);
                } else {
                    Log.e("SavedMealAdapter", "Ingredients list is empty or null");
                }

                intent.putExtra("is_single_meal", true); // Indicates single meal grocery list
                context.startActivity(intent);
            });

            // Handle Delete button click
            ((MealViewHolder) holder).deleteButton.setOnClickListener(v -> {
                String day = meal.getSelectedDay(); // Get the day from the meal object
                String mealId = meal.getId();     // Get the unique meal ID
                Log.d("SavedMealAdapter", "Delete button clicked for meal: " + meal.getName() + " with ID: " + mealId);
                ((SavedActivity) context).showDeleteConfirmationDialog(day, mealId);
            });
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // ViewHolder for Header (Weekday)
    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView headerTextView;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            headerTextView = itemView.findViewById(R.id.headerTextView);
        }
    }

    // ViewHolder for Meal
    public static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView mealName;
        ImageView mealImage;
        Button detailsButton;
        Button groceryButton;
        ImageButton deleteButton;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            mealName = itemView.findViewById(R.id.meal_name);
            mealImage = itemView.findViewById(R.id.meal_image);
            detailsButton = itemView.findViewById(R.id.details_button);
            groceryButton = itemView.findViewById(R.id.grocery_button); // Make sure meal_saved.xml has a button with this ID
            deleteButton = itemView.findViewById(R.id.delete_button); // Properly initialize deleteButton
        }
    }
}

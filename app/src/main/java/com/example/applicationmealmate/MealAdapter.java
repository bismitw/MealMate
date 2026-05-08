package com.example.applicationmealmate;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // For loading images
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private Context context;
    private List<Meal> mealList; // List of Meal objects to display

    private DatabaseReference mealsRef; // Firebase reference

    // Constructor to pass context and the meal list
    public MealAdapter(Context context, List<Meal> mealList) {
        this.context = context;
        this.mealList = mealList;
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for each meal item
        View itemView = LayoutInflater.from(context).inflate(R.layout.meal_item, parent, false);
        return new MealViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        // Get the current meal
        Meal meal = mealList.get(position);

        // Set data to the views
        holder.mealNameTextView.setText(meal.getName());
        Glide.with(context).load(meal.getImageUrl()).into(holder.mealImageView); // Load image with Glide

        // Set a click listener on the "Details" button to navigate to MealDetailActivity
        holder.detailsButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, MealDetailActivity.class);
            intent.putExtra("meal_name", meal.getName());
            intent.putExtra("meal_ingredients", meal.getIngredients());
            intent.putExtra("meal_recipe", meal.getRecipe());
            intent.putExtra("meal_image", meal.getImageUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return mealList.size();
    }

    // ViewHolder to hold references to views
    public static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView mealNameTextView;
        ImageView mealImageView;
        Button detailsButton;

        public MealViewHolder(View itemView) {
            super(itemView);
            mealNameTextView = itemView.findViewById(R.id.meal_name);
            mealImageView = itemView.findViewById(R.id.meal_image);
            detailsButton = itemView.findViewById(R.id.details_button);
        }
    }
}
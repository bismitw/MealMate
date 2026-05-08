package com.example.applicationmealmate;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MealDetailActivity extends AppCompatActivity {

    private TextView mealNameTextView, ingredientsTextView, recipeTextView;
    private ImageView mealImageView;
    private Button saveMealButton;
    private String selectedDay = ""; // Stores the selected day
    private boolean isSavedMeal; // Flag to check if this is a saved meal

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_detail);

        // Initialize UI elements
        mealNameTextView = findViewById(R.id.meal_name_detail);
        mealImageView = findViewById(R.id.meal_image_detail);
        ingredientsTextView = findViewById(R.id.ingredients_text);
        recipeTextView = findViewById(R.id.recipe_text);
        saveMealButton = findViewById(R.id.save_meal_button);

        // Retrieve data from Intent
        Intent intent = getIntent();
        String[] ingredientsArray = intent.getStringArrayExtra("meal_ingredients");
        String mealName = intent.getStringExtra("meal_name");
        String mealIngredients = intent.getStringExtra("meal_ingredients");
        String mealRecipe = intent.getStringExtra("meal_recipe");
        String mealImageUrl = intent.getStringExtra("meal_image");
        isSavedMeal = intent.getBooleanExtra("is_saved_meal", false); // Get whether it's a saved meal

        // Set meal name
        mealNameTextView.setText(mealName != null ? mealName : "Unknown Meal");

        // Format and set ingredients
        if (mealIngredients != null) {
            String[] ingredientsList = mealIngredients.split(",");
            StringBuilder ingredientsFormatted = new StringBuilder();
            for (String ingredient : ingredientsList) {
                ingredientsFormatted.append("\u2022 ").append(ingredient.trim()).append("\n");
            }
            ingredientsTextView.setText(ingredientsFormatted.toString());
        } else {
            ingredientsTextView.setText("No ingredients available.");
        }

        // Format and set recipe
        if (mealRecipe != null) {
            String[] recipeList = mealRecipe.split("\\.");
            StringBuilder recipeFormatted = new StringBuilder();
            for (String recipeStep : recipeList) {
                recipeFormatted.append("\u2022 ").append(recipeStep.trim()).append("\n");
            }
            recipeTextView.setText(recipeFormatted.toString());
        } else {
            recipeTextView.setText("No instructions provided.");
        }

        // Load image using Glide
        Glide.with(this)
                .load(mealImageUrl)
                .apply(new RequestOptions().placeholder(R.drawable.placeholder_image).error(R.drawable.placeholder_image))
                .into(mealImageView);

        // Hide Save button if this meal is already saved
        if (isSavedMeal) {
            saveMealButton.setVisibility(View.GONE);
        } else {
            saveMealButton.setOnClickListener(v -> showDaySelectionDialog(mealName, mealIngredients, mealRecipe, mealImageUrl));
        }
    }

    // Method to Show the Popup Dialog for Selecting a Day
    private void showDaySelectionDialog(String mealName, String mealIngredients, String mealRecipe, String mealImageUrl) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_select_day, null);
        builder.setView(dialogView);

        Spinner daySpinner = dialogView.findViewById(R.id.spinner_days);
        Button cancelButton = dialogView.findViewById(R.id.btn_cancel);
        Button saveButton = dialogView.findViewById(R.id.btn_save);

        // Populate Spinner with days of the week
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        daySpinner.setAdapter(adapter);

        // Listen for selection
        daySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDay = days[position]; // Store the selected day
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedDay = "";
            }
        });

        // Create the AlertDialog
        AlertDialog dialog = builder.create();

        // Handle the Save Button Click
        saveButton.setOnClickListener(v -> {
            if (!selectedDay.isEmpty()) {
                saveMealToDatabase(mealName, selectedDay, mealImageUrl, mealIngredients, mealRecipe);
                dialog.dismiss();
            } else {
                Toast.makeText(MealDetailActivity.this, "Please select a day!", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle the Cancel Button Click
        cancelButton.setOnClickListener(v -> dialog.dismiss());

        // Show the Dialog
        dialog.show();
    }

    // Method to Save Meal in Firebase under the Correct Day
    private void saveMealToDatabase(String mealName, String selectedDay, String mealImageUrl, String mealIngredients, String mealRecipe) {
        // Get the current username from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
        String username = sharedPreferences.getString("username", null);

        if (username == null) {
            Toast.makeText(this, "User is not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reference to Firebase Database
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference userMealsRef = database.getReference("users").child(username).child("savedmeals").child(selectedDay);

        // Generate a unique ID for the meal
        String mealId = userMealsRef.push().getKey();
        Log.d("MealDetailActivity", "Generated meal ID: " + mealId);

        // Create a Meal object
        Meal meal = new Meal( mealId, mealName, mealImageUrl, mealIngredients, mealRecipe, selectedDay);
        Log.d("MealDetailActivity", "Meal ID after creation: " + meal.getId());

        // Save the meal under the selected day
        if (mealId != null) {
            userMealsRef.child(mealId).setValue(meal)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Intent intent = new Intent(MealDetailActivity.this, SavedActivity.class);
                            startActivity(intent);
                            finish();
                            Toast.makeText(MealDetailActivity.this, "Meal saved for " + selectedDay, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MealDetailActivity.this, "Failed to save meal. Try again!", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}
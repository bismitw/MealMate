package com.example.applicationmealmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.UUID;

public class CreateMealActivity extends AppCompatActivity {

    private EditText mealName, mealIngredients, mealImageUrl, mealRecipe;
    private Button createMealButton;
    private DatabaseReference mDatabase;

    // Custom gesture detector instance
    private CustomGestureDetector customGestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_meal);

        // Initialize the gesture detector
        customGestureDetector = new CustomGestureDetector(this, CreateMealActivity.class);

        // Initialize views
        mealName = findViewById(R.id.mealName);
        mealIngredients = findViewById(R.id.mealIngredients);
        mealImageUrl = findViewById(R.id.mealImageUrl);
        mealRecipe = findViewById(R.id.mealRecipe);  // Make sure the recipe EditText is added in the XML layout
        createMealButton = findViewById(R.id.createMealButton);

        // Initialize Firebase Database reference
        mDatabase = FirebaseDatabase.getInstance().getReference("meals");

        // Set up Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_create);  // Set the current selected item
        setupBottomNavigation(bottomNavigationView);

        // Create button click listener
        createMealButton.setOnClickListener(v -> createMeal());
    }

    private void setupBottomNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_create) return true;  // Stay on the current page
            navigateTo(item.getItemId());
            return true;
        });
    }

    private void navigateTo(int itemId) {
        Intent intent = null;

        if (itemId == R.id.nav_home) {
            intent = new Intent(this, HomeActivity.class);
        } else if (itemId == R.id.nav_saved) {
            intent = new Intent(this, SavedActivity.class);
        } else if (itemId == R.id.nav_profile) {
            intent = new Intent(this, ProfileActivity.class);
        } else if (itemId == R.id.nav_items) {
            intent = new Intent(this, ItemsActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
            overridePendingTransition(0, 0);  // Remove animation for seamless navigation
            finish();
        } else {
            Toast.makeText(this, "Navigation error", Toast.LENGTH_SHORT).show();
        }
    }

    private void createMeal() {
        // Get the data from input fields
        String name = mealName.getText().toString().trim();
        String ingredients = mealIngredients.getText().toString().trim();
        String imageUrl = mealImageUrl.getText().toString().trim();
        String recipe = mealRecipe.getText().toString().trim();

        // Check if all fields are filled
        if (name.isEmpty() || ingredients.isEmpty() || imageUrl.isEmpty() || recipe.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a unique meal ID
        String mealId = UUID.randomUUID().toString();

        // Create a new Meal object
        Meal newMeal = new Meal(mealId, name, imageUrl, ingredients, recipe, null);  // null for selected day (not needed here)

        // Save meal to Firebase under "meals"
        mDatabase.child(mealId).setValue(newMeal)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(CreateMealActivity.this, "Meal created successfully!", Toast.LENGTH_SHORT).show();

                        // After meal is created successfully, navigate to ItemsActivity
                        Intent intent = new Intent(CreateMealActivity.this, ItemsActivity.class);
                        startActivity(intent);
                        finish();  // Close the current activity
                    } else {
                        Toast.makeText(CreateMealActivity.this, "Failed to create meal. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Handle touch events for gestures
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return customGestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }

    // Unregister the gesture detector on destroy
    @Override
    protected void onDestroy() {
        super.onDestroy();
        customGestureDetector.unregister();
    }
}

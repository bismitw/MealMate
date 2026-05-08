package com.example.applicationmealmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SavedActivity extends AppCompatActivity {

    private RecyclerView recyclerViewSavedMeals;
    private TextView emptyTextView;
    private SavedMealAdapter savedMealAdapter;
    private List<Object> groupedMealsList;
    private DatabaseReference databaseReference;
    private String username;

    private CustomGestureDetector customGestureDetector;
    private static final String[] WEEKDAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved);

        // Initialize Views
        recyclerViewSavedMeals = findViewById(R.id.recyclerViewSavedMeals);
        emptyTextView = findViewById(R.id.emptyTextView);
        recyclerViewSavedMeals.setLayoutManager(new LinearLayoutManager(this));
        groupedMealsList = new ArrayList<>();
        savedMealAdapter = new SavedMealAdapter(this, groupedMealsList);
        recyclerViewSavedMeals.setAdapter(savedMealAdapter);

        // Attach the gesture detector to the RecyclerView
        recyclerViewSavedMeals.setOnTouchListener((v, event) -> customGestureDetector.onTouchEvent(event));



        // Get username from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
        username = sharedPreferences.getString("username", null);

        if (username != null) {
            fetchSavedMeals(username);
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(SavedActivity.this, LoginActivity.class));
            finish();
        }

        // Setup Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_saved);
        setupBottomNavigation(bottomNavigationView);

        // Initialize CustomGestureDetector for swipe gestures
        customGestureDetector = new CustomGestureDetector(this, SavedActivity.class);
    }
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Forward touch events to CustomGestureDetector for swipe detection
        if (customGestureDetector != null) {
            return customGestureDetector.onTouchEvent(event);
        }
        return super.onTouchEvent(event);
    }


    private void fetchSavedMeals(String username) {
        databaseReference = FirebaseDatabase.getInstance().getReference("users")
                .child(username).child("savedmeals");

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupedMealsList.clear(); // Clear previous data
                Map<String, List<Meal>> dayMealMap = new HashMap<>();

                // Initialize all weekdays in map
                for (String day : WEEKDAYS) {
                    dayMealMap.put(day, new ArrayList<>());
                }

                // Retrieve meals from Firebase
                for (DataSnapshot daySnapshot : snapshot.getChildren()) {
                    String dayOfWeek = daySnapshot.getKey(); // e.g., "Monday", "Tuesday"
                    List<Meal> mealsForDay = new ArrayList<>();

                    Log.d("SavedActivity", "Checking meals for: " + dayOfWeek);

                    for (DataSnapshot mealSnapshot : daySnapshot.getChildren()) {
                        Meal meal = mealSnapshot.getValue(Meal.class);
                        if (meal != null) {
                            // Set the ID using the snapshot key
                            meal.setId(mealSnapshot.getKey());
                            meal.setSelectedDay(dayOfWeek); // Also set the day
                            Log.d("SavedActivity", "Meal found: " + meal.getName() + " (Day: " + dayOfWeek + ", ID: " + meal.getId() + ")");
                            mealsForDay.add(meal);
                        }
                    }

                    // Store meals under their respective day
                    if (dayMealMap.containsKey(dayOfWeek)) {
                        dayMealMap.get(dayOfWeek).addAll(mealsForDay);
                    }
                }

                // Populate RecyclerView with weekdays + meals
                for (String day : WEEKDAYS) {
                    if (!dayMealMap.get(day).isEmpty()) {
                        groupedMealsList.add(day); // Add header
                        groupedMealsList.addAll(dayMealMap.get(day)); // Add meals
                    }
                }

                // Toggle visibility based on data
                if (groupedMealsList.isEmpty()) {
                    emptyTextView.setVisibility(View.VISIBLE);
                    recyclerViewSavedMeals.setVisibility(View.GONE);
                } else {
                    emptyTextView.setVisibility(View.GONE);
                    recyclerViewSavedMeals.setVisibility(View.VISIBLE);
                }

                Log.d("SavedActivity", "Final Grouped List Size: " + groupedMealsList.size());
                savedMealAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("SavedActivity", "Failed to retrieve meals: " + error.getMessage());
                Toast.makeText(SavedActivity.this, "Failed to load saved meals", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void showDeleteConfirmationDialog(String day, String mealId) {
        // Inflate the custom layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_delete_confirmation, null);

        // Create the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog alertDialog = builder.create();

        // Set up button listeners
        dialogView.findViewById(R.id.btnYes).setOnClickListener(v -> {
            deleteSavedMeal(day, mealId);
            alertDialog.dismiss();
        });

        dialogView.findViewById(R.id.btnNo).setOnClickListener(v -> alertDialog.dismiss());

        // Show the dialog
        alertDialog.show();
    }

    public void deleteSavedMeal(String day, String mealId) {
        if (day == null || mealId == null) {
            Log.e("SavedActivity", "Day or meal ID is null!");
            return;
        }

        if (username == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("SavedActivity", "Deleting meal with ID: " + mealId);

        // Reference to the meal in the database
        DatabaseReference mealRef = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(username)
                .child("savedmeals")
                .child(day)
                .child(mealId);

        // Delete the meal from the database
        mealRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Log.d("SavedActivity", "Meal deleted successfully");
                Toast.makeText(this, "Meal deleted successfully", Toast.LENGTH_SHORT).show();

                // Remove the deleted meal from the groupedMealsList
                for (int i = 0; i < groupedMealsList.size(); i++) {
                    if (groupedMealsList.get(i) instanceof Meal) {
                        Meal meal = (Meal) groupedMealsList.get(i);
                        if (meal.getId().equals(mealId)) {
                            groupedMealsList.remove(i);

                            // Remove the day header if no more meals exist for that day
                            if (i > 0 && groupedMealsList.get(i - 1) instanceof String) {
                                // Check if the next item is also a header or the end of the list
                                if (i == groupedMealsList.size() || groupedMealsList.get(i) instanceof String) {
                                    groupedMealsList.remove(i - 1);
                                }
                            }

                            break;
                        }
                    }
                }

                // Update the RecyclerView
                savedMealAdapter.notifyDataSetChanged();

                // Check if the list is empty after deletion
                if (groupedMealsList.isEmpty()) {
                    emptyTextView.setVisibility(View.VISIBLE);
                    recyclerViewSavedMeals.setVisibility(View.GONE);
                }

            } else {
                Log.e("SavedActivity", "Failed to delete meal", task.getException());
                Toast.makeText(this, "Failed to delete meal", Toast.LENGTH_SHORT).show();
            }
        });
    }



    private void setupBottomNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_saved) return true;
            navigateTo(item.getItemId());
            return true;
        });
    }

    private void navigateTo(int itemId) {
        Intent intent = itemId == R.id.nav_home ? new Intent(this, HomeActivity.class)
                : itemId == R.id.nav_items ? new Intent(this, ItemsActivity.class)
                : itemId == R.id.nav_create ? new Intent(this, CreateMealActivity.class)
                : new Intent(this, ProfileActivity.class);
        startActivity(intent);
        overridePendingTransition(0, 0);
        finish();
    }
}
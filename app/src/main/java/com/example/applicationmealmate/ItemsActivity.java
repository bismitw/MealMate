package com.example.applicationmealmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ItemsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MealAdapter mealAdapter;
    private ArrayList<Meal> mealList;
    private DatabaseReference mealsRef;
    private CustomGestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        // Initialize gesture detector with the current activity (ItemsActivity)
        gestureDetector = new CustomGestureDetector(this, ItemsActivity.class);

        // Set up RecyclerView
        recyclerView = findViewById(R.id.recyclerViewMeals);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        mealList = new ArrayList<>();
        mealAdapter = new MealAdapter(this, mealList);
        recyclerView.setAdapter(mealAdapter);

        // Attach the gesture detector to the RecyclerView
        recyclerView.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        // Firebase reference for meals
        mealsRef = FirebaseDatabase.getInstance().getReference("meals");

        // Fetch meal data from Firebase
        mealsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                mealList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Meal meal = snapshot.getValue(Meal.class);
                    mealList.add(meal);
                }
                mealAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ItemsActivity.this, "Failed to load meals.", Toast.LENGTH_SHORT).show();
            }
        });

        // Set up Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_items);
        setupBottomNavigation(bottomNavigationView);
    }

    private void setupBottomNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_items) return true;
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
        } else if (itemId == R.id.nav_create) {
            intent = new Intent(this, CreateMealActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
            overridePendingTransition(0, 0);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        gestureDetector.unregister();  // Unregister the sensor listener to avoid memory leaks
    }
}

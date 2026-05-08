package com.example.applicationmealmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    private CustomGestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize gesture detector with the current activity (HomeActivity)
        gestureDetector = new CustomGestureDetector(this, HomeActivity.class);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        setupBottomNavigation(bottomNavigationView);
    }

    private void setupBottomNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) return true;
            navigateTo(item.getItemId());
            return true;
        });
    }

    private void navigateTo(int itemId) {
        Intent intent = null;

        if (itemId == R.id.nav_items) {
            intent = new Intent(this, ItemsActivity.class);
        } else if (itemId == R.id.nav_saved) {
            intent = new Intent(this, SavedActivity.class);
        } else if (itemId == R.id.nav_create) {
            intent = new Intent(this, CreateMealActivity.class);
        } else if (itemId == R.id.nav_profile) {
            intent = new Intent(this, ProfileActivity.class);
            // Pass user data when navigating to ProfileActivity
            intent.putExtra("name", getIntent().getStringExtra("name"));
            intent.putExtra("email", getIntent().getStringExtra("email"));
            intent.putExtra("username", getIntent().getStringExtra("username"));
        }

        if (intent != null) {
            startActivity(intent);
            overridePendingTransition(0, 0);
            finish();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        gestureDetector.unregister();  // Unregister the sensor listener to avoid memory leaks
    }
}

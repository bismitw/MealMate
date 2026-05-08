package com.example.applicationmealmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    TextView profileName, profileEmail, profileUsername;
    Button profileLogout, editProfile;
    FirebaseAuth mAuth;
    DatabaseReference reference;
    String usernameUser;

    // Custom gesture detector instance
    private CustomGestureDetector customGestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize the gesture detector
        customGestureDetector = new CustomGestureDetector(this, ProfileActivity.class);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
        setupBottomNavigation(bottomNavigationView);

        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        profileUsername = findViewById(R.id.profileUsername);
        editProfile = findViewById(R.id.editButton);

        // Retrieve username from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
        usernameUser = sharedPreferences.getString("username", "");

        if (!usernameUser.isEmpty()) {
            reference = FirebaseDatabase.getInstance().getReference("users").child(usernameUser);
            listenForProfileChanges();
        }

        editProfile.setOnClickListener(view -> passUserData());

        mAuth = FirebaseAuth.getInstance();
        profileLogout = findViewById(R.id.profileLogout);

        profileLogout.setOnClickListener(v -> {
            mAuth.signOut();

            // Clear stored user data
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            Toast.makeText(ProfileActivity.this, "Logout successful", Toast.LENGTH_SHORT).show();
        });
    }

    private void listenForProfileChanges() {
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String nameFromDB = snapshot.child("name").getValue(String.class);
                    String emailFromDB = snapshot.child("email").getValue(String.class);

                    profileName.setText(nameFromDB);
                    profileEmail.setText(emailFromDB);
                    profileUsername.setText(usernameUser);

                    // Save updated data in SharedPreferences
                    SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("name", nameFromDB);
                    editor.putString("email", emailFromDB);
                    editor.apply();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Failed to load profile data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void passUserData() {
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String nameFromDB = snapshot.child("name").getValue(String.class);
                    String emailFromDB = snapshot.child("email").getValue(String.class);
                    String passwordFromDB = snapshot.child("password").getValue(String.class);

                    Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                    intent.putExtra("name", nameFromDB);
                    intent.putExtra("email", emailFromDB);
                    intent.putExtra("username", usernameUser);
                    intent.putExtra("password", passwordFromDB);

                    startActivity(intent);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupBottomNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_profile) return true;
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
        } else if (itemId == R.id.nav_items) {
            intent = new Intent(this, ItemsActivity.class);
        } else if (itemId == R.id.nav_create) {
            intent = new Intent(this, CreateMealActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
            overridePendingTransition(0, 0);
            finish();
        }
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

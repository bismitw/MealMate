package com.example.applicationmealmate;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class RegistrationActivity extends AppCompatActivity {

    EditText signupName, signupEmail, signupUsername, signupPassword;
    TextView loginRedirectText;
    Button signupButton;
    FirebaseDatabase database;
    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);

        signupName = findViewById(R.id.signup_name);
        signupEmail = findViewById(R.id.signup_email);
        signupPassword = findViewById(R.id.signup_password);
        signupUsername = findViewById(R.id.signup_username);
        signupButton = findViewById(R.id.signup_button);
        loginRedirectText = findViewById(R.id.loginRedirectText);

        signupButton.setOnClickListener(view -> registerUser());

        loginRedirectText.setOnClickListener(v -> {
            Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    private void registerUser() {
        String name = signupName.getText().toString().trim();
        String email = signupEmail.getText().toString().trim();
        String username = signupUsername.getText().toString().trim();
        String password = signupPassword.getText().toString().trim();

        if (!validateInputs(name, email, username, password)) {
            return;
        }

        database = FirebaseDatabase.getInstance();
        reference = database.getReference("users");

        // Check if the username is already taken
        reference.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Username already exists
                    signupUsername.setError("Username already exists!");
                    signupUsername.requestFocus();
                } else {
                    // Proceed with registration
                    HelperClass helperClass = new HelperClass(name, email, username, password);
                    reference.child(username).setValue(helperClass);

                    Toast.makeText(RegistrationActivity.this, "You have signed up successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish(); // Close the registration activity
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle database error
                Toast.makeText(RegistrationActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateInputs(String name, String email, String username, String password) {
        if (name.isEmpty()) {
            signupName.setError("Full Name is required!");
            signupName.requestFocus();
            return false;
        }
        if (email.isEmpty()) {
            signupEmail.setError("Email is required!");
            signupEmail.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            signupEmail.setError("Enter a valid email address!");
            signupEmail.requestFocus();
            return false;
        }
        if (username.isEmpty()) {
            signupUsername.setError("Username is required!");
            signupUsername.requestFocus();
            return false;
        }
        if (username.length() < 4) {
            signupUsername.setError("Username must be at least 4 characters long!");
            signupUsername.requestFocus();
            return false;
        }
        if (password.isEmpty()) {
            signupPassword.setError("Password is required!");
            signupPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            signupPassword.setError("Password must be at least 6 characters long!");
            signupPassword.requestFocus();
            return false;
        }
        return true;
    }
}

package com.example.applicationmealmate;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class GroceryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewGrocery;
    private Button shareButton;
    private TextView mealNameSubtitle;
    private GroceryAdapter groceryAdapter;
    private List<String> groceryList;
    private DatabaseReference groceryRef;
    private boolean isSingleMeal = false;

    private CustomGestureDetector gestureDetector;  // Declare gesture detector

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grocery);

        recyclerViewGrocery = findViewById(R.id.recyclerViewGrocery);
        shareButton = findViewById(R.id.shareButton);
        mealNameSubtitle = findViewById(R.id.mealNameSubtitle);

        groceryList = new ArrayList<>();
        groceryAdapter = new GroceryAdapter(groceryList);
        recyclerViewGrocery.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewGrocery.setAdapter(groceryAdapter);

        // Initialize gesture detector
        gestureDetector = new CustomGestureDetector(this, GroceryActivity.class);

        // Check if launched via SavedMealAdapter (single meal)
        Intent intent = getIntent();
        isSingleMeal = intent.getBooleanExtra("is_single_meal", false);

        if (isSingleMeal) {
            // Load grocery list for a single meal
            String mealName = intent.getStringExtra("meal_name");
            ArrayList<String> ingredients = intent.getStringArrayListExtra("meal_ingredients");

            // Log the received ingredients
            Log.d("GroceryActivity", "Received ingredients: " + ingredients);

            // Set the meal name as a subtitle
            mealNameSubtitle.setText(mealName);

            if (ingredients != null && !ingredients.isEmpty()) {
                groceryList.addAll(ingredients);
                groceryAdapter.notifyDataSetChanged();
                Toast.makeText(this, "Ingredients for: " + mealName, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No ingredients found for this meal", Toast.LENGTH_SHORT).show();
            }
        }

        // Share button click event
        shareButton.setOnClickListener(v -> shareGroceryList());
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Pass touch event to gesture detector
        return gestureDetector.onTouchEvent(event);
    }

    private void loadGroceryList() {
        groceryRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groceryList.clear();
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    String item = itemSnapshot.getValue(String.class);
                    groceryList.add(item);
                }
                groceryAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(GroceryActivity.this, "Failed to load grocery list", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void shareGroceryList() {
        List<String> filteredList = groceryAdapter.getFilteredGroceryList();

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "No items to share", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder listString = new StringBuilder("Grocery List:\n");
        for (String item : filteredList) {
            listString.append("- ").append(item).append("\n");
        }

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, listString.toString());
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }
}

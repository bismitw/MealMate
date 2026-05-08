package com.example.applicationmealmate;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.Toast;
import androidx.core.view.GestureDetectorCompat;

public class CustomGestureDetector implements SensorEventListener {

    private final GestureDetectorCompat gestureDetector;
    private final Context context;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private static final int SHAKE_THRESHOLD = 800;
    private long lastUpdate;
    private float lastX, lastY, lastZ;
    private Class<?> currentActivity;

    public CustomGestureDetector(Context context, Class<?> currentActivity) {
        this.context = context;
        this.currentActivity = currentActivity;
        gestureDetector = new GestureDetectorCompat(context, new GestureListener());

        // Setup for shake detection
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    // Detect swipe gestures
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }

    // Gesture listener class
    private class GestureListener extends GestureDetector.SimpleOnGestureListener {

        private static final int SWIPE_THRESHOLD = 50; // Reduced threshold for gentle swipes
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            float diffX = e2.getX() - e1.getX();
            float diffY = e2.getY() - e1.getY();

            if (Math.abs(diffX) > Math.abs(diffY)) {
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) {
                        onSwipeRight();
                    } else {
                        onSwipeLeft();
                    }
                    return true;
                }
            }
            return false;
        }
    }

    // Handle swipe left (right to left)
    private void onSwipeLeft() {
        // Handle swipe based on the current activity
        switch (currentActivity.getSimpleName()) {
            case "ItemsActivity":
                navigateTo(CreateMealActivity.class); // Swiping left (right to left) from ItemsActivity goes to CreateMealActivity
                break;
            case "CreateMealActivity":
                navigateTo(SavedActivity.class); // Swiping left (right to left) from CreateMealActivity goes to SavedActivity
                break;
            case "SavedActivity":
                navigateTo(ProfileActivity.class); // Swiping left (right to left) from SavedActivity goes to CreateMealActivity
                break;
            case "HomeActivity":
                navigateTo(ItemsActivity.class); // Swiping left (right to left) from SavedActivity goes to CreateMealActivity
                break;

            // Add more activities as necessary
            default:
                Toast.makeText(context, "you have moved to most right possible", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    // Handle swipe right (left to right)
    private void onSwipeRight() {
        // Handle swipe based on the current activity
        switch (currentActivity.getSimpleName()) {
            case "ItemsActivity":
                navigateTo(HomeActivity.class); // Swiping right (left to right) from ItemsActivity goes to HomeActivity
                break;
            case "SavedActivity":
                navigateTo(CreateMealActivity.class); // Swiping right (left to right) from HomeActivity goes to CreateMealActivity
                break;
            case "CreateMealActivity":
                navigateTo(ItemsActivity.class); // Swiping right (left to right) from CreateMealActivity goes to ItemsActivity
                break;

            case "ProfileActivity":
                navigateTo(SavedActivity.class); // Swiping right (left to right) from ProfileActivity goes to SavedActivity
                break;

            case "GroceryActivity":
                navigateTo(SavedActivity.class); // Swiping right (left to right) from ProfileActivity goes to SavedActivity
                break;
            // Add more activities as necessary
            default:
                Toast.makeText(context, "you have moved to most left possible", Toast.LENGTH_SHORT).show();
                break;
        }
    }
    // Handle shake event
    private void onShake() {
        Toast.makeText(context, "Device Shaken", Toast.LENGTH_SHORT).show();
    }

    // Navigate to the specified activity
    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(context, activityClass);
        context.startActivity(intent);
        Toast.makeText(context, "Navigated to " + activityClass.getSimpleName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            long curTime = System.currentTimeMillis();
            if ((curTime - lastUpdate) > 100) {
                long diffTime = (curTime - lastUpdate);
                lastUpdate = curTime;

                float x = event.values[0];
                float y = event.values[1];
                float z = event.values[2];

                float speed = Math.abs(x + y + z - lastX - lastY - lastZ) / diffTime * 10000;

                if (speed > SHAKE_THRESHOLD) {
                    onShake();
                }

                lastX = x;
                lastY = y;
                lastZ = z;
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }

    // Unregister the sensor when no longer needed
    public void unregister() {
        sensorManager.unregisterListener(this);
    }
}

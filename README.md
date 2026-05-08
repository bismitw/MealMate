# ApplicationMealMate

ApplicationMealMate is an Android meal-planning app built with Java and Firebase Realtime Database. It lets users register/login, browse meals, create meals, save meals by weekday, generate a grocery checklist, and manage profile details.

## Features

- User registration and login
- Splash screen with entry animations
- Bottom navigation across Home, Items, Saved, Create, and Profile
- Meal listing from Firebase (`meals`)
- Meal detail view with ingredients, recipe, and image loading via Glide
- Save meals by selected weekday under each user
- Saved meals grouped by weekday, with delete support
- Grocery checklist per saved meal with:
- Mark-as-purchased toggles
- Delete item actions
- Share grocery list
- Profile view and profile edit (name, email, password)
- Logout with local session clear
- Sensor-based gesture detector integrated across key screens

## Tech Stack

- Language: Java 11
- Platform: Android (minSdk 24, targetSdk 35, compileSdk 35)
- UI: Android Views, Material Components, RecyclerView
- Backend: Firebase Realtime Database
- Auth/session:
- Firebase Auth (logout usage)
- SharedPreferences (local user session data)
- Image loading: Glide

## Project Structure

```text
ApplicationMealMate/
|- app/
|  |- src/main/java/com/example/applicationmealmate/
|  |  |- MainActivity.java
|  |  |- RegistrationActivity.java
|  |  |- LoginActivity.java
|  |  |- HomeActivity.java
|  |  |- ItemsActivity.java
|  |  |- MealDetailActivity.java
|  |  |- SavedActivity.java
|  |  |- CreateMealActivity.java
|  |  |- GroceryActivity.java
|  |  |- ProfileActivity.java
|  |  |- EditProfileActivity.java
|  |- google-services.json
|- gradle/
|- gradlew / gradlew.bat
```

## Prerequisites

- Android Studio (recent stable version)
- Android SDK for API 35
- JDK 11
- A Firebase project with Realtime Database enabled

## Firebase Setup

1. Create or open a Firebase project.
2. Add an Android app with package name:
   - `com.example.applicationmealmate`
3. Download `google-services.json`.
4. Place it at:
   - `app/google-services.json`
5. In Firebase Realtime Database, configure rules for your development/testing workflow.

## Build and Run

### Android Studio

1. Open the folder `ApplicationMealMate` in Android Studio.
2. Let Gradle sync complete.
3. Run the `app` configuration on an emulator/device.

### Command Line (Windows PowerShell)

```powershell
.\gradlew.bat assembleDebug
```

Install/run from Android Studio or deploy the generated APK from `app/build/outputs/` if needed.

## Realtime Database Shape (Current App Usage)

The app currently reads/writes these main paths:

```text
users/
  {username}/
    name: string
    email: string
    username: string
    password: string
    savedmeals/
      Monday..Sunday/
        {mealId}/
          id: string
          name: string
          imageUrl: string
          ingredients: string (comma-separated in some flows)
          recipe: string
          selectedDay: string

meals/
  {mealId}/
    id: string
    name: string
    imageUrl: string
    ingredients: string
    recipe: string
```

## Known Notes

- Login/registration logic uses Realtime Database user records keyed by username.
- Passwords are currently stored as plain text in the database by the existing app logic.
- SharedPreferences file `UserData` stores user session/profile fields locally.
- `google-services.json` exists in this repository; rotate or secure credentials as needed before public sharing.

## Testing

Run local unit tests:

```powershell
.\gradlew.bat test
```

Instrumentation tests (device/emulator required):

```powershell
.\gradlew.bat connectedAndroidTest
```

## License

No license file is currently included in this repository. Add one if you plan to distribute the project.

package com.example.applicationmealmate;

public class Meal {
    private  String id;
    private String name;
    private String imageUrl; // URL of the meal image
    private String ingredients; // Ingredients of the meal
    private String recipe; // Instructions to cook the meal
    private String selectedDay; // Day the meal is saved for

    // Default constructor required for Firebase
    public Meal() {
    }

    // Constructor with name, imageUrl, ingredients, recipe, and selectedDay
    public Meal(String id,String name, String imageUrl, String ingredients, String recipe, String selectedDay) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.ingredients = ingredients;
        this.recipe = recipe;
        this.selectedDay = selectedDay;

    }

    // Getter and Setter methods
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getRecipe() {
        return recipe;
    }

    public void setRecipe(String recipe) {
        this.recipe = recipe;
    }

    public String getSelectedDay() {
        return selectedDay;
    }

    public void setSelectedDay(String selectedDay) {
        this.selectedDay = selectedDay;
    }



    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
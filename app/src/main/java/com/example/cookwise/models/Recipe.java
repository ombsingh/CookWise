
package com.example.cookwise.models;

public class Recipe {

    private int recipeId;
    private String name;
    private String description;
    private int prepTime;
    private int cookTime;
    private String difficulty;
    private String imageName;

    public Recipe(
            int recipeId,
            String name,
            String description,
            int prepTime,
            int cookTime,
            String difficulty,
            String imageName) {

        this.recipeId = recipeId;
        this.name = name;
        this.description = description;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.difficulty = difficulty;
        this.imageName = imageName;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPrepTime() {
        return prepTime;
    }

    public int getCookTime() {
        return cookTime;
    }

    public int getTotalTime() {
        return prepTime + cookTime;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getImageName() {
        return imageName;
    }
}

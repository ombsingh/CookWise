
package com.example.cookwise.models;

public class RecipeIngredient {

    private int recipeIngredientId;
    private int recipeId;
    private int ingredientId;

    private String name;
    private String category;

    private double quantity;
    private String unit;

    private boolean optional;

    public RecipeIngredient(
            int recipeIngredientId,
            int recipeId,
            int ingredientId,
            String name,
            String category,
            double quantity,
            String unit,
            boolean optional) {

        this.recipeIngredientId = recipeIngredientId;
        this.recipeId = recipeId;
        this.ingredientId = ingredientId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
        this.optional = optional;
    }

    public int getRecipeIngredientId() {
        return recipeIngredientId;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public boolean isOptional() {
        return optional;
    }
}

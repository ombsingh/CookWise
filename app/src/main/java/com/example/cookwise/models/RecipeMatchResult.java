
package com.example.cookwise.models;

import java.util.List;

public class RecipeMatchResult {

    private Recipe recipe;

    private double matchPercentage;

    private List<RecipeIngredient> availableIngredients;

    private List<RecipeIngredient> missingIngredients;

    private List<RecipeIngredient> optionalIngredients;

    public RecipeMatchResult(
            Recipe recipe,
            double matchPercentage,
            List<RecipeIngredient> availableIngredients,
            List<RecipeIngredient> missingIngredients,
            List<RecipeIngredient> optionalIngredients) {

        this.recipe = recipe;
        this.matchPercentage = matchPercentage;
        this.availableIngredients = availableIngredients;
        this.missingIngredients = missingIngredients;
        this.optionalIngredients = optionalIngredients;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public double getMatchPercentage() {
        return matchPercentage;
    }

    public List<RecipeIngredient> getAvailableIngredients() {
        return availableIngredients;
    }

    public List<RecipeIngredient> getMissingIngredients() {
        return missingIngredients;
    }

    public List<RecipeIngredient> getOptionalIngredients() {
        return optionalIngredients;
    }

    public int getAvailableCount() {
        return availableIngredients.size();
    }

    public int getMissingCount() {
        return missingIngredients.size();
    }

    public int getTotalRequiredCount() {
        return availableIngredients.size() + missingIngredients.size();
    }
}

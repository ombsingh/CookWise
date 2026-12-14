
package com.example.cookwise.utils;

import android.content.Context;

import com.example.cookwise.database.RecipeIngredientRepository;
import com.example.cookwise.database.RecipeRepository;
import com.example.cookwise.models.Recipe;
import com.example.cookwise.models.RecipeIngredient;
import com.example.cookwise.models.RecipeMatchResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class RecipeMatcher {

    private final Context context;

    public RecipeMatcher(Context context) {
        this.context = context.getApplicationContext();
    }

    // Find and rank all recipes using the user's pantry.
    public List<RecipeMatchResult> getMatches() {

        List<RecipeMatchResult> results = new ArrayList<>();

        RecipeRepository recipeRepository =
                new RecipeRepository(context);

        RecipeIngredientRepository ingredientRepository =
                new RecipeIngredientRepository(context);

        try {
            // Step 1: Get all recipes.
            List<Recipe> recipes =
                    recipeRepository.getAllRecipes();

            // Step 2: Get ingredient IDs available in the pantry.
            Set<Integer> pantryIngredientIds =
                    ingredientRepository.getPantryIngredientIds();

            // Step 3: Check every recipe.
            for (Recipe recipe : recipes) {

                List<RecipeIngredient> recipeIngredients =
                        ingredientRepository.getIngredientsForRecipe(
                                recipe.getRecipeId()
                        );

                List<RecipeIngredient> available =
                        new ArrayList<>();

                List<RecipeIngredient> missing =
                        new ArrayList<>();

                List<RecipeIngredient> optional =
                        new ArrayList<>();

                // Step 4: Separate required and optional ingredients.
                for (RecipeIngredient ingredient : recipeIngredients) {

                    if (ingredient.isOptional()) {
                        optional.add(ingredient);
                    } else if (pantryIngredientIds.contains(
                            ingredient.getIngredientId())) {

                        available.add(ingredient);

                    } else {
                        missing.add(ingredient);
                    }
                }

                // Step 5: Calculate the match percentage.
                int totalRequired =
                        available.size() + missing.size();

                double percentage = 0;

                if (totalRequired > 0) {
                    percentage =
                            (available.size() * 100.0) / totalRequired;
                }

                // Step 6: Store the result.
                RecipeMatchResult result =
                        new RecipeMatchResult(
                                recipe,
                                percentage,
                                available,
                                missing,
                                optional
                        );

                results.add(result);
            }

            // Step 7: Rank recipes from best to lowest match.
            Collections.sort(results, new Comparator<RecipeMatchResult>() {
                @Override
                public int compare(
                        RecipeMatchResult first,
                        RecipeMatchResult second) {

                    // Higher percentage comes first.
                    int percentageComparison =
                            Double.compare(
                                    second.getMatchPercentage(),
                                    first.getMatchPercentage()
                            );

                    if (percentageComparison != 0) {
                        return percentageComparison;
                    }

                    // Fewer missing ingredients comes first.
                    int missingComparison =
                            Integer.compare(
                                    first.getMissingCount(),
                                    second.getMissingCount()
                            );

                    if (missingComparison != 0) {
                        return missingComparison;
                    }

                    // Shorter preparation + cooking time comes first.
                    return Integer.compare(
                            first.getRecipe().getTotalTime(),
                            second.getRecipe().getTotalTime()
                    );
                }
            });

        } finally {
            ingredientRepository.close();
            recipeRepository.close();
        }

        return results;
    }
}

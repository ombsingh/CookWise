
package com.example.cookwise.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookwise.R;
import com.example.cookwise.database.RecipeDetailRepository;
import com.example.cookwise.database.RecipeIngredientRepository;
import com.example.cookwise.database.RecipeRepository;
import com.example.cookwise.models.Recipe;
import com.example.cookwise.models.RecipeIngredient;
import com.example.cookwise.models.RecipeStep;

import java.util.List;

public class RecipeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipe_id";

    private TextView tvName;
    private TextView tvDescription;
    private TextView tvTime;
    private TextView tvDifficulty;
    private TextView tvIngredients;
    private TextView tvSteps;
    private Button btnFavourite;

    private int recipeId;
    private boolean favourite;

    private RecipeDetailRepository detailRepository;
    private RecipeIngredientRepository ingredientRepository;
    private RecipeRepository recipeRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        tvName = findViewById(R.id.tvDetailName);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvTime = findViewById(R.id.tvDetailTime);
        tvDifficulty = findViewById(R.id.tvDetailDifficulty);
        tvIngredients = findViewById(R.id.tvDetailIngredients);
        tvSteps = findViewById(R.id.tvDetailSteps);
        btnFavourite = findViewById(R.id.btnFavourite);

        recipeId = getIntent().getIntExtra(EXTRA_RECIPE_ID, -1);

        if (recipeId == -1) {
            Toast.makeText(this,
                    "Recipe not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        detailRepository = new RecipeDetailRepository(this);
        ingredientRepository = new RecipeIngredientRepository(this);
        recipeRepository = new RecipeRepository(this);

        loadRecipeDetails();

        btnFavourite.setOnClickListener(v -> toggleFavourite());
    }

    private void loadRecipeDetails() {

        Recipe recipe = recipeRepository.getRecipeById(recipeId);

        if (recipe == null) {
            Toast.makeText(this,
                    "Recipe could not be loaded.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName.setText(recipe.getName());
        tvDescription.setText(recipe.getDescription());

        tvTime.setText(
                "Preparation: " + recipe.getPrepTime() + " minutes\n" +
                        "Cooking: " + recipe.getCookTime() + " minutes\n" +
                        "Total: " + recipe.getTotalTime() + " minutes"
        );

        tvDifficulty.setText("Difficulty: " + recipe.getDifficulty());

        loadIngredients();
        loadSteps();
        updateFavouriteButton();
    }

    private void loadIngredients() {

        List<RecipeIngredient> ingredients =
                ingredientRepository.getIngredientsForRecipe(recipeId);

        StringBuilder text = new StringBuilder();

        text.append("REQUIRED INGREDIENTS\n\n");

        for (RecipeIngredient ingredient : ingredients) {

            if (!ingredient.isOptional()) {
                text.append("• ")
                        .append(ingredient.getName())
                        .append(" - ")
                        .append(ingredient.getQuantity())
                        .append(" ")
                        .append(ingredient.getUnit())
                        .append("\n");
            }
        }

        text.append("\nOPTIONAL INGREDIENTS\n\n");

        boolean hasOptional = false;

        for (RecipeIngredient ingredient : ingredients) {

            if (ingredient.isOptional()) {

                hasOptional = true;

                text.append("• ")
                        .append(ingredient.getName())
                        .append(" - ")
                        .append(ingredient.getQuantity())
                        .append(" ")
                        .append(ingredient.getUnit())
                        .append("\n");
            }
        }

        if (!hasOptional) {
            text.append("No optional ingredients.\n");
        }

        tvIngredients.setText(text.toString());
    }

    private void loadSteps() {

        List<RecipeStep> steps =
                detailRepository.getRecipeSteps(recipeId);

        StringBuilder text = new StringBuilder();

        for (RecipeStep step : steps) {

            text.append(step.getStepNumber())
                    .append(". ")
                    .append(step.getInstruction())
                    .append("\n\n");
        }

        if (steps.isEmpty()) {
            text.append("No cooking instructions available.");
        }

        tvSteps.setText(text.toString());
    }

    private void toggleFavourite() {

        boolean success;

        if (favourite) {
            success = detailRepository.removeFavourite(recipeId);
        } else {
            success = detailRepository.addFavourite(recipeId);
        }

        if (success) {
            favourite = !favourite;
            updateFavouriteButton();

            Toast.makeText(
                    this,
                    favourite ? "Added to favourites!" :
                            "Removed from favourites.",
                    Toast.LENGTH_SHORT
            ).show();

        } else {
            Toast.makeText(
                    this,
                    "Could not update favourites.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void updateFavouriteButton() {

        favourite = detailRepository.isFavourite(recipeId);

        btnFavourite.setText(
                favourite ? "Remove from Favourites" :
                        "Add to Favourites"
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (detailRepository != null) {
            detailRepository.close();
        }

        if (ingredientRepository != null) {
            ingredientRepository.close();
        }

        if (recipeRepository != null) {
            recipeRepository.close();
        }
    }
}

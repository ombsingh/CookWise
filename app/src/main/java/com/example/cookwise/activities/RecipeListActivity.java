
package com.example.cookwise.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookwise.R;
import com.example.cookwise.models.RecipeMatchResult;
import com.example.cookwise.utils.RecipeMatcher;
import android.content.Intent;
import com.example.cookwise.models.RecipeMatchResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecipeListActivity extends AppCompatActivity {

    private ListView listRecipes;
    private TextView tvRecipeMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_recipe_list);

        listRecipes = findViewById(R.id.listRecipes);
        tvRecipeMessage = findViewById(R.id.tvRecipeMessage);

        loadMatchingRecipes();
    }

    private void loadMatchingRecipes() {

        RecipeMatcher matcher = new RecipeMatcher(this);

        List<RecipeMatchResult> results = matcher.getMatches();

        List<String> displayItems = new ArrayList<>();

        for (RecipeMatchResult result : results) {

            StringBuilder details = new StringBuilder();

            details.append(result.getRecipe().getName());

            details.append("\n");

            details.append(String.format(
                    Locale.getDefault(),
                    "%.0f%% match",
                    result.getMatchPercentage()
            ));

            details.append(" | ");

            details.append(result.getAvailableCount());
            details.append("/");
            details.append(result.getTotalRequiredCount());
            details.append(" required ingredients available");

            if (result.getMissingCount() > 0) {

                details.append("\nMissing: ");

                for (int i = 0;
                     i < result.getMissingIngredients().size();
                     i++) {

                    if (i > 0) {
                        details.append(", ");
                    }

                    details.append(
                            result.getMissingIngredients()
                                    .get(i)
                                    .getName()
                    );
                }

            } else {
                details.append("\nAll required ingredients available!");
            }

            details.append("\nTime: ");
            details.append(result.getRecipe().getTotalTime());
            details.append(" minutes");

            displayItems.add(details.toString());
        }

        if (displayItems.isEmpty()) {

            tvRecipeMessage.setText(
                    "No recipes found. Please check your recipe catalogue."
            );

            listRecipes.setAdapter(null);

        } else {

            tvRecipeMessage.setText(
                    "Recipes ranked according to your pantry ingredients"
            );

            ArrayAdapter<String> adapter =
                    new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            displayItems
                    );

            listRecipes.setAdapter(adapter);

            listRecipes.setOnItemClickListener((parent, view, position, id) -> {

                RecipeMatchResult selectedRecipe = results.get(position);

                Intent intent = new Intent(
                        RecipeListActivity.this,
                        RecipeDetailActivity.class
                );

                intent.putExtra(
                        RecipeDetailActivity.EXTRA_RECIPE_ID,
                        selectedRecipe.getRecipe().getRecipeId()
                );

                startActivity(intent);
            });
        }
    }
}

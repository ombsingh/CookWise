package com.example.cookwise;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cookwise.activities.IngredientsActivity;
import com.example.cookwise.database.RecipeRepository;
import com.example.cookwise.activities.RecipeListActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        // Handle system bar spacing.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Load predefined recipes into SQLite.
        RecipeRepository recipeRepository =
                new RecipeRepository(this);

        boolean seeded = recipeRepository.seedRecipes();

        int recipeCount =
                recipeRepository.getAllRecipes().size();

        if (seeded && recipeCount == 15) {

            Toast.makeText(
                    this,
                    "CookWise ready! 15 recipes loaded.",
                    Toast.LENGTH_LONG
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Recipe loading issue. Count: " + recipeCount,
                    Toast.LENGTH_LONG
            ).show();
        }

        recipeRepository.close();

        // Open My Ingredients screen.
        Button btnIngredients =
                findViewById(R.id.btnIngredients);

        btnIngredients.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    IngredientsActivity.class
            );

            startActivity(intent);
        });

        Button btnFindRecipes =
                findViewById(R.id.btnFindRecipes);

        btnFindRecipes.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    RecipeListActivity.class
            );

            startActivity(intent);
        });
    }
}

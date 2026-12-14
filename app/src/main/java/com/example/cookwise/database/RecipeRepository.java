
package com.example.cookwise.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.cookwise.models.Recipe;

import java.util.ArrayList;
import java.util.List;

public class RecipeRepository {

    private static final String TAG = "RecipeRepository";
    private final DatabaseHelper dbHelper;

    public RecipeRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Represents one ingredient used in a recipe.
    private static class SeedIngredient {
        String name;
        String category;
        double quantity;
        String unit;
        boolean optional;

        SeedIngredient(String name, String category,
                       double quantity, String unit, boolean optional) {
            this.name = name;
            this.category = category;
            this.quantity = quantity;
            this.unit = unit;
            this.optional = optional;
        }
    }

    // Represents one recipe and its cooking instructions.
    private static class SeedRecipe {
        String name;
        String description;
        int prepTime;
        int cookTime;
        String difficulty;
        SeedIngredient[] ingredients;
        String[] steps;

        SeedRecipe(String name, String description,
                   int prepTime, int cookTime, String difficulty,
                   SeedIngredient[] ingredients, String[] steps) {
            this.name = name;
            this.description = description;
            this.prepTime = prepTime;
            this.cookTime = cookTime;
            this.difficulty = difficulty;
            this.ingredients = ingredients;
            this.steps = steps;
        }
    }

    private SeedIngredient ing(String name, String category,
                               double quantity, String unit) {
        return new SeedIngredient(name, category, quantity, unit, false);
    }

    private SeedIngredient optional(String name, String category,
                                    double quantity, String unit) {
        return new SeedIngredient(name, category, quantity, unit, true);
    }

    // Add the predefined recipe catalogue only once.
    public boolean seedRecipes() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Cursor countCursor = db.rawQuery(
                "SELECT COUNT(*) FROM recipes", null);

        try {
            if (countCursor.moveToFirst() && countCursor.getInt(0) > 0) {
                return true; // Recipes are already present.
            }
        } finally {
            countCursor.close();
        }

        db.beginTransaction();

        try {
            for (SeedRecipe recipe : getSeedData()) {
                insertRecipe(db, recipe);
            }

            db.setTransactionSuccessful();
            return true;

        } catch (Exception e) {
            Log.e(TAG, "Error seeding recipes", e);
            return false;

        } finally {
            db.endTransaction();
        }
    }

    private void insertRecipe(SQLiteDatabase db, SeedRecipe recipe) {

        ContentValues recipeValues = new ContentValues();
        recipeValues.put("name", recipe.name);
        recipeValues.put("description", recipe.description);
        recipeValues.put("prep_time", recipe.prepTime);
        recipeValues.put("cook_time", recipe.cookTime);
        recipeValues.put("difficulty", recipe.difficulty);
        recipeValues.put("image_name", "");

        long recipeId = db.insertOrThrow(
                "recipes", null, recipeValues);

        // Store all ingredients belonging to this recipe.
        for (SeedIngredient ingredient : recipe.ingredients) {

            int ingredientId = getOrInsertIngredient(
                    db, ingredient.name, ingredient.category);

            ContentValues ingredientValues = new ContentValues();
            ingredientValues.put("recipe_id", recipeId);
            ingredientValues.put("ingredient_id", ingredientId);
            ingredientValues.put("quantity", ingredient.quantity);
            ingredientValues.put("unit", ingredient.unit);
            ingredientValues.put("is_optional",
                    ingredient.optional ? 1 : 0);

            db.insertOrThrow(
                    "recipe_ingredients", null, ingredientValues);
        }

        // Store numbered cooking instructions.
        for (int i = 0; i < recipe.steps.length; i++) {

            ContentValues stepValues = new ContentValues();
            stepValues.put("recipe_id", recipeId);
            stepValues.put("step_number", i + 1);
            stepValues.put("instruction", recipe.steps[i]);

            db.insertOrThrow("recipe_steps", null, stepValues);
        }
    }

    // Reuse an ingredient if it already exists in the ingredients table.
    private int getOrInsertIngredient(SQLiteDatabase db,
                                      String name, String category) {

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("category", category);

        db.insertWithOnConflict(
                "ingredients",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        Cursor cursor = db.query(
                "ingredients",
                new String[]{"ingredient_id"},
                "name = ?",
                new String[]{name},
                null, null, null
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }

        throw new IllegalStateException(
                "Could not find ingredient: " + name);
    }

    // Retrieve all recipes.
    public List<Recipe> getAllRecipes() {

        List<Recipe> recipes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "recipes",
                null,
                null, null, null, null,
                "name ASC"
        );

        try {
            while (cursor.moveToNext()) {
                recipes.add(readRecipe(cursor));
            }
        } finally {
            cursor.close();
        }

        return recipes;
    }

    // Retrieve one recipe using its ID.
    public Recipe getRecipeById(int recipeId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "recipes",
                null,
                "recipe_id = ?",
                new String[]{String.valueOf(recipeId)},
                null, null, null
        );

        try {
            if (cursor.moveToFirst()) {
                return readRecipe(cursor);
            }
        } finally {
            cursor.close();
        }

        return null;
    }

    private Recipe readRecipe(Cursor cursor) {

        return new Recipe(
                cursor.getInt(cursor.getColumnIndexOrThrow("recipe_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("description")),
                cursor.getInt(cursor.getColumnIndexOrThrow("prep_time")),
                cursor.getInt(cursor.getColumnIndexOrThrow("cook_time")),
                cursor.getString(cursor.getColumnIndexOrThrow("difficulty")),
                cursor.getString(cursor.getColumnIndexOrThrow("image_name"))
        );
    }

    public void close() {
        dbHelper.close();
    }

    // ------------------------------------------------
    // PREDEFINED RECIPE DATA
    // ------------------------------------------------

    private SeedRecipe[] getSeedData() {

        return new SeedRecipe[]{

                new SeedRecipe(
                        "Poha", "A popular flattened rice breakfast.",
                        10, 10, "Easy",
                        new SeedIngredient[]{
                                ing("Poha", "Grains", 2, "cups"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Potato", "Vegetables", 1, "piece"),
                                ing("Mustard Seeds", "Spices", 0.5, "tsp"),
                                ing("Turmeric", "Spices", 0.25, "tsp"),
                                ing("Oil", "Other", 1, "tbsp"),
                                optional("Peanuts", "Other", 2, "tbsp"),
                                optional("Lemon", "Other", 0.5, "piece")
                        },
                        new String[]{
                                "Rinse the poha gently and let it soften.",
                                "Heat oil, add mustard seeds, peanuts, onion and potato.",
                                "Add turmeric and salt, then cook until the potato softens.",
                                "Add poha and mix gently. Cook for a few minutes.",
                                "Serve with lemon juice."
                        }
                ),

                new SeedRecipe(
                        "Upma", "A warm and savoury semolina breakfast.",
                        5, 15, "Easy",
                        new SeedIngredient[]{
                                ing("Semolina", "Grains", 1, "cup"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Green Chilli", "Vegetables", 1, "piece"),
                                ing("Mustard Seeds", "Spices", 0.5, "tsp"),
                                ing("Oil", "Other", 1, "tbsp"),
                                ing("Salt", "Spices", 0.5, "tsp"),
                                optional("Peanuts", "Other", 1, "tbsp")
                        },
                        new String[]{
                                "Dry roast semolina in a pan and keep aside.",
                                "Heat oil and add mustard seeds, chilli and onion.",
                                "Add water and salt and bring it to a boil.",
                                "Slowly add semolina while stirring.",
                                "Cook until thick and serve warm."
                        }
                ),

                new SeedRecipe(
                        "Aloo Paratha", "Indian flatbread stuffed with spiced potatoes.",
                        20, 15, "Medium",
                        new SeedIngredient[]{
                                ing("Wheat Flour", "Grains", 2, "cups"),
                                ing("Potato", "Vegetables", 3, "pieces"),
                                ing("Green Chilli", "Vegetables", 1, "piece"),
                                ing("Cumin", "Spices", 0.5, "tsp"),
                                ing("Salt", "Spices", 1, "tsp"),
                                ing("Oil", "Other", 2, "tbsp"),
                                optional("Coriander Leaves", "Vegetables", 2, "tbsp")
                        },
                        new String[]{
                                "Knead wheat flour with water into a soft dough.",
                                "Boil and mash potatoes with chilli, cumin and salt.",
                                "Fill dough portions with the potato mixture.",
                                "Roll into parathas and cook on a hot pan with oil.",
                                "Cook both sides until golden."
                        }
                ),

                new SeedRecipe(
                        "Vegetable Pulao", "A one-pot rice dish with vegetables and spices.",
                        15, 20, "Medium",
                        new SeedIngredient[]{
                                ing("Rice", "Grains", 1, "cup"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Carrot", "Vegetables", 1, "piece"),
                                ing("Green Peas", "Vegetables", 0.5, "cup"),
                                ing("Ginger", "Vegetables", 1, "tsp"),
                                ing("Cumin", "Spices", 0.5, "tsp"),
                                ing("Oil", "Other", 1, "tbsp"),
                                ing("Salt", "Spices", 1, "tsp")
                        },
                        new String[]{
                                "Wash and soak rice for a short time.",
                                "Heat oil and add cumin, ginger and onion.",
                                "Add carrot and peas and cook briefly.",
                                "Add rice, water and salt.",
                                "Cover and cook until the rice is tender."
                        }
                ),

                new SeedRecipe(
                        "Lemon Rice", "South Indian rice flavoured with lemon.",
                        5, 10, "Easy",
                        new SeedIngredient[]{
                                ing("Rice", "Grains", 2, "cups"),
                                ing("Lemon", "Other", 1, "piece"),
                                ing("Mustard Seeds", "Spices", 0.5, "tsp"),
                                ing("Turmeric", "Spices", 0.25, "tsp"),
                                ing("Green Chilli", "Vegetables", 1, "piece"),
                                ing("Oil", "Other", 1, "tbsp"),
                                ing("Salt", "Spices", 0.5, "tsp"),
                                optional("Peanuts", "Other", 2, "tbsp")
                        },
                        new String[]{
                                "Cook rice and allow it to cool.",
                                "Heat oil and add mustard seeds, chilli and peanuts.",
                                "Add turmeric and salt.",
                                "Add cooked rice and mix gently.",
                                "Turn off the heat and mix in lemon juice."
                        }
                ),

                new SeedRecipe(
                        "Jeera Rice", "Simple rice flavoured with cumin.",
                        5, 15, "Easy",
                        new SeedIngredient[]{
                                ing("Rice", "Grains", 1, "cup"),
                                ing("Cumin", "Spices", 1, "tsp"),
                                ing("Ghee", "Dairy", 1, "tbsp"),
                                ing("Salt", "Spices", 0.5, "tsp")
                        },
                        new String[]{
                                "Wash and soak rice.",
                                "Heat ghee and add cumin seeds.",
                                "Add rice, water and salt.",
                                "Cover and cook until rice is soft."
                        }
                ),

                new SeedRecipe(
                        "Aloo Tomato Curry", "Potato curry cooked in a tomato gravy.",
                        10, 20, "Easy",
                        new SeedIngredient[]{
                                ing("Potato", "Vegetables", 3, "pieces"),
                                ing("Tomato", "Vegetables", 2, "pieces"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Ginger", "Vegetables", 1, "tsp"),
                                ing("Turmeric", "Spices", 0.5, "tsp"),
                                ing("Chilli Powder", "Spices", 0.5, "tsp"),
                                ing("Oil", "Other", 1, "tbsp"),
                                ing("Salt", "Spices", 1, "tsp")
                        },
                        new String[]{
                                "Boil and cut potatoes into pieces.",
                                "Heat oil and cook chopped onion and ginger.",
                                "Add tomato, turmeric, chilli powder and salt.",
                                "Add potatoes and a little water.",
                                "Simmer until the gravy thickens."
                        }
                ),

                new SeedRecipe(
                        "Chana Masala", "Chickpeas cooked in an aromatic masala.",
                        10, 25, "Medium",
                        new SeedIngredient[]{
                                ing("Chickpeas", "Legumes", 1, "cup"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Tomato", "Vegetables", 2, "pieces"),
                                ing("Ginger", "Vegetables", 1, "tsp"),
                                ing("Garlic", "Vegetables", 2, "cloves"),
                                ing("Chilli Powder", "Spices", 0.5, "tsp"),
                                ing("Cumin", "Spices", 0.5, "tsp"),
                                ing("Oil", "Other", 1, "tbsp"),
                                ing("Salt", "Spices", 1, "tsp")
                        },
                        new String[]{
                                "Soak chickpeas and pressure cook until soft.",
                                "Heat oil and cook onion, ginger and garlic.",
                                "Add tomatoes and spices and cook into a masala.",
                                "Add chickpeas and some cooking water.",
                                "Simmer until the gravy reaches the desired thickness."
                        }
                ),

                new SeedRecipe(
                        "Dal Tadka", "Lentils finished with a spiced tempering.",
                        10, 25, "Easy",
                        new SeedIngredient[]{
                                ing("Toor Dal", "Legumes", 1, "cup"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Tomato", "Vegetables", 1, "piece"),
                                ing("Garlic", "Vegetables", 3, "cloves"),
                                ing("Turmeric", "Spices", 0.5, "tsp"),
                                ing("Cumin", "Spices", 1, "tsp"),
                                ing("Ghee", "Dairy", 1, "tbsp"),
                                ing("Salt", "Spices", 1, "tsp")
                        },
                        new String[]{
                                "Wash and pressure cook toor dal with turmeric.",
                                "Heat ghee and add cumin and garlic.",
                                "Add onion and tomato and cook until soft.",
                                "Mix the tempering into the cooked dal.",
                                "Add salt and simmer briefly."
                        }
                ),

                new SeedRecipe(
                        "Vegetable Sandwich", "A quick sandwich filled with fresh vegetables.",
                        10, 5, "Easy",
                        new SeedIngredient[]{
                                ing("Bread", "Grains", 4, "slices"),
                                ing("Potato", "Vegetables", 1, "piece"),
                                ing("Tomato", "Vegetables", 1, "piece"),
                                ing("Onion", "Vegetables", 0.5, "piece"),
                                ing("Butter", "Dairy", 1, "tbsp"),
                                ing("Salt", "Spices", 0.25, "tsp"),
                                optional("Cucumber", "Vegetables", 1, "piece")
                        },
                        new String[]{
                                "Boil and slice the potato.",
                                "Slice tomato, onion and cucumber.",
                                "Spread butter on the bread slices.",
                                "Arrange the vegetables and season with salt.",
                                "Close the sandwich and serve."
                        }
                ),

                new SeedRecipe(
                        "Aloo Tikki", "Crispy pan-fried potato patties.",
                        15, 15, "Medium",
                        new SeedIngredient[]{
                                ing("Potato", "Vegetables", 3, "pieces"),
                                ing("Green Chilli", "Vegetables", 1, "piece"),
                                ing("Coriander Leaves", "Vegetables", 2, "tbsp"),
                                ing("Cumin", "Spices", 0.5, "tsp"),
                                ing("Salt", "Spices", 0.5, "tsp"),
                                ing("Oil", "Other", 2, "tbsp"),
                                optional("Bread", "Grains", 1, "slice")
                        },
                        new String[]{
                                "Boil, peel and mash the potatoes.",
                                "Mix in chilli, coriander, cumin and salt.",
                                "Shape the mixture into flat patties.",
                                "Heat oil in a pan.",
                                "Shallow-fry both sides until golden and crisp."
                        }
                ),

                new SeedRecipe(
                        "Bread Pakora", "Bread slices coated in spiced gram flour batter.",
                        10, 15, "Medium",
                        new SeedIngredient[]{
                                ing("Bread", "Grains", 4, "slices"),
                                ing("Besan", "Grains", 1, "cup"),
                                ing("Turmeric", "Spices", 0.25, "tsp"),
                                ing("Chilli Powder", "Spices", 0.5, "tsp"),
                                ing("Salt", "Spices", 0.5, "tsp"),
                                ing("Oil", "Other", 1, "cup")
                        },
                        new String[]{
                                "Mix besan, turmeric, chilli powder, salt and water.",
                                "Cut bread slices into halves.",
                                "Heat oil in a deep pan.",
                                "Dip bread in batter and fry until golden.",
                                "Drain excess oil and serve hot."
                        }
                ),

                new SeedRecipe(
                        "Masala Maggi", "Instant noodles cooked with vegetables and spices.",
                        5, 10, "Easy",
                        new SeedIngredient[]{
                                ing("Maggi Noodles", "Grains", 2, "packets"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Tomato", "Vegetables", 1, "piece"),
                                ing("Green Peas", "Vegetables", 0.25, "cup"),
                                ing("Oil", "Other", 1, "tsp"),
                                ing("Salt", "Spices", 0.25, "tsp"),
                                optional("Carrot", "Vegetables", 1, "piece")
                        },
                        new String[]{
                                "Chop the onion, tomato and vegetables.",
                                "Heat oil and cook the onion and vegetables.",
                                "Add tomato and the noodle tastemaker.",
                                "Add water and bring it to a boil.",
                                "Add noodles and cook until soft."
                        }
                ),

                new SeedRecipe(
                        "Besan Chilla", "A savoury gram flour pancake.",
                        5, 10, "Easy",
                        new SeedIngredient[]{
                                ing("Besan", "Grains", 1, "cup"),
                                ing("Onion", "Vegetables", 0.5, "piece"),
                                ing("Tomato", "Vegetables", 1, "piece"),
                                ing("Green Chilli", "Vegetables", 1, "piece"),
                                ing("Turmeric", "Spices", 0.25, "tsp"),
                                ing("Salt", "Spices", 0.5, "tsp"),
                                ing("Oil", "Other", 1, "tbsp")
                        },
                        new String[]{
                                "Mix besan with water to make a smooth batter.",
                                "Add chopped onion, tomato, chilli, turmeric and salt.",
                                "Heat a lightly oiled pan.",
                                "Pour batter and spread into a thin pancake.",
                                "Cook both sides until golden."
                        }
                ),

                new SeedRecipe(
                        "Egg Bhurji", "Indian-style scrambled eggs with spices.",
                        5, 10, "Easy",
                        new SeedIngredient[]{
                                ing("Egg", "Other", 3, "pieces"),
                                ing("Onion", "Vegetables", 1, "piece"),
                                ing("Tomato", "Vegetables", 1, "piece"),
                                ing("Green Chilli", "Vegetables", 1, "piece"),
                                ing("Turmeric", "Spices", 0.25, "tsp"),
                                ing("Chilli Powder", "Spices", 0.25, "tsp"),
                                ing("Oil", "Other", 1, "tbsp"),
                                ing("Salt", "Spices", 0.5, "tsp")
                        },
                        new String[]{
                                "Beat the eggs in a bowl.",
                                "Heat oil and cook onion and green chilli.",
                                "Add tomato, turmeric, chilli powder and salt.",
                                "Pour in the eggs and stir gently.",
                                "Cook until the eggs are fully set."
                        }
                )
        };
    }
}

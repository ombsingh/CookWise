
package com.example.cookwise.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookwise.models.RecipeIngredient;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


//This repository will perform two important database operations:
//- Retrieve all ingredients belonging to a particular recipe.
//- Retrieve all ingredient IDs currently present in the user's pantry.
public class RecipeIngredientRepository {

    private final DatabaseHelper dbHelper;

    public RecipeIngredientRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Retrieve all ingredients belonging to a particular recipe.
    public List<RecipeIngredient> getIngredientsForRecipe(int recipeId) {

        List<RecipeIngredient> ingredients = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query =
                "SELECT ri.recipe_ingredient_id, " +
                        "ri.recipe_id, " +
                        "ri.ingredient_id, " +
                        "i.name, " +
                        "i.category, " +
                        "ri.quantity, " +
                        "ri.unit, " +
                        "ri.is_optional " +
                        "FROM recipe_ingredients ri " +
                        "INNER JOIN ingredients i " +
                        "ON ri.ingredient_id = i.ingredient_id " +
                        "WHERE ri.recipe_id = ? " +
                        "ORDER BY ri.is_optional ASC, i.name ASC";

        Cursor cursor = db.rawQuery(
                query,
                new String[]{String.valueOf(recipeId)}
        );

        try {
            while (cursor.moveToNext()) {

                RecipeIngredient ingredient =
                        new RecipeIngredient(
                                cursor.getInt(0),
                                cursor.getInt(1),
                                cursor.getInt(2),
                                cursor.getString(3),
                                cursor.getString(4),
                                cursor.getDouble(5),
                                cursor.getString(6),
                                cursor.getInt(7) == 1
                        );

                ingredients.add(ingredient);
            }

        } finally {
            cursor.close();
        }

        return ingredients;
    }

    // Retrieve IDs of all ingredients currently in the user's pantry.
    public Set<Integer> getPantryIngredientIds() {

        Set<Integer> ingredientIds = new HashSet<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "pantry_items",
                new String[]{"ingredient_id"},
                null,
                null,
                null,
                null,
                null
        );

        try {
            while (cursor.moveToNext()) {
                ingredientIds.add(cursor.getInt(0));
            }

        } finally {
            cursor.close();
        }

        return ingredientIds;
    }

    public void close() {
        dbHelper.close();
    }
}

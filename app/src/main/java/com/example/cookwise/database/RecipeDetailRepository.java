
package com.example.cookwise.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookwise.models.RecipeStep;

import java.util.ArrayList;
import java.util.List;

public class RecipeDetailRepository {

    private final DatabaseHelper dbHelper;

    public RecipeDetailRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Retrieve all cooking steps for a recipe.
    public List<RecipeStep> getRecipeSteps(int recipeId) {

        List<RecipeStep> steps = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "recipe_steps",
                new String[]{
                        "step_id",
                        "recipe_id",
                        "step_number",
                        "instruction"
                },
                "recipe_id = ?",
                new String[]{String.valueOf(recipeId)},
                null,
                null,
                "step_number ASC"
        );

        try {
            while (cursor.moveToNext()) {

                steps.add(new RecipeStep(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getInt(2),
                        cursor.getString(3)
                ));
            }
        } finally {
            cursor.close();
        }

        return steps;
    }

    // Check whether a recipe is already a favourite.
    public boolean isFavourite(int recipeId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "favourites",
                new String[]{"favourite_id"},
                "recipe_id = ?",
                new String[]{String.valueOf(recipeId)},
                null,
                null,
                null
        );

        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    // Add a recipe to favourites.
    public boolean addFavourite(int recipeId) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("recipe_id", recipeId);

        long result = db.insertWithOnConflict(
                "favourites",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        return result != -1;
    }

    // Remove a recipe from favourites.
    public boolean removeFavourite(int recipeId) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int deleted = db.delete(
                "favourites",
                "recipe_id = ?",
                new String[]{String.valueOf(recipeId)}
        );

        return deleted > 0;
    }

    // Retrieve all favourite recipe IDs.
    public List<Integer> getFavouriteRecipeIds() {

        List<Integer> favouriteIds = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "favourites",
                new String[]{"recipe_id"},
                null,
                null,
                null,
                null,
                null
        );

        try {
            while (cursor.moveToNext()) {
                favouriteIds.add(cursor.getInt(0));
            }
        } finally {
            cursor.close();
        }

        return favouriteIds;
    }

    public void close() {
        dbHelper.close();
    }
}

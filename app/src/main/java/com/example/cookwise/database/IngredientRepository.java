package com.example.cookwise.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookwise.models.Ingredient;

import java.util.ArrayList;
import java.util.List;

public class IngredientRepository {

    private final DatabaseHelper dbHelper;

    public IngredientRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // 1. Add an ingredient to the pantry
    public boolean addIngredient(
            String name,
            String category,
            double quantity,
            String unit) {

        if (name == null || name.trim().isEmpty()
                || unit == null || unit.trim().isEmpty()
                || quantity < 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();

        try {

            name = name.trim();
            unit = unit.trim();

            // Insert into master ingredient catalogue.
            // If the name already exists, keep its existing ID.
            ContentValues ingredientValues = new ContentValues();
            ingredientValues.put("name", name);
            ingredientValues.put("category", category);

            db.insertWithOnConflict(
                    "ingredients",
                    null,
                    ingredientValues,
                    SQLiteDatabase.CONFLICT_IGNORE
            );

            // Find the ingredient ID
            int ingredientId = -1;

            Cursor cursor = db.rawQuery(
                    "SELECT ingredient_id FROM ingredients " +
                            "WHERE name = ? COLLATE NOCASE",
                    new String[]{name}
            );

            if (cursor.moveToFirst()) {
                ingredientId = cursor.getInt(0);
            }

            cursor.close();

            if (ingredientId == -1) {
                return false;
            }

            // Check whether the ingredient is already in the pantry
            Cursor pantryCursor = db.rawQuery(
                    "SELECT pantry_id FROM pantry_items " +
                            "WHERE ingredient_id = ?",
                    new String[]{String.valueOf(ingredientId)}
            );

            boolean alreadyExists = pantryCursor.moveToFirst();
            pantryCursor.close();

            if (alreadyExists) {
                return false;
            }

            // Insert into pantry
            ContentValues pantryValues = new ContentValues();
            pantryValues.put("ingredient_id", ingredientId);
            pantryValues.put("quantity", quantity);
            pantryValues.put("unit", unit);

            long result = db.insert(
                    "pantry_items",
                    null,
                    pantryValues
            );

            if (result == -1) {
                return false;
            }

            db.setTransactionSuccessful();
            return true;

        } catch (Exception e) {
            return false;

        } finally {
            db.endTransaction();
        }
    }

    // 2. Retrieve all pantry ingredients
    public List<Ingredient> getAllIngredients() {

        List<Ingredient> ingredientList = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query =
                "SELECT p.pantry_id, i.ingredient_id, " +
                        "i.name, i.category, p.quantity, p.unit " +
                        "FROM pantry_items p " +
                        "INNER JOIN ingredients i " +
                        "ON p.ingredient_id = i.ingredient_id " +
                        "ORDER BY i.name COLLATE NOCASE ASC";

        try (Cursor cursor = db.rawQuery(query, null)) {

            while (cursor.moveToNext()) {

                Ingredient ingredient = new Ingredient(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        cursor.getString(5)
                );

                ingredientList.add(ingredient);
            }
        }

        return ingredientList;
    }

    // 3. Update pantry ingredient quantity and unit
    public boolean updateIngredient(
            int pantryId,
            double quantity,
            String unit) {

        if (pantryId <= 0 || quantity < 0
                || unit == null || unit.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("quantity", quantity);
        values.put("unit", unit.trim());

        int rowsUpdated = db.update(
                "pantry_items",
                values,
                "pantry_id = ?",
                new String[]{String.valueOf(pantryId)}
        );

        return rowsUpdated > 0;
    }

    // 4. Delete ingredient from pantry
    public boolean deleteIngredient(int pantryId) {

        if (pantryId <= 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int rowsDeleted = db.delete(
                "pantry_items",
                "pantry_id = ?",
                new String[]{String.valueOf(pantryId)}
        );

        return rowsDeleted > 0;
    }

    // Close database helper
    public void close() {
        dbHelper.close();
    }
}

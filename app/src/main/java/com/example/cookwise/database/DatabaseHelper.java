package com.example.cookwise.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "cookwise.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Enable foreign key constraints
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Called when the database is created for the first time
    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. Ingredients table
        db.execSQL(
                "CREATE TABLE ingredients (" +
                        "ingredient_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL COLLATE NOCASE UNIQUE, " +
                        "category TEXT" +
                        ")"
        );

        // 2. Pantry items table
        db.execSQL(
                "CREATE TABLE pantry_items (" +
                        "pantry_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ingredient_id INTEGER NOT NULL UNIQUE, " +
                        "quantity REAL NOT NULL CHECK(quantity >= 0), " +
                        "unit TEXT NOT NULL, " +
                        "FOREIGN KEY(ingredient_id) REFERENCES ingredients(ingredient_id)" +
                        ")"
        );

        // 3. Recipes table
        db.execSQL(
                "CREATE TABLE recipes (" +
                        "recipe_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "description TEXT, " +
                        "prep_time INTEGER NOT NULL, " +
                        "cook_time INTEGER NOT NULL, " +
                        "difficulty TEXT NOT NULL, " +
                        "image_name TEXT" +
                        ")"
        );

        // 4. Recipe ingredients table
        db.execSQL(
                "CREATE TABLE recipe_ingredients (" +
                        "recipe_ingredient_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "recipe_id INTEGER NOT NULL, " +
                        "ingredient_id INTEGER NOT NULL, " +
                        "quantity REAL, " +
                        "unit TEXT, " +
                        "is_optional INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK(is_optional IN (0, 1)), " +
                        "UNIQUE(recipe_id, ingredient_id), " +
                        "FOREIGN KEY(recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE, " +
                        "FOREIGN KEY(ingredient_id) REFERENCES ingredients(ingredient_id)" +
                        ")"
        );

        // 5. Recipe steps table
        db.execSQL(
                "CREATE TABLE recipe_steps (" +
                        "step_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "recipe_id INTEGER NOT NULL, " +
                        "step_number INTEGER NOT NULL, " +
                        "instruction TEXT NOT NULL, " +
                        "UNIQUE(recipe_id, step_number), " +
                        "FOREIGN KEY(recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE" +
                        ")"
        );

        // 6. Favourites table
        db.execSQL(
                "CREATE TABLE favourites (" +
                        "favourite_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "recipe_id INTEGER NOT NULL UNIQUE, " +
                        "FOREIGN KEY(recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE" +
                        ")"
        );

        // 7. Meal plans table
        db.execSQL(
                "CREATE TABLE meal_plans (" +
                        "plan_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "recipe_id INTEGER NOT NULL, " +
                        "plan_date TEXT NOT NULL, " +
                        "meal_type TEXT NOT NULL, " +
                        "UNIQUE(plan_date, meal_type), " +
                        "FOREIGN KEY(recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE" +
                        ")"
        );

        // 8. Shopping list table
        db.execSQL(
                "CREATE TABLE shopping_list (" +
                        "item_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ingredient_id INTEGER NOT NULL, " +
                        "quantity REAL NOT NULL CHECK(quantity >= 0), " +
                        "unit TEXT NOT NULL, " +
                        "is_purchased INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK(is_purchased IN (0, 1)), " +
                        "FOREIGN KEY(ingredient_id) REFERENCES ingredients(ingredient_id)" +
                        ")"
        );
    }

    // Called when the database version changes
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Database migration logic will be added when needed.
        // Do not drop tables here because that could delete user data.
    }
}

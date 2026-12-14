package com.example.cookwise.models;

public class Ingredient {

    private int pantryId;
    private int ingredientId;
    private String name;
    private String category;
    private double quantity;
    private String unit;

    public Ingredient(
            int pantryId,
            int ingredientId,
            String name,
            String category,
            double quantity,
            String unit) {

        this.pantryId = pantryId;
        this.ingredientId = ingredientId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
    }

    public int getPantryId() {
        return pantryId;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}

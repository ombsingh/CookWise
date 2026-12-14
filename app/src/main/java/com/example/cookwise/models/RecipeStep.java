
package com.example.cookwise.models;

public class RecipeStep {

    private int stepId;
    private int recipeId;
    private int stepNumber;
    private String instruction;

    public RecipeStep(int stepId, int recipeId,
                      int stepNumber, String instruction) {

        this.stepId = stepId;
        this.recipeId = recipeId;
        this.stepNumber = stepNumber;
        this.instruction = instruction;
    }

    public int getStepId() {
        return stepId;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public String getInstruction() {
        return instruction;
    }
}

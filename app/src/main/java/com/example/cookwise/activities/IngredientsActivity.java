package com.example.cookwise.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookwise.R;
import com.example.cookwise.database.IngredientRepository;
import com.example.cookwise.models.Ingredient;

import java.util.List;

public class IngredientsActivity extends AppCompatActivity {

    private EditText etName, etCategory, etQuantity, etUnit;
    private ListView lvIngredients;
    private Button btnAdd;

    private IngredientRepository repository;
    private IngredientAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ingredient);

        etName = findViewById(R.id.etName);
        etCategory = findViewById(R.id.etCategory);
        etQuantity = findViewById(R.id.etQuantity);
        etUnit = findViewById(R.id.etUnit);
        btnAdd = findViewById(R.id.btnAdd);
        lvIngredients = findViewById(R.id.lvIngredients);

        repository = new IngredientRepository(this);

        btnAdd.setOnClickListener(v -> addIngredient());

        lvIngredients.setOnItemClickListener((parent, view, position, id) -> {
            Ingredient ingredient = (Ingredient) adapter.getItem(position);
            showEditDialog(ingredient);
        });

        lvIngredients.setOnItemLongClickListener((parent, view, position, id) -> {
            Ingredient ingredient = (Ingredient) adapter.getItem(position);
            showDeleteDialog(ingredient);
            return true;
        });

        loadIngredients();
    }

    private void addIngredient() {

        String name = etName.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String quantityText = etQuantity.getText().toString().trim();
        String unit = etUnit.getText().toString().trim();

        if (name.isEmpty() || quantityText.isEmpty() || unit.isEmpty()) {
            Toast.makeText(this,
                    "Please fill in name, quantity and unit",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double quantity;

        try {
            quantity = Double.parseDouble(quantityText);

            if (!Double.isFinite(quantity) || quantity < 0) {
                Toast.makeText(this, "Enter a valid quantity",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Quantity must be a number",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = repository.addIngredient(
                name, category, quantity, unit
        );

        if (success) {
            Toast.makeText(this, "Ingredient added successfully",
                    Toast.LENGTH_SHORT).show();

            etName.setText("");
            etCategory.setText("");
            etQuantity.setText("");
            etUnit.setText("");

            loadIngredients();

        } else {
            Toast.makeText(this,
                    "Ingredient already exists or could not be added",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void loadIngredients() {

        List<Ingredient> ingredients = repository.getAllIngredients();

        adapter = new IngredientAdapter(this, ingredients);
        lvIngredients.setAdapter(adapter);
    }

    private void showEditDialog(Ingredient ingredient) {

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText quantityInput = new EditText(this);
        quantityInput.setHint("Quantity");
        quantityInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER |
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        quantityInput.setText(String.valueOf(ingredient.getQuantity()));

        EditText unitInput = new EditText(this);
        unitInput.setHint("Unit (kg, g, litre, pieces)");
        unitInput.setText(ingredient.getUnit());

        layout.addView(quantityInput);
        layout.addView(unitInput);

        new AlertDialog.Builder(this)
                .setTitle("Edit " + ingredient.getName())
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    String quantityText = quantityInput.getText().toString().trim();
                    String unit = unitInput.getText().toString().trim();

                    try {
                        double quantity = Double.parseDouble(quantityText);

                        if (!Double.isFinite(quantity) ||
                                quantity < 0 || unit.isEmpty()) {
                            Toast.makeText(this, "Enter valid details",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean updated = repository.updateIngredient(
                                ingredient.getPantryId(),
                                quantity,
                                unit
                        );

                        if (updated) {
                            Toast.makeText(this, "Ingredient updated",
                                    Toast.LENGTH_SHORT).show();
                            loadIngredients();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid quantity",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteDialog(Ingredient ingredient) {

        new AlertDialog.Builder(this)
                .setTitle("Delete ingredient")
                .setMessage("Remove " + ingredient.getName() + " from your pantry?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = repository.deleteIngredient(
                            ingredient.getPantryId()
                    );

                    if (deleted) {
                        Toast.makeText(this, "Ingredient deleted",
                                Toast.LENGTH_SHORT).show();
                        loadIngredients();
                    } else {
                        Toast.makeText(this, "Unable to delete ingredient",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (repository != null) {
            repository.close();
        }
    }
}

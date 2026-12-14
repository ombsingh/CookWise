package com.example.cookwise.activities;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.cookwise.R;
import com.example.cookwise.models.Ingredient;

import java.util.List;

public class IngredientAdapter extends BaseAdapter {

    private final Context context;
    private final List<Ingredient> ingredients;

    public IngredientAdapter(Context context, List<Ingredient> ingredients) {
        this.context = context;
        this.ingredients = ingredients;
    }

    @Override
    public int getCount() {
        return ingredients.size();
    }

    @Override
    public Object getItem(int position) {
        return ingredients.get(position);
    }

    @Override
    public long getItemId(int position) {
        return ingredients.get(position).getPantryId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View view = convertView;

        if (view == null) {
            view = LayoutInflater.from(context).inflate(
                    R.layout.item_ingredient,
                    parent,
                    false
            );
        }

        TextView tvName = view.findViewById(R.id.tvIngredientName);
        TextView tvDetails = view.findViewById(R.id.tvIngredientDetails);

        Ingredient ingredient = ingredients.get(position);

        tvName.setText(ingredient.getName());

        String category = ingredient.getCategory();

        if (category == null || category.trim().isEmpty()) {
            category = "Uncategorised";
        }

        tvDetails.setText(
                category + " • " +
                        ingredient.getQuantity() + " " +
                        ingredient.getUnit()
        );

        return view;
    }
}

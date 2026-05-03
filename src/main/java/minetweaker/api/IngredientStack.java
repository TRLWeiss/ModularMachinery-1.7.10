package minetweaker.api;

import minetweaker.api.item.IIngredient;

public class IngredientStack {
    private IIngredient ingredient;

    public IngredientStack(IIngredient ingredient) {
        this.ingredient = ingredient;
    }

    public IIngredient getIngredient() {
        return ingredient;
    }
}

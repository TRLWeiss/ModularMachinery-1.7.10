package minetweaker.api.item;

public interface IIngredient {
    String getMark();
    int getAmount();
    IIngredient any();
    IIngredient mark(String mark);
}

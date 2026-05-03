package minetweaker.api.item;

public interface IItemStack extends IIngredient {
    int getAmount();
    IItemStack withAmount(int amount);
    IItemStack anyDamage();
    String getDisplayName();
    Object getInternal();
}

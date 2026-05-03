package minetweaker.api.liquid;

public interface ILiquidStack {
    int getAmount();
    ILiquidStack withAmount(int amount);
    String getDisplayName();
    Object getInternal();
}

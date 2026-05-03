package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.TileItemBus;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * A catalyst requirement - the item must be present but is NOT consumed.
 * Catalysts can apply recipe modifiers (speed/efficiency multipliers).
 */
public class RequirementCatalyst extends ComponentRequirement {
    private ItemStack catalystItem;
    private float durationMultiplier = 1.0f;
    private float energyMultiplier = 1.0f;
    private float chanceBonus = 0.0f;

    public RequirementCatalyst(ItemStack catalystItem) {
        super(IOType.INPUT, ComponentType.ITEM);
        this.catalystItem = catalystItem;
    }

    public ItemStack getCatalystItem() { return catalystItem; }
    public float getDurationMultiplier() { return durationMultiplier; }
    public float getEnergyMultiplier() { return energyMultiplier; }
    public float getChanceBonus() { return chanceBonus; }

    public void setDurationMultiplier(float m) { this.durationMultiplier = m; }
    public void setEnergyMultiplier(float m) { this.energyMultiplier = m; }
    public void setChanceBonus(float b) { this.chanceBonus = b; }

    @Override
    public boolean canStartCrafting(RecipeCraftingContext context) {
        if (catalystItem == null) return true; // No catalyst required
        List<TileItemBus> inputBuses = context.getInputItemBuses();
        for (TileItemBus bus : inputBuses) {
            if (bus.findItem(catalystItem) != null) return true;
        }
        return false;
    }

    @Override
    public void startCrafting(RecipeCraftingContext context) {
        // Catalyst is NOT consumed
    }

    @Override
    public void finishCrafting(RecipeCraftingContext context) {
        // Catalyst is NOT consumed
    }

    @Override
    public ComponentRequirement copy() {
        RequirementCatalyst copy = new RequirementCatalyst(catalystItem != null ? catalystItem.copy() : null);
        copy.setDurationMultiplier(durationMultiplier);
        copy.setEnergyMultiplier(energyMultiplier);
        copy.setChanceBonus(chanceBonus);
        return copy;
    }
}

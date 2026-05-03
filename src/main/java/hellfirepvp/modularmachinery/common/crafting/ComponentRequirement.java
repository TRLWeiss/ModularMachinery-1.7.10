package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.*;

public abstract class ComponentRequirement {

    public enum IOType {
        INPUT, OUTPUT
    }

    public enum ComponentType {
        ITEM, FLUID, ENERGY
    }

    protected IOType actionType;
    protected ComponentType componentType;

    public ComponentRequirement(IOType actionType, ComponentType componentType) {
        this.actionType = actionType;
        this.componentType = componentType;
    }

    public IOType getActionType() { return actionType; }
    public ComponentType getComponentType() { return componentType; }

    /**
     * Check if this requirement can be fulfilled with the current context.
     */
    public abstract boolean canStartCrafting(RecipeCraftingContext context);

    /**
     * Extract inputs at the start of crafting.
     */
    public abstract void startCrafting(RecipeCraftingContext context);

    /**
     * Produce outputs when crafting finishes.
     */
    public abstract void finishCrafting(RecipeCraftingContext context);

    /**
     * Handle per-tick requirements (like energy consumption per tick).
     * Return true if the requirement is still met, false to cancel the recipe.
     */
    public boolean doPerTickCrafting(RecipeCraftingContext context) {
        return true; // Default: no per-tick requirement
    }

    /**
     * Deep copy this requirement for recipe matching.
     */
    public abstract ComponentRequirement copy();
}

package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.TileItemBus;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * An array of item alternatives - the machine picks the first available one.
 * Supports chanced ingredients (each alternative can have its own chance).
 */
public class RequirementIngredientArray extends ComponentRequirement {
    private List<ItemStack> alternatives = new ArrayList<ItemStack>();
    private List<Float> chances = new ArrayList<Float>();
    private ItemStack chosenStack = null; // Set during canStartCrafting

    public RequirementIngredientArray(IOType actionType, List<ItemStack> alternatives) {
        super(actionType, ComponentType.ITEM);
        this.alternatives = alternatives;
        for (int i = 0; i < alternatives.size(); i++) {
            chances.add(1.0f);
        }
    }

    public void setChance(int index, float chance) {
        if (index >= 0 && index < chances.size()) {
            chances.set(index, chance);
        }
    }

    public List<ItemStack> getAlternatives() { return alternatives; }
    public List<Float> getChances() { return chances; }
    public ItemStack getChosenStack() { return chosenStack; }

    @Override
    public boolean canStartCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.INPUT) {
            List<TileItemBus> inputBuses = context.getInputItemBuses();
            for (ItemStack alt : alternatives) {
                for (TileItemBus bus : inputBuses) {
                    if (bus.findItem(alt) != null) {
                        chosenStack = alt;
                        return true;
                    }
                }
            }
            return false;
        } else {
            // For output, check space for first alternative
            List<TileItemBus> outputBuses = context.getOutputItemBuses();
            for (ItemStack alt : alternatives) {
                for (TileItemBus bus : outputBuses) {
                    if (canInsertIntoBus(bus, alt)) {
                        chosenStack = alt;
                        return true;
                    }
                }
            }
            return false;
        }
    }

    @Override
    public void startCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.INPUT && chosenStack != null) {
            List<TileItemBus> inputBuses = context.getInputItemBuses();
            for (TileItemBus bus : inputBuses) {
                if (bus.consumeItem(chosenStack, chosenStack.stackSize)) return;
            }
        }
    }

    @Override
    public void finishCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.OUTPUT && chosenStack != null) {
            int idx = alternatives.indexOf(chosenStack);
            float chance = idx >= 0 && idx < chances.size() ? chances.get(idx) : 1.0f;
            if (chance < 1.0f && context.getRandom().nextFloat() > chance) return;

            List<TileItemBus> outputBuses = context.getOutputItemBuses();
            ItemStack output = chosenStack.copy();
            for (TileItemBus bus : outputBuses) {
                if (bus.addItem(output)) return;
            }
        }
    }

    private boolean canInsertIntoBus(TileItemBus bus, ItemStack stack) {
        for (int i = 0; i < bus.getSizeInventory(); i++) {
            ItemStack slot = bus.getStackInSlot(i);
            if (slot == null) return true;
            if (slot.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(slot, stack)) {
                if (slot.stackSize + stack.stackSize <= slot.getMaxStackSize()) return true;
            }
        }
        return false;
    }

    @Override
    public ComponentRequirement copy() {
        List<ItemStack> altCopy = new ArrayList<ItemStack>();
        for (ItemStack s : alternatives) altCopy.add(s.copy());
        RequirementIngredientArray copy = new RequirementIngredientArray(actionType, altCopy);
        for (int i = 0; i < chances.size(); i++) copy.setChance(i, chances.get(i));
        return copy;
    }
}

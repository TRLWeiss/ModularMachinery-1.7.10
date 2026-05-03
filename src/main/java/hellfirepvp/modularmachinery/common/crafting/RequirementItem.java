package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.TileItemBus;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public class RequirementItem extends ComponentRequirement {
    private ItemStack requiredItem;
    private float chance = 1.0f;
    private String oreDictName = null;
    private boolean matchNBT = true;
    private boolean isFuel = false;

    public RequirementItem(IOType actionType, ItemStack requiredItem) {
        super(actionType, ComponentType.ITEM);
        this.requiredItem = requiredItem;
    }

    public RequirementItem(IOType actionType, ItemStack requiredItem, float chance) {
        this(actionType, requiredItem);
        this.chance = chance;
    }

    public RequirementItem(IOType actionType, String oreDictName, int amount) {
        super(actionType, ComponentType.ITEM);
        this.oreDictName = oreDictName;
        this.requiredItem = null;
        // Create a representative stack from ore dict
        List<ItemStack> ores = OreDictionary.getOres(oreDictName);
        if (ores != null && !ores.isEmpty()) {
            this.requiredItem = ores.get(0).copy();
            this.requiredItem.stackSize = amount;
        }
    }

    public ItemStack getRequiredItem() { return requiredItem; }
    public float getChance() { return chance; }
    public String getOreDictName() { return oreDictName; }
    public boolean isFuel() { return isFuel; }
    public void setFuel(boolean fuel) { this.isFuel = fuel; }
    public void setMatchNBT(boolean match) { this.matchNBT = match; }

    private boolean itemsMatch(ItemStack a, ItemStack b) {
        if (a == null || b == null) return false;
        if (oreDictName != null) {
            // Ore dictionary matching
            int idA = OreDictionary.getOreID(a);
            int idB = OreDictionary.getOreID(b);
            if (idA != -1 && idB != -1 && idA == idB) return true;
        }
        if (!a.isItemEqual(b)) return false;
        if (matchNBT) return ItemStack.areItemStackTagsEqual(a, b);
        return true;
    }

    @Override
    public boolean canStartCrafting(RecipeCraftingContext context) {
        if (requiredItem == null) return false;

        if (actionType == IOType.OUTPUT) {
            List<TileItemBus> outputBuses = context.getOutputItemBuses();
            for (TileItemBus bus : outputBuses) {
                if (canInsertIntoBus(bus)) return true;
            }
            return false;
        } else {
            List<TileItemBus> inputBuses = context.getInputItemBuses();
            int remaining = requiredItem.stackSize;
            for (TileItemBus bus : inputBuses) {
                remaining -= countMatchingItems(bus);
                if (remaining <= 0) return true;
            }
            return false;
        }
    }

    @Override
    public void startCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.INPUT && requiredItem != null) {
            List<TileItemBus> inputBuses = context.getInputItemBuses();
            int remaining = requiredItem.stackSize;
            for (TileItemBus bus : inputBuses) {
                if (remaining <= 0) break;
                remaining -= consumeFromBus(bus, remaining);
            }
        }
    }

    @Override
    public void finishCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.OUTPUT && requiredItem != null) {
            if (chance < 1.0f && context.getRandom().nextFloat() > chance) return;

            List<TileItemBus> outputBuses = context.getOutputItemBuses();
            ItemStack output = requiredItem.copy();
            for (TileItemBus bus : outputBuses) {
                if (bus.addItem(output)) return;
            }
        }
    }

    private int countMatchingItems(TileItemBus bus) {
        int count = 0;
        for (int i = 0; i < bus.getSizeInventory(); i++) {
            ItemStack slot = bus.getStackInSlot(i);
            if (slot != null && itemsMatch(slot, requiredItem)) {
                count += slot.stackSize;
            }
        }
        return count;
    }

    private int consumeFromBus(TileItemBus bus, int amount) {
        int remaining = amount;
        for (int i = 0; i < bus.getSizeInventory() && remaining > 0; i++) {
            ItemStack slot = bus.getStackInSlot(i);
            if (slot != null && itemsMatch(slot, requiredItem)) {
                int take = Math.min(remaining, slot.stackSize);
                slot.stackSize -= take;
                remaining -= take;
                if (slot.stackSize <= 0) bus.setInventorySlotContents(i, null);
            }
        }
        bus.markDirty();
        return amount - remaining;
    }

    private boolean canInsertIntoBus(TileItemBus bus) {
        if (requiredItem == null) return false;
        for (int i = 0; i < bus.getSizeInventory(); i++) {
            ItemStack slot = bus.getStackInSlot(i);
            if (slot == null) return true;
            if (itemsMatch(slot, requiredItem)) {
                if (slot.stackSize + requiredItem.stackSize <= slot.getMaxStackSize()) return true;
            }
        }
        return false;
    }

    @Override
    public ComponentRequirement copy() {
        RequirementItem copy;
        if (oreDictName != null) {
            copy = new RequirementItem(actionType, oreDictName, requiredItem != null ? requiredItem.stackSize : 1);
        } else {
            copy = new RequirementItem(actionType, requiredItem != null ? requiredItem.copy() : null, chance);
        }
        copy.setFuel(isFuel);
        copy.setMatchNBT(matchNBT);
        return copy;
    }
}

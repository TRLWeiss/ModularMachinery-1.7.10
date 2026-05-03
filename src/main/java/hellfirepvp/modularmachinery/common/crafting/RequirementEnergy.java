package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.TileEnergyBus;

import java.util.List;

public class RequirementEnergy extends ComponentRequirement {
    private int energyPerTick;

    public RequirementEnergy(IOType actionType, int energyPerTick) {
        super(actionType, ComponentType.ENERGY);
        this.energyPerTick = energyPerTick;
    }

    public int getEnergyPerTick() { return energyPerTick; }

    @Override
    public boolean canStartCrafting(RecipeCraftingContext context) {
        // Check if enough energy is stored for at least one tick
        List<TileEnergyBus> energyBuses = context.getInputEnergyBuses();
        int totalEnergy = 0;
        for (TileEnergyBus bus : energyBuses) {
            totalEnergy += bus.getStorage().getEnergyStored();
        }
        return totalEnergy >= energyPerTick;
    }

    @Override
    public void startCrafting(RecipeCraftingContext context) {
        // Energy is consumed per-tick, not at start
    }

    @Override
    public boolean doPerTickCrafting(RecipeCraftingContext context) {
        // Consume energy each tick
        int remaining = energyPerTick;
        List<TileEnergyBus> energyBuses = context.getInputEnergyBuses();
        for (TileEnergyBus bus : energyBuses) {
            if (remaining <= 0) break;
            int extracted = bus.getStorage().extractEnergy(remaining, true);
            if (extracted > 0) {
                bus.getStorage().extractEnergy(extracted, false);
                remaining -= extracted;
            }
        }
        return remaining <= 0;
    }

    @Override
    public void finishCrafting(RecipeCraftingContext context) {
        // Nothing to do on finish for energy
    }

    @Override
    public ComponentRequirement copy() {
        return new RequirementEnergy(actionType, energyPerTick);
    }
}

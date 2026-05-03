package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.TileFluidBus;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public class RequirementFluidPerTick extends ComponentRequirement {
    private FluidStack requiredFluidPerTick;

    public RequirementFluidPerTick(IOType actionType, FluidStack fluidPerTick) {
        super(actionType, ComponentType.FLUID);
        this.requiredFluidPerTick = fluidPerTick;
    }

    public FluidStack getFluidPerTick() { return requiredFluidPerTick; }

    @Override
    public boolean canStartCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.INPUT) {
            List<TileFluidBus> inputBuses = context.getInputFluidBuses();
            for (TileFluidBus bus : inputBuses) {
                if (bus.hasFluid(requiredFluidPerTick)) return true;
            }
            return false;
        }
        return true; // Output: check space during per-tick
    }

    @Override
    public void startCrafting(RecipeCraftingContext context) {
        // Fluid consumed per-tick, not at start
    }

    @Override
    public boolean doPerTickCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.INPUT) {
            List<TileFluidBus> inputBuses = context.getInputFluidBuses();
            for (TileFluidBus bus : inputBuses) {
                if (bus.consumeFluid(requiredFluidPerTick)) return true;
            }
            return false;
        } else {
            List<TileFluidBus> outputBuses = context.getOutputFluidBuses();
            for (TileFluidBus bus : outputBuses) {
                if (bus.addFluid(requiredFluidPerTick.copy())) return true;
            }
            return false;
        }
    }

    @Override
    public void finishCrafting(RecipeCraftingContext context) {
        // Nothing to do on finish for per-tick requirements
    }

    @Override
    public ComponentRequirement copy() {
        return new RequirementFluidPerTick(actionType, requiredFluidPerTick.copy());
    }
}

package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.TileFluidBus;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public class RequirementFluid extends ComponentRequirement {
    private FluidStack requiredFluid;

    public RequirementFluid(IOType actionType, FluidStack requiredFluid) {
        super(actionType, ComponentType.FLUID);
        this.requiredFluid = requiredFluid;
    }

    public FluidStack getRequiredFluid() { return requiredFluid; }

    @Override
    public boolean canStartCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.INPUT) {
            List<TileFluidBus> inputBuses = context.getInputFluidBuses();
            for (TileFluidBus bus : inputBuses) {
                if (bus.hasFluid(requiredFluid)) return true;
            }
            return false;
        } else {
            List<TileFluidBus> outputBuses = context.getOutputFluidBuses();
            for (TileFluidBus bus : outputBuses) {
                if (bus.getTank().fill(requiredFluid, false) >= requiredFluid.amount) return true;
            }
            return false;
        }
    }

    @Override
    public void startCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.INPUT) {
            List<TileFluidBus> inputBuses = context.getInputFluidBuses();
            for (TileFluidBus bus : inputBuses) {
                if (bus.consumeFluid(requiredFluid)) return;
            }
        }
    }

    @Override
    public void finishCrafting(RecipeCraftingContext context) {
        if (actionType == IOType.OUTPUT) {
            List<TileFluidBus> outputBuses = context.getOutputFluidBuses();
            FluidStack output = requiredFluid.copy();
            for (TileFluidBus bus : outputBuses) {
                if (bus.addFluid(output)) return;
            }
        }
    }

    @Override
    public ComponentRequirement copy() {
        return new RequirementFluid(actionType, requiredFluid.copy());
    }
}

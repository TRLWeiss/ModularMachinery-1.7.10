package hellfirepvp.modularmachinery.common.integration.minetweaker;

import hellfirepvp.modularmachinery.common.crafting.*;
import minetweaker.api.IUndoableAction;
import minetweaker.api.MineTweakerAPI;
import minetweaker.api.item.IItemStack;
import minetweaker.api.liquid.ILiquidStack;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.List;

@ZenClass("mods.modularmachinery.RecipeBuilder")
public class MTRecipeBuilder {
    private String registryName;
    private String machineName;
    private int tickTime;
    private List<ComponentRequirement> requirements = new ArrayList<ComponentRequirement>();

    public MTRecipeBuilder(String registryName, String machineName, int tickTime) {
        this.registryName = registryName;
        this.machineName = machineName;
        this.tickTime = tickTime;
    }

    @ZenMethod
    public static MTRecipeBuilder newRecipe(String registryName, String machineName, int tickTime) {
        return new MTRecipeBuilder(registryName, machineName, tickTime);
    }

    public MTRecipeBuilder addItemInput(IItemStack item) {
        ItemStack stack = MTHelper.toStack(item);
        if (stack != null) {
            requirements.add(new RequirementItem(ComponentRequirement.IOType.INPUT, stack));
        }
        return this;
    }

    public MTRecipeBuilder addItemOutput(IItemStack item) {
        return addItemOutput(item, 1.0f);
    }

    public MTRecipeBuilder addItemOutput(IItemStack item, float chance) {
        ItemStack stack = MTHelper.toStack(item);
        if (stack != null) {
            requirements.add(new RequirementItem(ComponentRequirement.IOType.OUTPUT, stack, chance));
        }
        return this;
    }

    public MTRecipeBuilder addFluidInput(ILiquidStack fluid) {
        FluidStack stack = MTHelper.toFluidStack(fluid);
        if (stack != null) {
            requirements.add(new RequirementFluid(ComponentRequirement.IOType.INPUT, stack));
        }
        return this;
    }

    public MTRecipeBuilder addFluidOutput(ILiquidStack fluid) {
        FluidStack stack = MTHelper.toFluidStack(fluid);
        if (stack != null) {
            requirements.add(new RequirementFluid(ComponentRequirement.IOType.OUTPUT, stack));
        }
        return this;
    }

    public MTRecipeBuilder addEnergyPerTickInput(int energyPerTick) {
        requirements.add(new RequirementEnergy(ComponentRequirement.IOType.INPUT, energyPerTick));
        return this;
    }

    @ZenMethod
    public void build() {
        MineTweakerAPI.apply(new AddRecipeAction(this));
    }

    private static class AddRecipeAction implements IUndoableAction {
        private MTRecipeBuilder builder;
        private MachineRecipe recipe;

        public AddRecipeAction(MTRecipeBuilder builder) {
            this.builder = builder;
        }

        @Override
        public void apply() {
            recipe = new MachineRecipe(builder.machineName, builder.registryName, builder.tickTime, builder.requirements);
            RecipeRegistry.instance.registerRecipe(recipe);
        }

        @Override
        public boolean canUndo() { return true; }

        @Override
        public void undo() {
            RecipeRegistry.instance.removeRecipe(builder.registryName);
        }

        @Override
        public String describe() {
            return "Adding Modular Machinery recipe: " + builder.registryName + " for machine " + builder.machineName;
        }

        @Override
        public String describeUndo() {
            return "Removing Modular Machinery recipe: " + builder.registryName;
        }
    }
}

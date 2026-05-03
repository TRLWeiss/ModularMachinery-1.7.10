package hellfirepvp.modularmachinery.common.integration.minetweaker;

import minetweaker.api.item.IItemStack;
import minetweaker.api.liquid.ILiquidStack;
import minetweaker.api.MineTweakerAPI;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class MTHelper {

    public static void init() {
        MineTweakerAPI.registerClass(MTRecipeBuilder.class);
        MineTweakerAPI.registerClass(MTMachineBuilder.class);
        System.out.println("[Modular Machinery] MineTweaker3 integration loaded");
    }

    public static ItemStack toStack(IItemStack iStack) {
        if (iStack == null) return null;
        Object internal = iStack.getInternal();
        if (internal instanceof ItemStack) {
            return ((ItemStack) internal).copy();
        }
        return null;
    }

    public static FluidStack toFluidStack(ILiquidStack iStack) {
        if (iStack == null) return null;
        Object internal = iStack.getInternal();
        if (internal instanceof FluidStack) {
            return ((FluidStack) internal).copy();
        }
        return null;
    }
}

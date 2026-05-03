package hellfirepvp.modularmachinery.common.integration.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import hellfirepvp.modularmachinery.common.crafting.*;
import hellfirepvp.modularmachinery.common.multiblock.DynamicMachine;
import hellfirepvp.modularmachinery.common.multiblock.MachineRegistry;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NEIRecipeHandler extends TemplateRecipeHandler {

    public class CachedMachineRecipe extends CachedRecipe {
        public List<PositionedStack> inputs = new ArrayList<PositionedStack>();
        public List<PositionedStack> outputs = new ArrayList<PositionedStack>();
        public List<String> fluidInputs = new ArrayList<String>();
        public List<String> fluidOutputs = new ArrayList<String>();
        public int energyPerTick = 0;
        public int duration = 0;
        public String machineName = "";
        public List<String> tooltips = new ArrayList<String>();

        public CachedMachineRecipe(MachineRecipe recipe) {
            this.duration = recipe.getTickTime();
            this.machineName = recipe.getMachineName();
            this.tooltips = recipe.getTooltipList();

            int inputX = 25;
            int inputY = 25;
            int outputX = 119;
            int outputY = 25;

            // Process item inputs
            List<RequirementItem> itemInputs = recipe.getItemRequirements(ComponentRequirement.IOType.INPUT);
            for (RequirementItem req : itemInputs) {
                if (req.getOreDictName() != null) {
                    List<ItemStack> ores = net.minecraftforge.oredict.OreDictionary.getOres(req.getOreDictName());
                    if (!ores.isEmpty()) {
                        inputs.add(new PositionedStack(ores, inputX, inputY));
                    }
                } else if (req.getRequiredItem() != null) {
                    inputs.add(new PositionedStack(req.getRequiredItem(), inputX, inputY));
                }
                inputX += 18;
                if (inputX > 80) {
                    inputX = 25;
                    inputY += 18;
                }
            }

            // Process item outputs
            List<RequirementItem> itemOutputs = recipe.getItemRequirements(ComponentRequirement.IOType.OUTPUT);
            for (RequirementItem req : itemOutputs) {
                if (req.getRequiredItem() != null) {
                    outputs.add(new PositionedStack(req.getRequiredItem(), outputX, outputY));
                }
                outputX += 18;
                if (outputX > 150) {
                    outputX = 119;
                    outputY += 18;
                }
            }

            // Process fluid inputs
            List<RequirementFluid> fluidInputsList = recipe.getFluidRequirements(ComponentRequirement.IOType.INPUT);
            for (RequirementFluid req : fluidInputsList) {
                FluidStack fluid = req.getRequiredFluid();
                if (fluid != null) {
                    fluidInputs.add(fluid.getFluid().getLocalizedName(fluid) + " x" + fluid.amount + "mB");
                }
            }

            // Process fluid outputs
            List<RequirementFluid> fluidOutputsList = recipe.getFluidRequirements(ComponentRequirement.IOType.OUTPUT);
            for (RequirementFluid req : fluidOutputsList) {
                FluidStack fluid = req.getRequiredFluid();
                if (fluid != null) {
                    fluidOutputs.add(fluid.getFluid().getLocalizedName(fluid) + " x" + fluid.amount + "mB");
                }
            }

            // Process energy
            List<RequirementEnergy> energyInputs = recipe.getEnergyRequirements(ComponentRequirement.IOType.INPUT);
            for (RequirementEnergy req : energyInputs) {
                energyPerTick += req.getEnergyPerTick();
            }
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return inputs;
        }

        @Override
        public PositionedStack getResult() {
            return outputs.isEmpty() ? null : outputs.get(0);
        }

        @Override
        public List<PositionedStack> getOtherStacks() {
            List<PositionedStack> other = new ArrayList<PositionedStack>();
            if (outputs.size() > 1) {
                other.addAll(outputs.subList(1, outputs.size()));
            }
            return other;
        }
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new Rectangle(84, 23, 24, 18), getRecipeId()));
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return null; // No specific GUI class needed
    }

    @Override
    public String getRecipeName() {
        return "Modular Machinery";
    }

    public String getRecipeId() {
        return "modularmachinery.recipe";
    }

    @Override
    public String getGuiTexture() {
        return "modularmachinery:textures/gui/nei_recipe.png";
    }

    public void loadCraftingRecipes(String outputId, Object... results) {
        if (outputId.equals(getRecipeId())) {
            for (List<MachineRecipe> recipes : RecipeRegistry.instance.getAllRecipes()) {
                for (MachineRecipe recipe : recipes) {
                    if (recipe.shouldLoadJEI()) {
                        arecipes.add(new CachedMachineRecipe(recipe));
                    }
                }
            }
        } else {
            super.loadCraftingRecipes(outputId, results);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        for (List<MachineRecipe> recipes : RecipeRegistry.instance.getAllRecipes()) {
            for (MachineRecipe recipe : recipes) {
                if (!recipe.shouldLoadJEI()) continue;

                List<RequirementItem> outputs = recipe.getItemRequirements(ComponentRequirement.IOType.OUTPUT);
                for (RequirementItem req : outputs) {
                    if (req.getRequiredItem() != null && NEIServerUtils.areStacksSameTypeCrafting(req.getRequiredItem(), result)) {
                        arecipes.add(new CachedMachineRecipe(recipe));
                        break;
                    }
                }
            }
        }
    }

    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if (inputId.equals("fuel")) {
            loadCraftingRecipes(getRecipeId());
        } else {
            super.loadUsageRecipes(inputId, ingredients);
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        for (List<MachineRecipe> recipes : RecipeRegistry.instance.getAllRecipes()) {
            for (MachineRecipe recipe : recipes) {
                if (!recipe.shouldLoadJEI()) continue;

                // Check if item is used as input
                List<RequirementItem> inputs = recipe.getItemRequirements(ComponentRequirement.IOType.INPUT);
                for (RequirementItem req : inputs) {
                    if (req.getRequiredItem() != null && NEIServerUtils.areStacksSameTypeCrafting(req.getRequiredItem(), ingredient)) {
                        arecipes.add(new CachedMachineRecipe(recipe));
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void drawExtras(int recipe) {
        CachedMachineRecipe cached = (CachedMachineRecipe) arecipes.get(recipe);

        // Draw duration
        GuiDraw.drawString(cached.duration + " ticks", 80, 0, 0x808080, false);

        // Draw machine name
        DynamicMachine machine = MachineRegistry.instance.getMachine(cached.machineName);
        String displayName = machine != null ? machine.getLocalizedName() : cached.machineName;
        GuiDraw.drawString(displayName, 5, 0, 0x404040, false);

        // Draw energy info
        if (cached.energyPerTick > 0) {
            GuiDraw.drawString(cached.energyPerTick + " RF/t", 5, 60, 0xFF8000, false);
        }

        // Draw fluid inputs
        int fluidY = 45;
        for (String fluid : cached.fluidInputs) {
            GuiDraw.drawString(fluid, 5, fluidY, 0x3030FF, false);
            fluidY += 10;
        }

        // Draw fluid outputs
        for (String fluid : cached.fluidOutputs) {
            GuiDraw.drawString(fluid, 119, fluidY, 0x3030FF, false);
            fluidY += 10;
        }

        // Draw tooltips
        int tooltipY = 70;
        for (String tooltip : cached.tooltips) {
            GuiDraw.drawString(tooltip, 5, tooltipY, 0x404040, false);
            tooltipY += 10;
        }
    }

    public boolean hasOverlay(GuiContainer gui, Container container, int recipe) {
        return false;
    }

    @Override
    public int recipiesPerPage() {
        return 2;
    }
}

package hellfirepvp.modularmachinery.common.crafting;

import com.google.gson.*;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import java.io.*;
import java.util.*;

public class RecipeLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static File configRecipeDir = null;

    public static void setConfigDirectory(File configDir) {
        configRecipeDir = new File(configDir, "modularmachinery/recipes");
        configRecipeDir.mkdirs();
        System.out.println("[Modular Machinery] Recipe config directory: " + configRecipeDir.getAbsolutePath());
    }

    public static void loadRecipes() {
        System.out.println("[Modular Machinery] Loading recipes...");
        System.out.println("[Modular Machinery] Config recipe dir: " + (configRecipeDir != null ? configRecipeDir.getAbsolutePath() : "null"));
        if (configRecipeDir != null) {
            System.out.println("[Modular Machinery] Config recipe dir exists: " + configRecipeDir.exists());
        }

        loadDefaultRecipes();

        // Load from config directory
        if (configRecipeDir != null && configRecipeDir.exists()) {
            File[] files = configRecipeDir.listFiles();
            if (files != null) {
                System.out.println("[Modular Machinery] Found " + files.length + " recipe files in config");
                for (File file : files) {
                    if (file.getName().endsWith(".json")) {
                        System.out.println("[Modular Machinery] Loading recipe file: " + file.getName());
                        try {
                            loadRecipeFile(file);
                        } catch (Exception e) {
                            System.err.println("[Modular Machinery] Failed to load recipe: " + file.getName());
                            e.printStackTrace();
                        }
                    }
                }
            }
        } else {
            System.out.println("[Modular Machinery] No recipe config directory found or dir doesn't exist");
        }

        // Print summary
        System.out.println("[Modular Machinery] Recipe loading complete. Registered recipes:");
        for (java.util.Map.Entry<String, java.util.List<MachineRecipe>> entry : RecipeRegistry.instance.getAllRecipesAsMap().entrySet()) {
            System.out.println("[Modular Machinery]   Machine: " + entry.getKey() + " - " + entry.getValue().size() + " recipes");
            for (MachineRecipe r : entry.getValue()) {
                System.out.println("[Modular Machinery]     - " + r.getRegistryName() + " (time=" + r.getTickTime() + ")");
            }
        }
    }

    private static void loadDefaultRecipes() {
        // Example: grass -> dirt centrifuge (no RF required)
        List<ComponentRequirement> reqs = new ArrayList<ComponentRequirement>();
        reqs.add(new RequirementItem(ComponentRequirement.IOType.INPUT,
            new ItemStack(Block.getBlockFromName("minecraft:grass"), 1)));
        reqs.add(new RequirementItem(ComponentRequirement.IOType.OUTPUT,
            new ItemStack(Block.getBlockFromName("minecraft:dirt"), 1)));
        reqs.add(new RequirementItem(ComponentRequirement.IOType.OUTPUT,
            new ItemStack((Item)Item.itemRegistry.getObject("minecraft:wheat_seeds"), 1), 0.7f));

        MachineRecipe recipe = new MachineRecipe("iron_centrifuge", "iron_centrifuge_grass_to_dirt", 120, reqs);
        recipe.setPriority(0);
        RecipeRegistry.instance.registerRecipe(recipe);

        // Example: cobblestone -> gravel (no RF required)
        List<ComponentRequirement> reqs2 = new ArrayList<ComponentRequirement>();
        reqs2.add(new RequirementItem(ComponentRequirement.IOType.INPUT,
            new ItemStack(Block.getBlockFromName("minecraft:cobblestone"), 1)));
        reqs2.add(new RequirementItem(ComponentRequirement.IOType.OUTPUT,
            new ItemStack(Block.getBlockFromName("minecraft:gravel"), 1)));

        MachineRecipe recipe2 = new MachineRecipe("iron_centrifuge", "iron_centrifuge_cobble_to_gravel", 100, reqs2);
        recipe2.setPriority(0);
        RecipeRegistry.instance.registerRecipe(recipe2);

        // Example: ore dict recipe - any iron ingot -> iron block (no RF required)
        List<ComponentRequirement> reqs3 = new ArrayList<ComponentRequirement>();
        reqs3.add(new RequirementItem(ComponentRequirement.IOType.INPUT, "ingotIron", 9));
        reqs3.add(new RequirementItem(ComponentRequirement.IOType.OUTPUT,
            new ItemStack(Block.getBlockFromName("minecraft:iron_block"), 1)));

        MachineRecipe recipe3 = new MachineRecipe("iron_centrifuge", "iron_centrifuge_iron_compress", 200, reqs3);
        recipe3.setPriority(1);
        recipe3.addTooltip("Compresses 9 iron ingots into an iron block");
        RecipeRegistry.instance.registerRecipe(recipe3);

        // Example: catalyst recipe - diamond catalyst doubles output (no RF required)
        List<ComponentRequirement> reqs4 = new ArrayList<ComponentRequirement>();
        reqs4.add(new RequirementItem(ComponentRequirement.IOType.INPUT,
            new ItemStack(Block.getBlockFromName("minecraft:cobblestone"), 1)));
        reqs4.add(new RequirementItem(ComponentRequirement.IOType.OUTPUT,
            new ItemStack(Block.getBlockFromName("minecraft:gravel"), 2)));

        // Add diamond as catalyst (not consumed, provides bonus)
        RequirementCatalyst catalyst = new RequirementCatalyst(
            new ItemStack((Item)Item.itemRegistry.getObject("minecraft:diamond"), 1));
        catalyst.setDurationMultiplier(0.5f); // 2x speed with diamond
        reqs4.add(catalyst);

        MachineRecipe recipe4 = new MachineRecipe("iron_centrifuge", "iron_centrifuge_fast_cobble", 50, reqs4);
        recipe4.setPriority(2);
        RecipeRegistry.instance.registerRecipe(recipe4);

        System.out.println("[Modular Machinery] Loaded default recipes (no RF required)");
    }

    private static void loadRecipeFile(File file) throws Exception {
        Reader reader = new FileReader(file);
        JsonObject obj = GSON.fromJson(reader, JsonObject.class);
        reader.close();

        String machine = obj.get("machine").getAsString();
        String registryName = obj.get("registryName").getAsString();
        int recipeTime = obj.get("recipeTime").getAsInt();

        List<ComponentRequirement> requirements = new ArrayList<ComponentRequirement>();
        JsonArray reqs = obj.getAsJsonArray("requirements");

        for (JsonElement reqElem : reqs) {
            JsonObject reqObj = reqElem.getAsJsonObject();
            String type = reqObj.get("type").getAsString();
            String ioType = reqObj.get("io-type").getAsString();
            ComponentRequirement.IOType io = ioType.equals("input") ? ComponentRequirement.IOType.INPUT : ComponentRequirement.IOType.OUTPUT;

            if (type.equals("modularmachinery:item")) {
                String itemName = reqObj.get("item").getAsString();
                int amount = reqObj.has("amount") ? reqObj.get("amount").getAsInt() : 1;
                float chance = reqObj.has("chance") ? reqObj.get("chance").getAsFloat() : 1.0f;
                boolean matchNBT = reqObj.has("matchNBT") ? reqObj.get("matchNBT").getAsBoolean() : true;
                boolean isFuel = reqObj.has("isFuel") ? reqObj.get("isFuel").getAsBoolean() : false;

                RequirementItem itemReq;
                if (itemName.startsWith("ore:")) {
                    // Ore dictionary support: "ore:ingotIron"
                    String oreName = itemName.substring(4);
                    itemReq = new RequirementItem(io, oreName, amount);
                } else {
                    ItemStack stack = parseItemStack(itemName, amount, reqObj);
                    if (stack != null) {
                        itemReq = new RequirementItem(io, stack, chance);
                    } else {
                        continue;
                    }
                }
                itemReq.setMatchNBT(matchNBT);
                itemReq.setFuel(isFuel);
                requirements.add(itemReq);

            } else if (type.equals("modularmachinery:fluid")) {
                String fluidName = reqObj.get("fluid").getAsString();
                int amount = reqObj.has("amount") ? reqObj.get("amount").getAsInt() : 1000;

                FluidStack fluid = FluidRegistry.getFluidStack(fluidName, amount);
                if (fluid != null) {
                    requirements.add(new RequirementFluid(io, fluid));
                }

            } else if (type.equals("modularmachinery:fluid_per_tick")) {
                String fluidName = reqObj.get("fluid").getAsString();
                int amount = reqObj.has("amount") ? reqObj.get("amount").getAsInt() : 1;

                FluidStack fluid = FluidRegistry.getFluidStack(fluidName, amount);
                if (fluid != null) {
                    requirements.add(new RequirementFluidPerTick(io, fluid));
                }

            } else if (type.equals("modularmachinery:energy")) {
                int energyPerTick = reqObj.get("energyPerTick").getAsInt();
                requirements.add(new RequirementEnergy(io, energyPerTick));

            } else if (type.equals("modularmachinery:ingredient_array")) {
                JsonArray alts = reqObj.getAsJsonArray("alternatives");
                List<ItemStack> alternatives = new ArrayList<ItemStack>();
                for (JsonElement altElem : alts) {
                    JsonObject altObj = altElem.getAsJsonObject();
                    String itemName = altObj.get("item").getAsString();
                    int amount = altObj.has("amount") ? altObj.get("amount").getAsInt() : 1;
                    ItemStack stack = parseItemStack(itemName, amount, altObj);
                    if (stack != null) alternatives.add(stack);
                }
                if (!alternatives.isEmpty()) {
                    RequirementIngredientArray arrayReq = new RequirementIngredientArray(io, alternatives);
                    // Set chances if specified
                    for (int i = 0; i < alts.size(); i++) {
                        JsonObject altObj = alts.get(i).getAsJsonObject();
                        if (altObj.has("chance")) {
                            arrayReq.setChance(i, altObj.get("chance").getAsFloat());
                        }
                    }
                    requirements.add(arrayReq);
                }

            } else if (type.equals("modularmachinery:catalyst")) {
                String itemName = reqObj.get("item").getAsString();
                int amount = reqObj.has("amount") ? reqObj.get("amount").getAsInt() : 1;
                ItemStack stack = parseItemStack(itemName, amount, reqObj);
                if (stack != null) {
                    RequirementCatalyst catalyst = new RequirementCatalyst(stack);
                    if (reqObj.has("durationMultiplier"))
                        catalyst.setDurationMultiplier(reqObj.get("durationMultiplier").getAsFloat());
                    if (reqObj.has("energyMultiplier"))
                        catalyst.setEnergyMultiplier(reqObj.get("energyMultiplier").getAsFloat());
                    if (reqObj.has("chanceBonus"))
                        catalyst.setChanceBonus(reqObj.get("chanceBonus").getAsFloat());
                    requirements.add(catalyst);
                }
            }
        }

        MachineRecipe recipe = new MachineRecipe(machine, registryName, recipeTime, requirements);

        // Set optional properties
        if (obj.has("priority")) recipe.setPriority(obj.get("priority").getAsInt());
        if (obj.has("loadJEI")) recipe.setLoadJEI(obj.get("loadJEI").getAsBoolean());
        if (obj.has("tooltips")) {
            JsonArray tooltips = obj.getAsJsonArray("tooltips");
            for (JsonElement t : tooltips) recipe.addTooltip(t.getAsString());
        }

        RecipeRegistry.instance.registerRecipe(recipe);
    }

    private static ItemStack parseItemStack(String name, int amount, JsonObject obj) {
        String itemName;
        int meta = 0;
        if (name.contains("@")) {
            String[] parts = name.split("@");
            itemName = parts[0];
            meta = Integer.parseInt(parts[1]);
        } else {
            itemName = name;
        }

        Item item = (Item) Item.itemRegistry.getObject(itemName);
        if (item != null) {
            ItemStack stack = new ItemStack(item, amount, meta);
            // Apply NBT if specified
            if (obj != null && obj.has("nbt")) {
                try {
                    String nbtString = obj.get("nbt").getAsString();
                    NBTTagCompound nbt = (NBTTagCompound) JsonToNBT.func_150315_a(nbtString);
                    stack.setTagCompound(nbt);
                } catch (Exception e) {
                    System.err.println("[Modular Machinery] Failed to parse NBT for " + itemName);
                }
            }
            return stack;
        }
        return null;
    }
}

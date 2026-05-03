package hellfirepvp.modularmachinery.common.multiblock;

import com.google.gson.*;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.block.Block;

import java.io.*;
import java.util.*;

public class MachineLoader {
    private static Map<String, List<String>> variables = new HashMap<String, List<String>>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void preloadMachines(FMLPreInitializationEvent event) {
        // Load from mod's config directory
        File configDir = event.getModConfigurationDirectory();
        File machineDir = new File(configDir, "modularmachinery/machines");
        File recipeDir = new File(configDir, "modularmachinery/recipes");
        File varDir = new File(configDir, "modularmachinery/variables");

        machineDir.mkdirs();
        recipeDir.mkdirs();
        varDir.mkdirs();

        System.out.println("[Modular Machinery] Config directory: " + configDir.getAbsolutePath());
        System.out.println("[Modular Machinery] Machines directory: " + machineDir.getAbsolutePath());
        System.out.println("[Modular Machinery] Machines directory exists: " + machineDir.exists());
        if (machineDir.exists()) {
            File[] files = machineDir.listFiles();
            System.out.println("[Modular Machinery] Found " + (files != null ? files.length : 0) + " machine files");
        }

        // Load default variables FIRST (before any machines)
        loadDefaultVariables();

        // Load custom variables from config (can override defaults)
        loadVariables(varDir);

        // Load default machines from mod resources
        loadDefaultMachines();

        // Load machines from JSON files in config directory (can override defaults)
        loadMachinesFromDir(machineDir);

        // Load default recipes
        loadDefaultRecipes();
    }

    private static void loadVariables(File dir) {
        System.out.println("[Modular Machinery] Loading variables from: " + dir.getAbsolutePath());
        if (!dir.exists()) {
            System.out.println("[Modular Machinery] Variables directory does not exist!");
            return;
        }
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            System.out.println("[Modular Machinery] No variable files found in directory");
            return;
        }
        System.out.println("[Modular Machinery] Found " + files.length + " variable files");
        for (File file : files) {
            if (file.getName().endsWith(".json")) {
                System.out.println("[Modular Machinery] Loading variable file: " + file.getName());
                try {
                    Reader reader = new FileReader(file);
                    JsonObject obj = GSON.fromJson(reader, JsonObject.class);
                    reader.close();
                    for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                        List<String> blockNames = new ArrayList<String>();
                        for (JsonElement e : entry.getValue().getAsJsonArray()) {
                            blockNames.add(e.getAsString());
                        }
                        variables.put(entry.getKey(), blockNames);
                        System.out.println("[Modular Machinery] Loaded variable: " + entry.getKey() + " (" + blockNames.size() + " blocks)");
                    }
                } catch (Exception e) {
                    System.err.println("[Modular Machinery] Failed to load variable file: " + file.getName());
                    e.printStackTrace();
                }
            }
        }
    }

    private static void loadDefaultVariables() {
        // Hardcoded default variables
        List<String> casingsAll = new ArrayList<String>();
        casingsAll.add("modularmachinery:casing@0");
        casingsAll.add("modularmachinery:casing@1");
        casingsAll.add("modularmachinery:itembus@0");
        casingsAll.add("modularmachinery:itembus@1");
        casingsAll.add("modularmachinery:fluidbus@0");
        casingsAll.add("modularmachinery:fluidbus@1");
        casingsAll.add("modularmachinery:energybus@0");
        casingsAll.add("modularmachinery:energybus@1");
        variables.put("casings_all", casingsAll);

        List<String> casingsOnly = new ArrayList<String>();
        casingsOnly.add("modularmachinery:casing@0");
        casingsOnly.add("modularmachinery:casing@1");
        variables.put("casings_decorative", casingsOnly);
    }

    private static void loadMachinesFromDir(File dir) {
        System.out.println("[Modular Machinery] Loading machines from: " + dir.getAbsolutePath());
        if (!dir.exists()) {
            System.out.println("[Modular Machinery] Machines directory does not exist!");
            return;
        }
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            System.out.println("[Modular Machinery] No machine files found in directory");
            return;
        }
        System.out.println("[Modular Machinery] Found " + files.length + " files in machines directory");
        for (File file : files) {
            if (file.getName().endsWith(".json")) {
                System.out.println("[Modular Machinery] Loading machine file: " + file.getName());
                try {
                    Reader reader = new FileReader(file);
                    JsonObject obj = GSON.fromJson(reader, JsonObject.class);
                    reader.close();
                    DynamicMachine machine = parseMachine(obj);
                    if (machine != null) {
                        MachineRegistry.instance.registerMachine(machine);
                        System.out.println("[Modular Machinery] Loaded machine: " + machine.getRegistryName() + " (" + machine.getPattern().getPositionCount() + " parts)");
                    }
                } catch (Exception e) {
                    System.err.println("[Modular Machinery] Failed to load machine: " + file.getName());
                    e.printStackTrace();
                }
            }
        }
    }

    private static void loadDefaultMachines() {
        // Example iron centrifuge machine
        DynamicMachine centrifuge = createIronCentrifuge();
        MachineRegistry.instance.registerMachine(centrifuge);
        System.out.println("[Modular Machinery] Loaded default machine: iron_centrifuge");
    }

    private static void loadDefaultRecipes() {
        // Default recipes are loaded by RecipeLoader
    }

    private static DynamicMachine createIronCentrifuge() {
        TaggedBlockArray pattern = new TaggedBlockArray();

        // Bottom layer (y=-1): 3x3 of casings
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                TaggedBlockArray.BlockInfo info = new TaggedBlockArray.BlockInfo();
                // Accept any of our casing/bus blocks
                addModBlocks(info);
                pattern.addPosition(x, -1, z, info);
            }
        }

        // Middle layer (y=0): edges are iron blocks, center is air
        // Corners
        for (int x = -1; x <= 1; x += 2) {
            for (int z = -1; z <= 1; z += 2) {
                TaggedBlockArray.BlockInfo info = new TaggedBlockArray.BlockInfo();
                info.addBlock(Block.getBlockFromName("minecraft:iron_block"));
                pattern.addPosition(x, 0, z, info);
            }
        }
        // Center of edges
        TaggedBlockArray.BlockInfo ironBars = new TaggedBlockArray.BlockInfo();
        ironBars.addBlock(Block.getBlockFromName("minecraft:iron_bars"));
        pattern.addPosition(-1, 0, 0, ironBars);
        pattern.addPosition(1, 0, 0, ironBars);
        pattern.addPosition(0, 0, -1, ironBars);
        pattern.addPosition(0, 0, 1, ironBars);

        // Top layer (y=1): same as bottom but with glass in center
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) {
                    TaggedBlockArray.BlockInfo glass = new TaggedBlockArray.BlockInfo();
                    glass.addBlock(Block.getBlockFromName("minecraft:glass"));
                    pattern.addPosition(x, 1, z, glass);
                } else {
                    TaggedBlockArray.BlockInfo info = new TaggedBlockArray.BlockInfo();
                    info.addBlock(Block.getBlockFromName("minecraft:iron_block"));
                    pattern.addPosition(x, 1, z, info);
                }
            }
        }

        return new DynamicMachine("iron_centrifuge", "Iron Reinforced Centrifuge", pattern);
    }

    private static void addModBlocks(TaggedBlockArray.BlockInfo info) {
        // Add all our machine blocks as valid
        info.addBlock(Block.getBlockFromName("modularmachinery:casing"), 0);
        info.addBlock(Block.getBlockFromName("modularmachinery:casing"), 1);
        info.addBlock(Block.getBlockFromName("modularmachinery:itembus"), 0);
        info.addBlock(Block.getBlockFromName("modularmachinery:itembus"), 1);
        info.addBlock(Block.getBlockFromName("modularmachinery:fluidbus"), 0);
        info.addBlock(Block.getBlockFromName("modularmachinery:fluidbus"), 1);
        info.addBlock(Block.getBlockFromName("modularmachinery:energybus"), 0);
        info.addBlock(Block.getBlockFromName("modularmachinery:energybus"), 1);
    }

    public static DynamicMachine parseMachine(JsonObject obj) {
        String registryName = obj.get("registryname").getAsString();
        String localizedName = obj.get("localizedname").getAsString();

        TaggedBlockArray pattern = new TaggedBlockArray();
        JsonArray parts = obj.getAsJsonArray("parts");

        for (JsonElement partElem : parts) {
            JsonObject part = partElem.getAsJsonObject();
            int x = part.get("x").getAsInt();
            int y = part.get("y").getAsInt();
            int z = part.get("z").getAsInt();
            String elements = part.get("elements").getAsString();

            TaggedBlockArray.BlockInfo info = resolveElements(elements);
            pattern.addPosition(x, y, z, info);
        }

        return new DynamicMachine(registryName, localizedName, pattern);
    }

    private static TaggedBlockArray.BlockInfo resolveElements(String elements) {
        TaggedBlockArray.BlockInfo info = new TaggedBlockArray.BlockInfo();

        // Check if it's a variable reference
        if (variables.containsKey(elements)) {
            for (String blockStr : variables.get(elements)) {
                addBlockFromString(info, blockStr);
            }
            return info;
        }

        // Otherwise treat as a single block name
        addBlockFromString(info, elements);
        return info;
    }

    private static void addBlockFromString(TaggedBlockArray.BlockInfo info, String blockStr) {
        // Format: "modid:name@meta" or "modid:name"
        String blockName;
        int meta = -1;
        if (blockStr.contains("@")) {
            String[] parts = blockStr.split("@");
            blockName = parts[0];
            meta = Integer.parseInt(parts[1]);
        } else {
            blockName = blockStr;
        }

        Block block = Block.getBlockFromName(blockName);
        if (block != null) {
            info.addBlock(block, meta);
        }
    }

    public static Map<String, List<String>> getVariables() {
        return variables;
    }
}

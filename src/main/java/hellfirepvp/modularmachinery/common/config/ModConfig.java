package hellfirepvp.modularmachinery.common.config;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class ModConfig {
    private static Configuration config;

    // General
    public static boolean enableSecuritySystem = false;
    public static boolean controllerOutputComparatorSignal = true;
    public static int structureCheckInterval = 20;
    public static int recipeSearchInterval = 10;

    // Machine defaults
    public static int defaultMaxParallelism = 1;
    public static boolean defaultHideComponentsWhenFormed = false;

    // Performance
    public static boolean enableAsyncRecipeSearch = false;
    public static int maxRecipesPerMachine = 1000;

    public static void init(File configFile) {
        config = new Configuration(configFile);
        config.load();
        syncConfig();
    }

    public static void syncConfig() {
        // General
        enableSecuritySystem = config.get("general", "enableSecuritySystem", false,
            "Enable owner-based security system for machines").getBoolean();
        controllerOutputComparatorSignal = config.get("general", "controllerOutputComparatorSignal", true,
            "Controllers output comparator signal based on working state").getBoolean();
        structureCheckInterval = config.get("general", "structureCheckInterval", 20,
            "Ticks between structure integrity checks", 5, 200).getInt();
        recipeSearchInterval = config.get("general", "recipeSearchInterval", 10,
            "Ticks between recipe searches when idle", 1, 100).getInt();

        // Machine defaults
        defaultMaxParallelism = config.get("machines", "defaultMaxParallelism", 1,
            "Default max parallelism for machines", 1, 2048).getInt();
        defaultHideComponentsWhenFormed = config.get("machines", "defaultHideComponentsWhenFormed", false,
            "Hide component block models when machine is formed").getBoolean();

        // Performance
        enableAsyncRecipeSearch = config.get("performance", "enableAsyncRecipeSearch", false,
            "Enable asynchronous recipe searching (experimental)").getBoolean();
        maxRecipesPerMachine = config.get("performance", "maxRecipesPerMachine", 1000,
            "Maximum number of recipes per machine type", 100, 10000).getInt();

        if (config.hasChanged()) config.save();
    }
}

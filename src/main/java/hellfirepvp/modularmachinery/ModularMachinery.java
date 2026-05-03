package hellfirepvp.modularmachinery;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import hellfirepvp.modularmachinery.common.blocks.*;
import hellfirepvp.modularmachinery.common.config.ModConfig;
import hellfirepvp.modularmachinery.common.GuiHandler;
import hellfirepvp.modularmachinery.common.multiblock.MachineLoader;
import hellfirepvp.modularmachinery.common.multiblock.MachineRegistry;
import hellfirepvp.modularmachinery.common.crafting.RecipeLoader;
import hellfirepvp.modularmachinery.common.tiles.*;
import net.minecraft.creativetab.CreativeTabs;

@Mod(modid = ModularMachinery.MODID, name = ModularMachinery.NAME, version = ModularMachinery.VERSION)
public class ModularMachinery {

    public static final String MODID = "modularmachinery";
    public static final String NAME = "Modular Machinery";
    public static final String VERSION = "${version}";

    @Mod.Instance(MODID)
    public static ModularMachinery instance;

    public static org.apache.logging.log4j.Logger logger;
    public static CreativeTabs creativeTab;

    // Blocks
    public static BlockController blockController;
    public static BlockFactoryController blockFactoryController;
    public static BlockCasing blockCasing;
    public static BlockItemBus blockItemBus;
    public static BlockFluidBus blockFluidBus;
    public static BlockEnergyBus blockEnergyBus;
    public static BlockSmartInterface blockSmartInterface;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();

        // Load config
        ModConfig.init(event.getSuggestedConfigurationFile());

        // Set recipe config directory
        RecipeLoader.setConfigDirectory(event.getModConfigurationDirectory());

        creativeTab = new CreativeTabs("modularmachinery") {
            @Override
            public net.minecraft.item.Item getTabIconItem() {
                return net.minecraft.item.Item.getItemFromBlock(blockController);
            }
        };

        // Register blocks
        blockController = new BlockController();
        blockFactoryController = new BlockFactoryController();
        blockCasing = new BlockCasing();
        blockItemBus = new BlockItemBus();
        blockFluidBus = new BlockFluidBus();
        blockEnergyBus = new BlockEnergyBus();
        blockSmartInterface = new BlockSmartInterface();

        // Register tile entities
        GameRegistry.registerTileEntity(TileController.class, MODID + ":Controller");
        GameRegistry.registerTileEntity(TileFactoryController.class, MODID + ":FactoryController");
        GameRegistry.registerTileEntity(TileCasing.class, MODID + ":Casing");
        GameRegistry.registerTileEntity(TileItemBus.class, MODID + ":ItemBus");
        GameRegistry.registerTileEntity(TileFluidBus.class, MODID + ":FluidBus");
        GameRegistry.registerTileEntity(TileEnergyBus.class, MODID + ":EnergyBus");
        GameRegistry.registerTileEntity(TileSmartInterface.class, MODID + ":SmartInterface");

        // Load machine definitions from JSON
        MachineLoader.preloadMachines(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Register GUI handler for controller and bus GUIs
        GuiHandler.register();

        // Load recipes after all mods are loaded
        MachineRegistry.instance.registerAllMachines();
        RecipeLoader.loadRecipes();

        // Register MineTweaker3 integration if present
        try {
            Class.forName("minetweaker.MineTweakerAPI");
            Class.forName("hellfirepvp.modularmachinery.common.integration.minetweaker.MTHelper")
                .getMethod("init")
                .invoke(null);
        } catch (Exception e) {
            // MineTweaker3 not present, skip integration
        }
    }
}

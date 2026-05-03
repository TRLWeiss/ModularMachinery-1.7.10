package hellfirepvp.modularmachinery.common;

import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.client.gui.GuiMachineController;
import hellfirepvp.modularmachinery.common.container.ContainerMachineController;
import hellfirepvp.modularmachinery.common.tiles.TileController;
import hellfirepvp.modularmachinery.common.tiles.TileItemBus;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.NetworkRegistry;

public class GuiHandler implements IGuiHandler {

    public static final int GUI_CONTROLLER = 0;
    public static final int GUI_ITEM_BUS = 1;

    public static void register() {
        NetworkRegistry.INSTANCE.registerGuiHandler(ModularMachinery.instance, new GuiHandler());
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        switch (id) {
            case GUI_CONTROLLER:
                if (te instanceof TileController) {
                    return new ContainerMachineController(player.inventory, (TileController) te);
                }
                break;
            case GUI_ITEM_BUS:
                if (te instanceof TileItemBus) {
                    return new ContainerChest(player.inventory, (TileItemBus) te);
                }
                break;
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        switch (id) {
            case GUI_CONTROLLER:
                if (te instanceof TileController) {
                    return new GuiMachineController(player.inventory, (TileController) te);
                }
                break;
            case GUI_ITEM_BUS:
                if (te instanceof TileItemBus) {
                    return new net.minecraft.client.gui.inventory.GuiChest(player.inventory, (TileItemBus) te);
                }
                break;
        }
        return null;
    }
}

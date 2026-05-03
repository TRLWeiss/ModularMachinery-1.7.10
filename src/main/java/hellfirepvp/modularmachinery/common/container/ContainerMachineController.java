package hellfirepvp.modularmachinery.common.container;

import hellfirepvp.modularmachinery.common.tiles.TileController;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

public class ContainerMachineController extends Container {
    private TileController controller;

    public ContainerMachineController(InventoryPlayer playerInventory, TileController controller) {
        this.controller = controller;

        // Player inventory (3 rows of 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Player hotbar
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return controller.getWorldObj().getTileEntity(controller.xCoord, controller.yCoord, controller.zCoord) == controller
            && player.getDistanceSq(controller.xCoord + 0.5, controller.yCoord + 0.5, controller.zCoord + 0.5) <= 64.0;
    }

    public TileController getController() {
        return controller;
    }
}

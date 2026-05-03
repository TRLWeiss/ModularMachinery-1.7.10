package hellfirepvp.modularmachinery.client.gui;

import hellfirepvp.modularmachinery.common.container.ContainerMachineController;
import hellfirepvp.modularmachinery.common.tiles.TileController;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiMachineController extends GuiContainer {
    private static final ResourceLocation TEXTURE = new ResourceLocation("modularmachinery", "textures/gui/controller.png");
    private TileController controller;

    public GuiMachineController(InventoryPlayer playerInventory, TileController controller) {
        super(new ContainerMachineController(playerInventory, controller));
        this.controller = controller;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(TEXTURE);
        int x = (width - xSize) / 2;
        int y = (height - ySize) / 2;
        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);

        // Draw progress arrow
        if (controller.isFormed() && controller.getTotalProgress() > 0) {
            int progress = controller.getProgress();
            int total = controller.getTotalProgress();
            int arrowWidth = (int) ((float) progress / total * 24);
            drawTexturedModalRect(x + 79, y + 34, 176, 0, arrowWidth, 17);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String machineName = controller.isFormed() ? controller.getMachineName() : "No Machine";
        fontRendererObj.drawString(machineName, 8, 6, 4210752);
        fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 96 + 2, 4210752);

        // Show recipe progress info on hover
        if (controller.isFormed() && controller.getTotalProgress() > 0) {
            String progressText = controller.getProgress() + " / " + controller.getTotalProgress() + " ticks";
            fontRendererObj.drawString(progressText, 8, 50, 4210752);
        }
    }
}

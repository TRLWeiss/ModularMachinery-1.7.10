package hellfirepvp.modularmachinery.common.tiles;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileItemBus extends TileEntity implements IInventory, ISidedInventory {
    private static final int SLOTS = 9;
    private ItemStack[] inventory = new ItemStack[SLOTS];
    private boolean isOutput;
    private boolean formed = false;
    private TileController controller = null;

    public TileItemBus() { this(false); }

    public TileItemBus(boolean isOutput) {
        this.isOutput = isOutput;
    }

    public boolean isOutput() { return isOutput; }
    public boolean isFormed() { return formed; }

    public void setFormed(boolean formed, TileController controller) {
        this.formed = formed;
        this.controller = controller;
    }

    public TileController getController() { return controller; }

    // IInventory
    @Override public int getSizeInventory() { return SLOTS; }
    @Override public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < SLOTS ? inventory[slot] : null; }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (inventory[slot] != null) {
            ItemStack stack;
            if (inventory[slot].stackSize <= amount) {
                stack = inventory[slot];
                inventory[slot] = null;
            } else {
                stack = inventory[slot].splitStack(amount);
                if (inventory[slot].stackSize == 0) inventory[slot] = null;
            }
            markDirty();
            return stack;
        }
        return null;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (inventory[slot] != null) {
            ItemStack stack = inventory[slot];
            inventory[slot] = null;
            return stack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        inventory[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        markDirty();
    }

    @Override public String getInventoryName() { return isOutput ? "Item Output Bus" : "Item Input Bus"; }
    @Override public boolean hasCustomInventoryName() { return false; }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUseableByPlayer(EntityPlayer player) { return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this && player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= 64.0; }
    @Override public void openInventory() {}
    @Override public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        // Input bus accepts items; output bus only allows extraction
        return !isOutput;
    }

    // ISidedInventory
    private static final int[] SLOTS_ALL = {0, 1, 2, 3, 4, 5};

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return SLOTS_ALL;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return !isOutput && isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return isOutput;
    }

    // Helper methods for recipe system
    public ItemStack findItem(ItemStack target) {
        for (int i = 0; i < SLOTS; i++) {
            if (inventory[i] != null && inventory[i].isItemEqual(target) && ItemStack.areItemStackTagsEqual(inventory[i], target)) {
                return inventory[i];
            }
        }
        return null;
    }

    public boolean consumeItem(ItemStack target, int amount) {
        int remaining = amount;
        for (int i = 0; i < SLOTS && remaining > 0; i++) {
            if (inventory[i] != null && inventory[i].isItemEqual(target) && ItemStack.areItemStackTagsEqual(inventory[i], target)) {
                int take = Math.min(remaining, inventory[i].stackSize);
                inventory[i].stackSize -= take;
                remaining -= take;
                if (inventory[i].stackSize <= 0) inventory[i] = null;
            }
        }
        markDirty();
        return remaining <= 0;
    }

    public boolean addItem(ItemStack stack) {
        ItemStack remaining = stack.copy();
        // First try to merge with existing stacks
        for (int i = 0; i < SLOTS && remaining.stackSize > 0; i++) {
            if (inventory[i] != null && inventory[i].isItemEqual(remaining) && ItemStack.areItemStackTagsEqual(inventory[i], remaining)) {
                int space = getInventoryStackLimit() - inventory[i].stackSize;
                int add = Math.min(space, remaining.stackSize);
                inventory[i].stackSize += add;
                remaining.stackSize -= add;
            }
        }
        // Then try empty slots
        for (int i = 0; i < SLOTS && remaining.stackSize > 0; i++) {
            if (inventory[i] == null) {
                inventory[i] = remaining.copy();
                remaining.stackSize = 0;
            }
        }
        markDirty();
        return remaining.stackSize <= 0;
    }

    // NBT
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        isOutput = nbt.getBoolean("IsOutput");
        formed = nbt.getBoolean("Formed");
        NBTTagList list = nbt.getTagList("Items", 10);
        inventory = new ItemStack[SLOTS];
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound itemTag = list.getCompoundTagAt(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot >= 0 && slot < SLOTS) {
                inventory[slot] = ItemStack.loadItemStackFromNBT(itemTag);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("IsOutput", isOutput);
        nbt.setBoolean("Formed", formed);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < SLOTS; i++) {
            if (inventory[i] != null) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) i);
                inventory[i].writeToNBT(itemTag);
                list.appendTag(itemTag);
            }
        }
        nbt.setTag("Items", list);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readFromNBT(pkt.func_148857_g());
    }
}

package hellfirepvp.modularmachinery.common.tiles;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEnergyBus extends TileEntity implements IEnergyReceiver {
    private EnergyStorage storage = new EnergyStorage(100000, 10000);
    private boolean isOutput;
    private boolean formed = false;
    private TileController controller = null;

    public TileEnergyBus() { this(false); }

    public TileEnergyBus(boolean isOutput) {
        this.isOutput = isOutput;
    }

    public boolean isOutput() { return isOutput; }
    public boolean isFormed() { return formed; }
    public EnergyStorage getStorage() { return storage; }

    public void setFormed(boolean formed, TileController controller) {
        this.formed = formed;
        this.controller = controller;
    }

    public TileController getController() { return controller; }

    // IEnergyReceiver
    @Override
    public boolean canConnectEnergy(ForgeDirection from) {
        return formed; // Only connect when part of a multiblock
    }

    @Override
    public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
        if (isOutput) return 0; // Output bus doesn't receive energy
        return storage.receiveEnergy(maxReceive, simulate);
    }

    public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
        if (!isOutput) return 0; // Input bus doesn't extract energy
        return storage.extractEnergy(maxExtract, simulate);
    }

    @Override
    public int getEnergyStored(ForgeDirection from) {
        return storage.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored(ForgeDirection from) {
        return storage.getMaxEnergyStored();
    }

    // Helper methods for recipe system
    public boolean hasEnergy(int amount) {
        return storage.getEnergyStored() >= amount;
    }

    public boolean consumeEnergy(int amount) {
        if (storage.getEnergyStored() >= amount) {
            storage.extractEnergy(amount, false);
            return true;
        }
        return false;
    }

    // NBT
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        isOutput = nbt.getBoolean("IsOutput");
        formed = nbt.getBoolean("Formed");
        storage.readFromNBT(nbt.getCompoundTag("Energy"));
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("IsOutput", isOutput);
        nbt.setBoolean("Formed", formed);
        NBTTagCompound energyTag = new NBTTagCompound();
        storage.writeToNBT(energyTag);
        nbt.setTag("Energy", energyTag);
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

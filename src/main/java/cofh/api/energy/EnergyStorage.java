package cofh.api.energy;

import net.minecraft.nbt.NBTTagCompound;

public class EnergyStorage {
    protected int energy;
    protected int capacity;
    protected int maxReceive;
    protected int maxExtract;

    public EnergyStorage(int capacity) {
        this(capacity, capacity, capacity);
    }

    public EnergyStorage(int capacity, int maxTransfer) {
        this(capacity, maxTransfer, maxTransfer);
    }

    public EnergyStorage(int capacity, int maxReceive, int maxExtract) {
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }

    public EnergyStorage readFromNBT(NBTTagCompound nbt) {
        this.energy = nbt.getInteger("Energy");
        if (energy > capacity) energy = capacity;
        return this;
    }

    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger("Energy", energy);
        return nbt;
    }

    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setMaxTransfer(int maxTransfer) { setMaxReceive(maxTransfer); setMaxExtract(maxTransfer); }
    public void setMaxReceive(int maxReceive) { this.maxReceive = maxReceive; }
    public void setMaxExtract(int maxExtract) { this.maxExtract = maxExtract; }

    public int getMaxReceive() { return maxReceive; }
    public int getMaxExtract() { return maxExtract; }

    public int receiveEnergy(int maxReceive, boolean simulate) {
        int energyReceived = Math.min(capacity - energy, Math.min(this.maxReceive, maxReceive));
        if (!simulate) energy += energyReceived;
        return energyReceived;
    }

    public int extractEnergy(int maxExtract, boolean simulate) {
        int energyExtracted = Math.min(energy, Math.min(this.maxExtract, maxExtract));
        if (!simulate) energy -= energyExtracted;
        return energyExtracted;
    }

    public int getEnergyStored() { return energy; }
    public int getMaxEnergyStored() { return capacity; }
    public void setEnergyStored(int energy) { this.energy = energy; }
}

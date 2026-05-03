package hellfirepvp.modularmachinery.common.tiles;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.*;

public class TileFluidBus extends TileEntity implements IFluidHandler {
    private FluidTank tank = new FluidTank(16000);
    private boolean isOutput;
    private boolean formed = false;
    private TileController controller = null;

    public TileFluidBus() { this(false); }

    public TileFluidBus(boolean isOutput) {
        this.isOutput = isOutput;
    }

    public boolean isOutput() { return isOutput; }
    public boolean isFormed() { return formed; }
    public FluidTank getTank() { return tank; }

    public void setFormed(boolean formed, TileController controller) {
        this.formed = formed;
        this.controller = controller;
    }

    public TileController getController() { return controller; }

    // IFluidHandler
    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        if (isOutput) return 0; // Output bus doesn't accept external fluid
        return tank.fill(resource, doFill);
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        if (!isOutput) return null; // Input bus doesn't allow draining
        if (resource != null && resource.isFluidEqual(tank.getFluid())) {
            return tank.drain(resource.amount, doDrain);
        }
        return null;
    }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        if (!isOutput) return null;
        return tank.drain(maxDrain, doDrain);
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid) {
        return !isOutput;
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid) {
        return isOutput;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from) {
        return new FluidTankInfo[]{tank.getInfo()};
    }

    // Helper methods for recipe system
    public boolean hasFluid(FluidStack required) {
        FluidStack stored = tank.getFluid();
        return stored != null && stored.containsFluid(required);
    }

    public boolean consumeFluid(FluidStack required) {
        FluidStack drained = tank.drain(required.amount, false);
        if (drained != null && drained.amount >= required.amount) {
            tank.drain(required.amount, true);
            return true;
        }
        return false;
    }

    public boolean addFluid(FluidStack fluid) {
        int filled = tank.fill(fluid, false);
        if (filled >= fluid.amount) {
            tank.fill(fluid, true);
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
        tank.readFromNBT(nbt.getCompoundTag("Tank"));
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("IsOutput", isOutput);
        nbt.setBoolean("Formed", formed);
        NBTTagCompound tankTag = new NBTTagCompound();
        tank.writeToNBT(tankTag);
        nbt.setTag("Tank", tankTag);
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

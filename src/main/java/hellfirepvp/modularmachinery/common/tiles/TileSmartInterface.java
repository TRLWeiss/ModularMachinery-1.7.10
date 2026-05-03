package hellfirepvp.modularmachinery.common.tiles;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/**
 * Smart Interface - provides a numeric value to the machine controller.
 * Used for recipe parameterization (e.g., set temperature, pressure, etc.)
 */
public class TileSmartInterface extends TileEntity {
    private float value = 0.0f;
    private String typeString = "number";
    private boolean formed = false;
    private TileController controller = null;

    public float getValue() { return value; }
    public void setValue(float value) { this.value = value; worldObj.markBlockForUpdate(xCoord, yCoord, zCoord); }
    public String getTypeString() { return typeString; }
    public void setTypeString(String type) { this.typeString = type; }
    public boolean isFormed() { return formed; }
    public TileController getController() { return controller; }

    public void setFormed(boolean formed, TileController controller) {
        this.formed = formed;
        this.controller = controller;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        value = nbt.getFloat("Value");
        typeString = nbt.getString("TypeString");
        formed = nbt.getBoolean("Formed");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setFloat("Value", value);
        nbt.setString("TypeString", typeString);
        nbt.setBoolean("Formed", formed);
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

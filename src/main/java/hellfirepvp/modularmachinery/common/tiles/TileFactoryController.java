package hellfirepvp.modularmachinery.common.tiles;

import hellfirepvp.modularmachinery.common.crafting.*;
import hellfirepvp.modularmachinery.common.multiblock.DynamicMachine;
import hellfirepvp.modularmachinery.common.multiblock.MachineRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;

import java.util.*;

/**
 * Factory Controller - supports multiple parallel recipe threads.
 * Each thread can independently search for and process recipes.
 */
public class TileFactoryController extends TileEntity {

    private boolean formed = false;
    private String machineName = "";
    private int facing = 2;
    private boolean paused = false;
    private boolean redstonePowered = false;

    // Recipe threads
    private List<RecipeThread> threads = new ArrayList<RecipeThread>();
    private int maxThreads = 4;

    // Discovered components
    private List<TileItemBus> itemBuses = new ArrayList<TileItemBus>();
    private List<TileFluidBus> fluidBuses = new ArrayList<TileFluidBus>();
    private List<TileEnergyBus> energyBuses = new ArrayList<TileEnergyBus>();

    // Structure check cooldown
    private int checkCooldown = 0;

    public boolean isFormed() { return formed; }
    public String getMachineName() { return machineName; }
    public int getFacing() { return facing; }
    public boolean isPaused() { return paused; }
    public int getMaxThreads() { return maxThreads; }
    public int getActiveThreadCount() {
        int count = 0;
        for (RecipeThread t : threads) if (t.isActive()) count++;
        return count;
    }

    public List<RecipeThread> getThreads() { return threads; }

    public void tryFormMultiblock(EntityPlayer player) {
        int playerFacing = MathHelper.floor_double((double)(player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int[] facingMap = {2, 4, 3, 5};
        this.facing = facingMap[playerFacing];

        for (DynamicMachine machine : MachineRegistry.instance.getMachines()) {
            if (checkAndFormMachine(machine)) {
                this.machineName = machine.getRegistryName();
                this.formed = true;
                // Initialize threads based on machine's max parallelism
                this.maxThreads = Math.min(machine.getMaxParallelism(), 16);
                threads.clear();
                for (int i = 0; i < maxThreads; i++) {
                    threads.add(new RecipeThread(i));
                }
                worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
                player.addChatMessage(new net.minecraft.util.ChatComponentText(
                    "\u00a7a[Modular Machinery] Factory formed: " + machine.getLocalizedName()
                    + " (" + maxThreads + " threads)"));
                return;
            }
        }
        player.addChatMessage(new net.minecraft.util.ChatComponentText(
            "\u00a7c[Modular Machinery] No valid multiblock structure found."));
    }

    private boolean checkAndFormMachine(DynamicMachine machine) {
        for (int f : new int[]{2, 3, 4, 5}) {
            this.facing = f;
            if (machine.getPattern().checkStructure(worldObj, xCoord, yCoord, zCoord, f)) {
                formMachine(machine, f);
                return true;
            }
        }
        return false;
    }

    private void formMachine(DynamicMachine machine, int facing) {
        itemBuses.clear();
        fluidBuses.clear();
        energyBuses.clear();

        machine.getPattern().forEachPosition((dx, dy, dz, blockInfo) -> {
            int wx = xCoord + TileController.transformX(dx, dz, facing);
            int wy = yCoord + dy;
            int wz = zCoord + TileController.transformZ(dx, dz, facing);
            TileEntity te = worldObj.getTileEntity(wx, wy, wz);
            if (te instanceof TileItemBus) {
                ((TileItemBus) te).setFormed(true, null);
                itemBuses.add((TileItemBus) te);
            } else if (te instanceof TileFluidBus) {
                ((TileFluidBus) te).setFormed(true, null);
                fluidBuses.add((TileFluidBus) te);
            } else if (te instanceof TileEnergyBus) {
                ((TileEnergyBus) te).setFormed(true, null);
                energyBuses.add((TileEnergyBus) te);
            } else if (te instanceof TileCasing) {
                ((TileCasing) te).setFormed(true);
            }
        });
    }

    public void breakMultiblock() {
        if (!formed) return;
        formed = false;
        paused = false;
        threads.clear();
        for (TileItemBus bus : itemBuses) bus.setFormed(false, null);
        for (TileFluidBus bus : fluidBuses) bus.setFormed(false, null);
        for (TileEnergyBus bus : energyBuses) bus.setFormed(false, null);
        itemBuses.clear();
        fluidBuses.clear();
        energyBuses.clear();
        machineName = "";
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        if (!formed) return;

        // Check redstone signal
        boolean wasRedstonePowered = redstonePowered;
        redstonePowered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
        if (redstonePowered && !wasRedstonePowered) {
            paused = !paused;
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }

        if (paused) return;

        // Periodic structure check
        if (++checkCooldown >= 20) {
            checkCooldown = 0;
            DynamicMachine machine = MachineRegistry.instance.getMachine(machineName);
            if (machine != null && !machine.getPattern().checkStructure(worldObj, xCoord, yCoord, zCoord, facing)) {
                breakMultiblock();
                return;
            }
        }

        // Update all recipe threads
        RecipeCraftingContext context = new RecipeCraftingContext(itemBuses, fluidBuses, energyBuses);
        for (RecipeThread thread : threads) {
            thread.update(context);
        }
    }

    public int getComparatorOutput() {
        if (!formed) return 0;
        return (int) ((float) getActiveThreadCount() / maxThreads * 14) + 1;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        formed = nbt.getBoolean("Formed");
        machineName = nbt.getString("MachineName");
        facing = nbt.getInteger("Facing");
        paused = nbt.getBoolean("Paused");
        maxThreads = nbt.getInteger("MaxThreads");
        if (maxThreads <= 0) maxThreads = 4;

        threads.clear();
        NBTTagList threadList = nbt.getTagList("Threads", 10);
        for (int i = 0; i < threadList.tagCount(); i++) {
            RecipeThread thread = new RecipeThread(i);
            thread.readFromNBT(threadList.getCompoundTagAt(i));
            threads.add(thread);
        }
        // Ensure we have maxThreads
        while (threads.size() < maxThreads) threads.add(new RecipeThread(threads.size()));
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("Formed", formed);
        nbt.setString("MachineName", machineName);
        nbt.setInteger("Facing", facing);
        nbt.setBoolean("Paused", paused);
        nbt.setInteger("MaxThreads", maxThreads);

        NBTTagList threadList = new NBTTagList();
        for (RecipeThread thread : threads) {
            NBTTagCompound threadTag = new NBTTagCompound();
            thread.writeToNBT(threadTag);
            threadList.appendTag(threadTag);
        }
        nbt.setTag("Threads", threadList);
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

    /**
     * A single recipe processing thread within the factory.
     */
    public static class RecipeThread {
        private int threadId;
        private MachineRecipe activeRecipe = null;
        private int progress = 0;
        private int totalProgress = 0;
        private int idleTicks = 0;
        private static final int IDLE_TIMEOUT = 200;

        public RecipeThread(int id) { this.threadId = id; }

        public boolean isActive() { return activeRecipe != null; }
        public int getThreadId() { return threadId; }
        public MachineRecipe getActiveRecipe() { return activeRecipe; }
        public int getProgress() { return progress; }
        public int getTotalProgress() { return totalProgress; }

        public float getProgressPercent() {
            if (totalProgress <= 0) return 0;
            return (float) progress / (float) totalProgress;
        }

        public void update(RecipeCraftingContext context) {
            if (activeRecipe != null) {
                // Process active recipe
                if (!activeRecipe.doPerTickCrafting(context)) {
                    activeRecipe = null;
                    progress = 0;
                    totalProgress = 0;
                    return;
                }
                progress++;
                if (progress >= totalProgress) {
                    activeRecipe.finishCrafting(context);
                    activeRecipe = null;
                    progress = 0;
                    totalProgress = 0;
                }
            } else {
                // Search for recipe
                idleTicks++;
                if (idleTicks >= 20) { // Search every 20 ticks when idle
                    idleTicks = 0;
                    List<MachineRecipe> recipes = RecipeRegistry.instance.getRecipesFor(
                        context.getInputItemBuses().isEmpty() ? "" :
                        context.getInputItemBuses().get(0).getController() != null ?
                        context.getInputItemBuses().get(0).getController().getMachineName() : "");
                    if (recipes != null) {
                        for (MachineRecipe recipe : recipes) {
                            if (recipe.canStartCrafting(context)) {
                                activeRecipe = recipe;
                                totalProgress = recipe.getTickTime();
                                progress = 0;
                                recipe.startCrafting(context);
                                break;
                            }
                        }
                    }
                }
            }
        }

        public void readFromNBT(NBTTagCompound nbt) {
            threadId = nbt.getInteger("ThreadId");
            progress = nbt.getInteger("Progress");
            totalProgress = nbt.getInteger("TotalProgress");
            // Note: activeRecipe is not persisted - it will be re-searched on load
        }

        public void writeToNBT(NBTTagCompound nbt) {
            nbt.setInteger("ThreadId", threadId);
            nbt.setInteger("Progress", progress);
            nbt.setInteger("TotalProgress", totalProgress);
        }
    }
}

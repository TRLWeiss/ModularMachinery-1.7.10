package hellfirepvp.modularmachinery.common.tiles;

import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.common.crafting.*;
import hellfirepvp.modularmachinery.common.multiblock.DynamicMachine;
import hellfirepvp.modularmachinery.common.multiblock.MachineRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TileController extends TileEntity {

    private boolean formed = false;
    private String machineName = "";
    private int facing = 2;

    // Processing state
    private MachineRecipe activeRecipe = null;
    private int progress = 0;
    private int totalProgress = 0;
    private boolean paused = false;
    private boolean redstonePowered = false;

    // Failure action state
    private DynamicMachine.FailureAction failureAction = DynamicMachine.FailureAction.RESET;

    // Discovered components
    private List<TileItemBus> itemBuses = new ArrayList<TileItemBus>();
    private List<TileFluidBus> fluidBuses = new ArrayList<TileFluidBus>();
    private List<TileEnergyBus> energyBuses = new ArrayList<TileEnergyBus>();

    // Structure check cooldown
    private int checkCooldown = 0;
    private static final int CHECK_INTERVAL = 20;

    // Recipe search cooldown (don't search every tick)
    private int recipeSearchCooldown = 0;
    private static final int RECIPE_SEARCH_INTERVAL = 10;

    // Getters
    public boolean isFormed() { return formed; }
    public String getMachineName() { return machineName; }
    public int getProgress() { return progress; }
    public int getTotalProgress() { return totalProgress; }
    public MachineRecipe getActiveRecipe() { return activeRecipe; }
    public int getFacing() { return facing; }
    public boolean isPaused() { return paused; }
    public boolean isWorking() { return formed && activeRecipe != null && !paused; }

    public List<TileItemBus> getItemBuses() { return itemBuses; }
    public List<TileFluidBus> getFluidBuses() { return fluidBuses; }
    public List<TileEnergyBus> getEnergyBuses() { return energyBuses; }

    public float getProgressPercent() {
        if (totalProgress <= 0) return 0;
        return (float) progress / (float) totalProgress;
    }

    public void tryFormMultiblock(EntityPlayer player) {
        int playerFacing = MathHelper.floor_double((double)(player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int[] facingMap = {2, 4, 3, 5};
        this.facing = facingMap[playerFacing];

        // Sort machines by priority (more specific patterns first)
        List<DynamicMachine> machines = new ArrayList<DynamicMachine>(MachineRegistry.instance.getMachines());
        Collections.sort(machines, new Comparator<DynamicMachine>() {
            @Override
            public int compare(DynamicMachine a, DynamicMachine b) {
                return b.getPattern().getPositionCount() - a.getPattern().getPositionCount();
            }
        });

        player.addChatMessage(new net.minecraft.util.ChatComponentText(
            "\u00a7e[Modular Machinery] Checking " + machines.size() + " machine definitions..."));
        player.addChatMessage(new net.minecraft.util.ChatComponentText(
            "\u00a7e[Modular Machinery] Controller at: " + xCoord + ", " + yCoord + ", " + zCoord));

        for (DynamicMachine machine : machines) {
            player.addChatMessage(new net.minecraft.util.ChatComponentText(
                "\u00a7e[Modular Machinery] Trying: " + machine.getRegistryName() + " (" + machine.getPattern().getPositionCount() + " parts)"));
            if (checkAndFormMachine(machine)) {
                this.machineName = machine.getRegistryName();
                this.failureAction = machine.getFailureAction();
                this.formed = true;
                worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
                player.addChatMessage(new net.minecraft.util.ChatComponentText(
                    "\u00a7a[Modular Machinery] Multiblock formed: " + machine.getLocalizedName()));
                return;
            }
        }
        player.addChatMessage(new net.minecraft.util.ChatComponentText(
            "\u00a7c[Modular Machinery] No valid multiblock structure found."));
        player.addChatMessage(new net.minecraft.util.ChatComponentText(
            "\u00a7c[Modular Machinery] Make sure all blocks are placed correctly."));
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
            int wx = xCoord + transformX(dx, dz, facing);
            int wy = yCoord + dy;
            int wz = zCoord + transformZ(dx, dz, facing);
            TileEntity te = worldObj.getTileEntity(wx, wy, wz);
            if (te instanceof TileItemBus) {
                ((TileItemBus) te).setFormed(true, this);
                itemBuses.add((TileItemBus) te);
            } else if (te instanceof TileFluidBus) {
                ((TileFluidBus) te).setFormed(true, this);
                fluidBuses.add((TileFluidBus) te);
            } else if (te instanceof TileEnergyBus) {
                ((TileEnergyBus) te).setFormed(true, this);
                energyBuses.add((TileEnergyBus) te);
            } else if (te instanceof TileCasing) {
                ((TileCasing) te).setFormed(true);
            }
        });
    }

    public void breakMultiblock() {
        if (!formed) return;
        formed = false;
        activeRecipe = null;
        progress = 0;
        paused = false;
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
            paused = !paused; // Toggle pause on redstone pulse
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }

        if (paused) return;

        // Periodic structure check
        if (++checkCooldown >= CHECK_INTERVAL) {
            checkCooldown = 0;
            DynamicMachine machine = MachineRegistry.instance.getMachine(machineName);
            if (machine != null && !machine.getPattern().checkStructure(worldObj, xCoord, yCoord, zCoord, facing)) {
                breakMultiblock();
                return;
            }
        }

        // Recipe processing
        if (activeRecipe == null) {
            if (++recipeSearchCooldown >= RECIPE_SEARCH_INTERVAL) {
                recipeSearchCooldown = 0;
                searchForRecipe();
            }
        } else {
            processRecipe();
        }
    }

    private void searchForRecipe() {
        RecipeCraftingContext context = new RecipeCraftingContext(itemBuses, fluidBuses, energyBuses);

        // Get recipes sorted by priority
        List<MachineRecipe> recipes = RecipeRegistry.instance.getRecipesFor(machineName);
        if (recipes == null || recipes.isEmpty()) {
            System.out.println("[Modular Machinery] No recipes found for machine: " + machineName);
            return;
        }

        System.out.println("[Modular Machinery] Searching " + recipes.size() + " recipes for " + machineName
            + " (input buses: " + context.getInputItemBuses().size()
            + ", output buses: " + context.getOutputItemBuses().size() + ")");

        List<MachineRecipe> sorted = new ArrayList<MachineRecipe>(recipes);
        Collections.sort(sorted, new Comparator<MachineRecipe>() {
            @Override
            public int compare(MachineRecipe a, MachineRecipe b) {
                return Integer.compare(a.getPriority(), b.getPriority());
            }
        });

        for (MachineRecipe recipe : sorted) {
            boolean canStart = recipe.canStartCrafting(context);
            System.out.println("[Modular Machinery] Recipe " + recipe.getRegistryName() + ": canStart=" + canStart);
            if (canStart) {
                activeRecipe = recipe;
                totalProgress = recipe.getTickTime();
                progress = 0;
                recipe.startCrafting(context);
                System.out.println("[Modular Machinery] Started recipe: " + recipe.getRegistryName() + " (time=" + totalProgress + " ticks)");
                worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
                break;
            }
        }
    }

    private void processRecipe() {
        RecipeCraftingContext context = new RecipeCraftingContext(itemBuses, fluidBuses, energyBuses);

        if (!activeRecipe.doPerTickCrafting(context)) {
            // Per-tick requirement failed - apply failure action
            switch (failureAction) {
                case RESET:
                    activeRecipe = null;
                    progress = 0;
                    totalProgress = 0;
                    break;
                case STILL:
                    // Keep recipe, just stop progressing
                    break;
                case DECREASE:
                    if (progress > 0) progress--;
                    break;
            }
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            return;
        }

        progress++;
        if (progress >= totalProgress) {
            activeRecipe.finishCrafting(context);
            activeRecipe = null;
            progress = 0;
            totalProgress = 0;
        }
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    // Redstone comparator output
    public int getComparatorOutput() {
        if (!formed) return 0;
        if (activeRecipe != null) return (int) (getProgressPercent() * 15);
        return 1; // Formed but idle
    }

    // Coordinate transformation helpers
    public static int transformX(int localX, int localZ, int facing) {
        switch (facing) {
            case 2: return localX;
            case 3: return -localX;
            case 4: return -localZ;
            case 5: return localZ;
            default: return localX;
        }
    }

    public static int transformZ(int localX, int localZ, int facing) {
        switch (facing) {
            case 2: return localZ;
            case 3: return -localZ;
            case 4: return localX;
            case 5: return -localX;
            default: return localZ;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        formed = nbt.getBoolean("Formed");
        machineName = nbt.getString("MachineName");
        facing = nbt.getInteger("Facing");
        progress = nbt.getInteger("Progress");
        totalProgress = nbt.getInteger("TotalProgress");
        paused = nbt.getBoolean("Paused");
        if (nbt.hasKey("FailureAction")) {
            failureAction = DynamicMachine.FailureAction.valueOf(nbt.getString("FailureAction"));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("Formed", formed);
        nbt.setString("MachineName", machineName);
        nbt.setInteger("Facing", facing);
        nbt.setInteger("Progress", progress);
        nbt.setInteger("TotalProgress", totalProgress);
        nbt.setBoolean("Paused", paused);
        nbt.setString("FailureAction", failureAction.name());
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

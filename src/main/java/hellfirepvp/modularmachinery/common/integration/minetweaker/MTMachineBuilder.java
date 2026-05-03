package hellfirepvp.modularmachinery.common.integration.minetweaker;

import hellfirepvp.modularmachinery.common.multiblock.*;
import minetweaker.api.IUndoableAction;
import minetweaker.api.MineTweakerAPI;
import net.minecraft.block.Block;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.List;

@ZenClass("mods.modularmachinery.MachineBuilder")
public class MTMachineBuilder {
    private String registryName;
    private String localizedName;
    private List<PartEntry> parts = new ArrayList<PartEntry>();

    public MTMachineBuilder(String registryName, String localizedName) {
        this.registryName = registryName;
        this.localizedName = localizedName;
    }

    @ZenMethod
    public static MTMachineBuilder newMachine(String registryName, String localizedName) {
        return new MTMachineBuilder(registryName, localizedName);
    }

    public MTMachineBuilder addPart(int x, int y, int z, String blockName) {
        parts.add(new PartEntry(x, y, z, blockName));
        return this;
    }

    @ZenMethod
    public void build() {
        MineTweakerAPI.apply(new AddMachineAction(this));
    }

    private static class PartEntry {
        int x, y, z;
        String blockName;

        PartEntry(int x, int y, int z, String blockName) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.blockName = blockName;
        }
    }

    private static class AddMachineAction implements IUndoableAction {
        private MTMachineBuilder builder;

        public AddMachineAction(MTMachineBuilder builder) {
            this.builder = builder;
        }

        @Override
        public void apply() {
            TaggedBlockArray pattern = new TaggedBlockArray();
            for (PartEntry part : builder.parts) {
                TaggedBlockArray.BlockInfo info = new TaggedBlockArray.BlockInfo();
                // Parse block name (format: "modid:name@meta" or "modid:name")
                String blockName = part.blockName;
                int meta = -1;
                if (blockName.contains("@")) {
                    String[] split = blockName.split("@");
                    blockName = split[0];
                    meta = Integer.parseInt(split[1]);
                }
                Block block = Block.getBlockFromName(blockName);
                if (block != null) {
                    info.addBlock(block, meta);
                }
                pattern.addPosition(part.x, part.y, part.z, info);
            }

            DynamicMachine machine = new DynamicMachine(builder.registryName, builder.localizedName, pattern);
            MachineRegistry.instance.registerMachine(machine);
        }

        @Override
        public boolean canUndo() { return false; } // Can't easily undo machine registration

        @Override
        public void undo() {}

        @Override
        public String describe() {
            return "Registering Modular Machinery machine: " + builder.registryName;
        }

        @Override
        public String describeUndo() {
            return "";
        }
    }
}

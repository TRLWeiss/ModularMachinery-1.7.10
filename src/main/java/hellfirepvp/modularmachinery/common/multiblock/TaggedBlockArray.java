package hellfirepvp.modularmachinery.common.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.*;

public class TaggedBlockArray {
    // Maps position offsets [x,y,z] to BlockInfo (list of valid block+meta pairs)
    private Map<int[], BlockInfo> pattern = new LinkedHashMap<int[], BlockInfo>();

    public void addPosition(int x, int y, int z, BlockInfo info) {
        pattern.put(new int[]{x, y, z}, info);
    }

    public Map<int[], BlockInfo> getPattern() {
        return pattern;
    }

    public int getPositionCount() {
        return pattern.size();
    }

    public boolean checkStructure(World world, int controllerX, int controllerY, int controllerZ, int facing) {
        for (Map.Entry<int[], BlockInfo> entry : pattern.entrySet()) {
            int[] offset = entry.getKey();
            int wx = controllerX + transformX(offset[0], offset[2], facing);
            int wy = controllerY + offset[1];
            int wz = controllerZ + transformZ(offset[0], offset[2], facing);

            Block worldBlock = world.getBlock(wx, wy, wz);
            int worldMeta = world.getBlockMetadata(wx, wy, wz);

            if (!entry.getValue().matches(worldBlock, worldMeta)) {
                // Debug output
                System.out.println("[Modular Machinery] Structure mismatch at offset [" + offset[0] + "," + offset[1] + "," + offset[2] + "] (world " + wx + "," + wy + "," + wz + ")");
                System.out.println("  Expected: " + entry.getValue().getBlockNames() + " | Found: " + worldBlock + " (meta=" + worldMeta + ")");
                return false;
            }
        }
        return true;
    }

    public void forEachPosition(PositionVisitor visitor) {
        for (Map.Entry<int[], BlockInfo> entry : pattern.entrySet()) {
            int[] offset = entry.getKey();
            visitor.visit(offset[0], offset[1], offset[2], entry.getValue());
        }
    }

    public interface PositionVisitor {
        void visit(int x, int y, int z, BlockInfo info);
    }

    /**
     * Transforms local X coordinate to world X coordinate based on facing direction.
     * Facing values: 2=North, 3=South, 4=West, 5=East (ForgeDirection ordinals)
     */
    public static int transformX(int localX, int localZ, int facing) {
        switch (facing) {
            case 2: return localX;        // North
            case 3: return -localX;       // South
            case 4: return -localZ;       // West
            case 5: return localZ;        // East
            default: return localX;
        }
    }

    /**
     * Transforms local Z coordinate to world Z coordinate based on facing direction.
     * Facing values: 2=North, 3=South, 4=West, 5=East (ForgeDirection ordinals)
     */
    public static int transformZ(int localX, int localZ, int facing) {
        switch (facing) {
            case 2: return localZ;        // North
            case 3: return -localZ;       // South
            case 4: return localX;        // West
            case 5: return -localX;       // East
            default: return localZ;
        }
    }

    public static class BlockInfo {
        private List<BlockMeta> validBlocks = new ArrayList<BlockMeta>();

        public void addBlock(Block block, int meta) {
            validBlocks.add(new BlockMeta(block, meta));
        }

        public void addBlock(Block block) {
            validBlocks.add(new BlockMeta(block, -1)); // -1 = any metadata
        }

        public boolean matches(Block block, int meta) {
            for (BlockMeta bm : validBlocks) {
                if (bm.block == block && (bm.meta == -1 || bm.meta == meta)) {
                    return true;
                }
            }
            return false;
        }

        public String getBlockNames() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < validBlocks.size(); i++) {
                if (i > 0) sb.append(" | ");
                BlockMeta bm = validBlocks.get(i);
                sb.append(Block.blockRegistry.getNameForObject(bm.block));
                if (bm.meta >= 0) sb.append("@").append(bm.meta);
            }
            return sb.toString();
        }

        public List<BlockMeta> getValidBlocks() {
            return validBlocks;
        }
    }

    public static class BlockMeta {
        public final Block block;
        public final int meta;

        public BlockMeta(Block block, int meta) {
            this.block = block;
            this.meta = meta;
        }
    }
}

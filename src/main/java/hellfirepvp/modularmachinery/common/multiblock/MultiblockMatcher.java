package hellfirepvp.modularmachinery.common.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.World;

public class MultiblockMatcher {

    /**
     * Transforms local coordinates to world coordinates based on facing direction.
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

    public static int transformZ(int localX, int localZ, int facing) {
        switch (facing) {
            case 2: return localZ;        // North
            case 3: return -localZ;       // South
            case 4: return localX;        // West
            case 5: return -localX;       // East
            default: return localZ;
        }
    }

    /**
     * Checks if a specific block position matches the expected block info.
     */
    public static boolean checkBlock(World world, int x, int y, int z, TaggedBlockArray.BlockInfo expected) {
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        return expected.matches(block, meta);
    }
}

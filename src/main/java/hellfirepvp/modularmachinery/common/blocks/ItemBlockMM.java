package hellfirepvp.modularmachinery.common.blocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlockMM extends ItemBlock {
    private boolean hasSubtypes = false;
    private String[] subNames = new String[0];

    public ItemBlockMM(Block block) {
        super(block);
        // Auto-detect subnames from block if it implements IMultiMetaBlock
        if (block instanceof IMultiMetaBlock) {
            String[] names = ((IMultiMetaBlock) block).getSubNames();
            if (names != null && names.length > 0) {
                this.subNames = names;
                this.hasSubtypes = true;
                setHasSubtypes(true);
            }
        }
    }

    public void setSubNames(String... names) {
        this.subNames = names;
        this.hasSubtypes = names.length > 0;
        if (hasSubtypes) setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int meta) {
        return meta;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        if (hasSubtypes && stack.getItemDamage() < subNames.length) {
            return super.getUnlocalizedName() + "." + subNames[stack.getItemDamage()];
        }
        return super.getUnlocalizedName();
    }
}

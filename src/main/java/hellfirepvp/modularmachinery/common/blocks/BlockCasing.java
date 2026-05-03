package hellfirepvp.modularmachinery.common.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.common.tiles.TileCasing;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.List;

public class BlockCasing extends BlockContainer {
    public static final int META_STANDARD = 0;
    public static final int META_REINFORCED = 1;

    private static final String[] NAMES = {"standard", "reinforced"};

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockCasing() {
        super(Material.iron);
        setBlockName("modularmachinery.casing");
        setHardness(3.0F);
        setResistance(8.0F);
        setCreativeTab(ModularMachinery.creativeTab);
        setStepSound(soundTypeMetal);
        cpw.mods.fml.common.registry.GameRegistry.registerBlock(this, ItemBlockMM.class, "casing");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileCasing();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        icons = new IIcon[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) {
            icons[i] = reg.registerIcon("modularmachinery:casing_" + NAMES[i]);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta >= 0 && meta < icons.length) return icons[meta];
        return icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < NAMES.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public int getRenderType() { return 0; }

    @Override
    public boolean isOpaqueCube() { return true; }
}

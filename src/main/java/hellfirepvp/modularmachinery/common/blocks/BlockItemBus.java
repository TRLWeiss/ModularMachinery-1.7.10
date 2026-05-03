package hellfirepvp.modularmachinery.common.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.common.tiles.TileItemBus;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.List;

public class BlockItemBus extends BlockContainer implements IMultiMetaBlock {
    public static final int META_INPUT = 0;
    public static final int META_OUTPUT = 1;

    private static final String[] NAMES = {"input", "output"};

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockItemBus() {
        super(Material.iron);
        setBlockName("modularmachinery.itembus");
        setHardness(3.0F);
        setResistance(8.0F);
        setCreativeTab(ModularMachinery.creativeTab);
        setStepSound(soundTypeMetal);
        cpw.mods.fml.common.registry.GameRegistry.registerBlock(this, ItemBlockMM.class, "itembus");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileItemBus(meta == META_OUTPUT);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileItemBus) {
            TileItemBus bus = (TileItemBus) te;
            // Open the bus inventory using the registered GUI handler
            player.openGui(ModularMachinery.instance, hellfirepvp.modularmachinery.common.GuiHandler.GUI_ITEM_BUS, world, x, y, z);
            player.addChatMessage(new net.minecraft.util.ChatComponentText(
                "\u00a7e[Modular Machinery] " + (bus.isOutput() ? "Output" : "Input") + " Bus" +
                (bus.isFormed() ? " (Active)" : " (Inactive)")));
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        icons = new IIcon[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) {
            icons[i] = reg.registerIcon("modularmachinery:itembus_" + NAMES[i]);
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

    @Override
    public String[] getSubNames() { return NAMES; }
}

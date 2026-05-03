package hellfirepvp.modularmachinery.common.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.common.tiles.TileSmartInterface;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockSmartInterface extends BlockContainer {
    @SideOnly(Side.CLIENT)
    private IIcon iconTop;
    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;
    @SideOnly(Side.CLIENT)
    private IIcon iconSide;

    public BlockSmartInterface() {
        super(Material.iron);
        setBlockName("modularmachinery.smartinterface");
        setHardness(3.0F);
        setResistance(8.0F);
        setCreativeTab(ModularMachinery.creativeTab);
        setStepSound(soundTypeMetal);
        cpw.mods.fml.common.registry.GameRegistry.registerBlock(this, ItemBlockMM.class, "smartinterface");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileSmartInterface();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileSmartInterface) {
            TileSmartInterface si = (TileSmartInterface) te;
            if (player.isSneaking()) {
                // Decrease value
                si.setValue(si.getValue() - 1.0f);
                player.addChatMessage(new net.minecraft.util.ChatComponentText(
                    "\u00a7e[Smart Interface] Value: " + si.getValue()));
            } else {
                // Increase value
                si.setValue(si.getValue() + 1.0f);
                player.addChatMessage(new net.minecraft.util.ChatComponentText(
                    "\u00a7e[Smart Interface] Value: " + si.getValue()));
            }
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        iconTop = reg.registerIcon("modularmachinery:smartinterface_top");
        iconBottom = reg.registerIcon("modularmachinery:smartinterface_bottom");
        iconSide = reg.registerIcon("modularmachinery:smartinterface_side");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 0) return iconBottom;
        if (side == 1) return iconTop;
        return iconSide;
    }

    @Override
    public int getRenderType() { return 0; }

    @Override
    public boolean isOpaqueCube() { return true; }
}

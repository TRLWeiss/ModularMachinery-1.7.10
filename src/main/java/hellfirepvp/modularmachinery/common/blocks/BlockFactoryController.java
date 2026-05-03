package hellfirepvp.modularmachinery.common.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.common.tiles.TileFactoryController;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockFactoryController extends BlockContainer {
    @SideOnly(Side.CLIENT)
    private IIcon iconTop;
    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;
    @SideOnly(Side.CLIENT)
    private IIcon iconSide;
    @SideOnly(Side.CLIENT)
    private IIcon iconSideActive;

    public BlockFactoryController() {
        super(Material.iron);
        setBlockName("modularmachinery.factorycontroller");
        setHardness(5.0F);
        setResistance(10.0F);
        setCreativeTab(ModularMachinery.creativeTab);
        setStepSound(soundTypeMetal);
        cpw.mods.fml.common.registry.GameRegistry.registerBlock(this, ItemBlockMM.class, "factorycontroller");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileFactoryController();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileFactoryController) {
            TileFactoryController controller = (TileFactoryController) te;
            if (!controller.isFormed()) {
                controller.tryFormMultiblock(player);
            } else {
                player.addChatMessage(new net.minecraft.util.ChatComponentText(
                    "\u00a76[Modular Machinery] Factory: " + controller.getMachineName()
                    + " | Threads: " + controller.getActiveThreadCount() + "/" + controller.getMaxThreads()
                    + " | Paused: " + controller.isPaused()));
            }
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileFactoryController) {
            ((TileFactoryController) te).breakMultiblock();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public boolean hasComparatorInputOverride() { return true; }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileFactoryController) {
            return ((TileFactoryController) te).getComparatorOutput();
        }
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        iconTop = reg.registerIcon("modularmachinery:factorycontroller_top");
        iconBottom = reg.registerIcon("modularmachinery:factorycontroller_bottom");
        iconSide = reg.registerIcon("modularmachinery:factorycontroller_side");
        iconSideActive = reg.registerIcon("modularmachinery:factorycontroller_side_active");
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

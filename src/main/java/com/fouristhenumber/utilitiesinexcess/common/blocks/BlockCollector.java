package com.fouristhenumber.utilitiesinexcess.common.blocks;

import static com.fouristhenumber.utilitiesinexcess.utils.UIEUtils.dropItemsFromIInventory;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.factory.GuiFactories;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemTransferUpgrade;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityCollector;
import com.fouristhenumber.utilitiesinexcess.transfer.upgrade.TransferUpgrade;
import com.gtnewhorizon.gtnhlib.chat.customcomponents.ChatComponentNumber;
import com.gtnewhorizon.gtnhlib.client.model.ModelISBRH;
import com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;

@Optional.Interface(iface = "mcp.mobius.waila.api.IWailaDataProvider", modid = "Waila")
public class BlockCollector extends BlockContainer implements IWailaDataProvider {

    public BlockCollector() {
        super(Material.rock);
        setBlockName("collector");
        setBlockTextureName("utilitiesinexcess:collector");
        setHardness(1.5F);
        setResistance(1.5F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return ModelISBRH.JSON_ISBRH_ID;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setCollectorBounds(world.getBlockMetadata(x, y, z));
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    private void setCollectorBounds(int meta) {
        if (meta == 2 || meta == 3) {
            setBlockBounds(2F / 16F, 2F / 16F, 0F, 14F / 16F, 14F / 16F, 1F);
        } else if (meta == 4 || meta == 5) {
            setBlockBounds(0F, 2F / 16F, 2F / 16F, 1F, 14F / 16F, 14F / 16F);
        } else {
            setBlockBounds(2F / 16F, 0F, 2F / 16F, 14F / 16F, 1F, 14F / 16F);
        }
    }

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityCollector();
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side == ForgeDirection.UP.ordinal() ? 0
            : side == ForgeDirection.DOWN.ordinal() ? 1
                : ForgeDirection.getOrientation(side)
                    .ordinal();
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block blockBroken, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!world.isRemote && tile instanceof TileEntityCollector collector) {
            collector.stopCollecting();
        }
        if (!world.isRemote && tile instanceof IInventory inventory) {
            dropItemsFromIInventory(0, inventory, world, x, y, z);
        }
        super.breakBlock(world, x, y, z, blockBroken, meta);
    }

    @Override
    public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX,
        float subY, float subZ) {
        TileEntity tile = worldIn.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityCollector collector)) {
            return true;
        }

        ItemStack held = player.getHeldItem();
        boolean opensFilter = held != null && held.getItem() instanceof ItemTransferUpgrade
            && (TransferUpgrade.getUpgrade(held) == TransferUpgrade.FILTER
                || TransferUpgrade.getUpgrade(held) == TransferUpgrade.ADV_FILTER);
        if (opensFilter) {
            if (!worldIn.isRemote) GuiFactories.tileEntity()
                .open(player, x, y, z);
        } else {
            collector.incrementSize(player);
            if (!worldIn.isRemote) player.addChatMessage(
                new ChatComponentTranslation(
                    "uie.chat.collector.range",
                    new ChatComponentNumber(collector.getRange())));
            collector.showBorderFor(40);
            worldIn.markBlockForUpdate(x, y, z);
        }
        return true;
    }

    @Optional.Method(modid = "Waila")
    @Override
    public List<String> getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        currentTip.add(
            StatCollector.translateToLocalFormatted(
                "uie.chat.collector.range",
                NumberFormatUtil.formatNumber(
                    accessor.getNBTData()
                        .getFloat("range"))));
        return currentTip;
    }

    @Optional.Method(modid = "Waila")
    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, int x,
        int y, int z) {
        tag.setFloat("range", ((TileEntityCollector) te).getRange());
        return tag;
    }

    // <editor-fold desc="IWailaDataProvider Stubs" defaultstate="collapsed">
    @Optional.Method(modid = "Waila")
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Optional.Method(modid = "Waila")
    public List<String> getWailaHead(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currentTip;
    }

    @Optional.Method(modid = "Waila")
    public List<String> getWailaTail(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currentTip;
    }
    // </editor-fold>
}

package com.fouristhenumber.utilitiesinexcess.common.blocks.voidquarry;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.fouristhenumber.utilitiesinexcess.client.particle.GammaRayEmitter;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityVoidQuarry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockVoidQuarry extends BlockContainer {

    public BlockVoidQuarry() {
        super(Material.iron);
        setBlockName("void_quarry");
        setBlockTextureName("utilitiesinexcess:void_quarry_side");
        setHardness(2f);
    }

    IIcon sides;
    IIcon top;
    IIcon bottom;

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister reg) {
        sides = reg.registerIcon("utilitiesinexcess:void_quarry_side");
        top = reg.registerIcon("utilitiesinexcess:void_quarry_top");
        bottom = reg.registerIcon("utilitiesinexcess:void_quarry_bottom");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int s, int meta) {
        if (s == ForgeDirection.UP.ordinal()) {
            return top;
        } else if (s == ForgeDirection.DOWN.ordinal()) {
            return bottom;
        } else {
            return sides;
        }
    }

    @Override
    public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
        super.onBlockPlacedBy(worldIn, x, y, z, placer, itemIn);

        if (worldIn.getTileEntity(x, y, z) instanceof TileEntityVoidQuarry quarry) {
            quarry.ownerUUID = placer.getUniqueID();
            quarry.updateRedstoneState();
        }
    }

    @Override
    public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX,
        float subY, float subZ) {
        if (worldIn.isRemote) return true;
        TileEntity te = worldIn.getTileEntity(x, y, z);
        if (te instanceof TileEntityVoidQuarry quarry) {
            if (player.isSneaking() && player.capabilities.isCreativeMode) {
                quarry.isCreativeBoosted = !quarry.isCreativeBoosted;
                player.addChatComponentMessage(
                    new ChatComponentText((quarry.isCreativeBoosted ? "" : "Un-") + "Creative-Boosted Quarry."));
                return true;
            }
            if (quarry.getWorkState() == TileEntityVoidQuarry.QuarryWorkState.STOPPED) {
                quarry.scanForWorkAreaFromMarkers(player);
                if (quarry.getWorkState() == TileEntityVoidQuarry.QuarryWorkState.RUNNING) {
                    return true;
                }
            }
            player.addChatComponentMessage(new ChatComponentText(quarry.getState()));
        }
        return true;
    }

    @Override
    public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
        TileEntity te = worldIn.getTileEntity(x, y, z);
        if (te instanceof TileEntityVoidQuarry quarry) {
            dropContent(quarry, worldIn);
        }
        super.breakBlock(worldIn, x, y, z, blockBroken, meta);
    }

    private void dropContent(TileEntityVoidQuarry quarry, World world) {
        for (ItemStack item : quarry.retrieveAllItems()) {
            float dx = world.rand.nextFloat() * 0.8F + 0.1F;
            float dy = world.rand.nextFloat() * 0.8F + 0.1F;
            float dz = world.rand.nextFloat() * 0.8F + 0.1F;
            float f3 = 0.05F;

            while (item.stackSize > 0) {
                int stackSize = Math.min(item.stackSize, 64);
                item.stackSize -= stackSize;

                EntityItem entityitem = new EntityItem(
                    world,
                    (float) quarry.xCoord + dx,
                    (float) quarry.yCoord + dy,
                    (float) quarry.zCoord + dz,
                    new ItemStack(item.getItem(), stackSize, item.getItemDamage()));

                entityitem.motionX = (float) world.rand.nextGaussian() * f3;
                entityitem.motionY = (float) world.rand.nextGaussian() * f3 + 0.2F;
                entityitem.motionZ = (float) world.rand.nextGaussian() * f3;

                if (item.hasTagCompound()) {
                    entityitem.getEntityItem()
                        .setTagCompound(
                            (NBTTagCompound) item.getTagCompound()
                                .copy());
                }
                world.spawnEntityInWorld(entityitem);
            }
        }
    }

    @Override
    public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
        super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
        TileEntity te = worldIn.getTileEntity(x, y, z);
        if (!worldIn.isRemote && te instanceof TileEntityVoidQuarry quarry) {
            quarry.scanSidesForTEs();
            quarry.updateRedstoneState();
        }
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World worldIn, int x, int y, int z, int side) {
        if (worldIn.isRemote) return 0;
        if (worldIn.getTileEntity(x, y, z) instanceof TileEntityVoidQuarry quarry) {
            return quarry.getComparatorOutput();
        }
        return 0;
    }

    @Override
    public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
        int meta = worldIn.getBlockMetadata(x, y, z);
        if (meta < 0 || meta >= TileEntityVoidQuarry.QuarryWorkState.VALUES.length) {
            return;
        }

        TileEntityVoidQuarry.QuarryWorkState state = TileEntityVoidQuarry.QuarryWorkState.VALUES[meta];
        int strength = switch (state) {
            case RUNNING -> 5;
            case THROTTLED_BY_ENERGY -> 2;
            case STOPPED_WAITING_FOR_ENERGY, STOPPED_WAITING_FOR_FLUID_SPACE, STOPPED_WAITING_FOR_ITEM_SPACE -> 1;
            default -> 0;
        };

        GammaRayEmitter.emit(worldIn, x + 0.5D, y + 0.5D, z + 0.5D, strength, 0.15D, random.nextBoolean(), random);
    }

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityVoidQuarry();
    }
}

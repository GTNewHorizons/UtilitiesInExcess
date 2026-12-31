package com.fouristhenumber.utilitiesinexcess.common.blocks;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockDecorativeGlass extends BlockGlass {

    private static final int META_VALUES = 13;

    public BlockDecorativeGlass() {
        super(Material.glass, false);
        setBlockName("decorative_glass");
        setHardness(0.3F);
        setResistance(0.3F);
        setStepSound(soundTypeGlass);
    }

    @Override
    public float getBlockHardness(World worldIn, int x, int y, int z) {
        if (worldIn == null) return 0.3f;
        int meta = worldIn.getBlockMetadata(x, y, z);
        return switch (meta) {
            case 5, 11 -> 4F;
            default -> 0.3F;
        };
    }

    @Override
    public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double exX, double exY,
        double exZ) {
        int meta = world.getBlockMetadata(x, y, z);
        return switch (meta) {
            case 5, 11 -> 800F;
            default -> 0.3F;
        };
    }

    // Dark Glass and Reinforced Dark Glass have the blackout curtain effect
    @Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        return meta == 10 || meta == 11 ? 255 : super.getLightOpacity(world, x, y, z);
    }

    // Glowing Glass
    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 7 ? 10 : super.getLightValue();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        Block block = world.getBlock(x, y, z);
        if (block == this) {
            int neighborMeta = world.getBlockMetadata(x, y, z);
            int currentMeta = world.getBlockMetadata(
                x - Facing.offsetsXForSide[side],
                y - Facing.offsetsYForSide[side],
                z - Facing.offsetsZForSide[side]);
            return neighborMeta != currentMeta;
        }
        return super.shouldSideBeRendered(world, x, y, z, side);
    }

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < META_VALUES; ++i) {
            list.add(new ItemStack(itemIn, 1, i));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        icons = new IIcon[META_VALUES];
        for (int i = 0; i < META_VALUES; i++) {
            icons[i] = iconRegister.registerIcon("utilitiesinexcess:glass_" + i);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta < 0 || meta >= icons.length) {
            meta = 0;
        }
        return icons[meta];
    }

    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 1;
    }

    public static class ItemBlockDecorativeGlass extends ItemBlock {

        public ItemBlockDecorativeGlass(Block block) {
            super(block);
            this.setHasSubtypes(true);
            this.setMaxDamage(0);
        }

        @Override
        public int getMetadata(int damage) {
            return damage;
        }

        @Override
        public String getUnlocalizedName(final ItemStack stack) {
            return this.getUnlocalizedName() + "." + stack.getItemDamage();
        }
    }
}

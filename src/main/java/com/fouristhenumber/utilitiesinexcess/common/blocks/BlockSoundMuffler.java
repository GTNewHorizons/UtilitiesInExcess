package com.fouristhenumber.utilitiesinexcess.common.blocks;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntitySoundMuffler;
import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;
import com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil;

public class BlockSoundMuffler extends BlockContainer {

    public BlockSoundMuffler() {
        super(Material.sponge);
        setStepSound(soundTypeCloth);
        setBlockName("sound_muffler");
        setBlockTextureName("utilitiesinexcess:sound_muffler");
        setHardness(0.8f);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntitySoundMuffler();
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntitySoundMuffler muffler) {
            muffler.onInputChanged();
        }
    }

    @Override
    public void onBlockAdded(World worldIn, int x, int y, int z) {
        TileEntity te = worldIn.getTileEntity(x, y, z);
        if (te instanceof TileEntitySoundMuffler muffler) {
            muffler.onInputChanged();
        }
    }

    public static class ItemBlockSoundMuffler extends ItemBlock {

        public ItemBlockSoundMuffler(Block block) {
            super(block);
        }

        @Override
        public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean bool) {
            String formatted = StatCollector.translateToLocalFormatted(
                "uie.desc.tile.sound_muffler.range",
                NumberFormatUtil.formatNumber(BlockConfig.mufflers.soundMufflerRange));
            tooltip.add(formatted);
            tooltip.add(
                StatCollector.translateToLocalFormatted(
                    "uie.desc.tile.sound_muffler.volume",
                    NumberFormatUtil.formatNumber(BlockConfig.mufflers.soundMufflerReduction)));
        }
    }

    @Override
    public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        return 30;
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        return 30;
    }
}

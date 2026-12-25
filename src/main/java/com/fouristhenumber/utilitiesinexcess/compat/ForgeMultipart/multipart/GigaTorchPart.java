package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.render.BlockMetaOverrideWorld;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.render.MetaOverrideWorld;
import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;
import com.gtnewhorizon.gtnhlib.client.model.ModelISBRH;

import codechicken.lib.vec.Cuboid6;
import codechicken.multipart.JsonModeledPart;
import codechicken.multipart.minecraft.McBlockPart;

public class GigaTorchPart extends McBlockPart implements JsonModeledPart {

    public static Cuboid6 bounds = new Cuboid6(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
    public static final String name = "ue_gigatorch";

    @Override
    public String getType() {
        return name;
    }

    @Override
    public Block getBlock() {
        return ModBlocks.GIGA_TORCH.get();
    }

    @Override
    public Cuboid6 getBounds() {
        return bounds;
    }

    @Override
    public Iterable<Cuboid6> getCollisionBoxes() {
        ArrayList<Cuboid6> list = new ArrayList<Cuboid6>();
        list.add(bounds);
        return list;
    }

    @Override
    public void onWorldJoin() {
        TileEntity tile = this.tile();
        UtilitiesInExcess.proxy.mobSpawnBlockChecks.put(
            tile.getWorldObj().provider.dimensionId,
            tile.xCoord,
            tile.yCoord,
            tile.zCoord,
            BlockConfig.gigaTorch.gigaTorchRange);
    }

    @Override
    public void onWorldSeparate() {
        TileEntity tile = this.tile();
        UtilitiesInExcess.proxy.mobSpawnBlockChecks
            .remove(tile.getWorldObj().provider.dimensionId, tile.xCoord, tile.yCoord, tile.zCoord);
    }

    @Override
    public IIcon getBrokenIcon(int side) {
        return ModelISBRH.INSTANCE.get()
            .getParticleIcon(new BlockMetaOverrideWorld(world(), x(), y(), z(), 0, this.getBlock()), x(), y(), z());
    }

    @Override
    public IBlockAccess getRenderWorld() {
        return new MetaOverrideWorld(world(), x(), y(), z(), 0);
    }
}

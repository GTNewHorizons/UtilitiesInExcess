package com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.gtnewhorizons.postea.api.BlockAccessCompat;
import com.gtnewhorizons.postea.utility.BlockInfo;
import com.gtnewhorizons.postea.utility.PosteaUtilities;

public class CollectorTransformation {

    public static BlockInfo transform(NBTTagCompound _oldTag, World world, Chunk chunk) {
        int oldMeta = BlockAccessCompat.getBlockMetaAtTE(_oldTag, chunk);
        int newMeta = switch (oldMeta) {
            case 0 -> 0;
            case 1 -> 1;
            case 2 -> 3;
            case 3 -> 2;
            case 4 -> 5;
            case 5 -> 4;
            default -> oldMeta;
        };
        return new BlockInfo(ModBlocks.COLLECTOR.get(), newMeta, (oldTag) -> {
            NBTTagCompound tag = PosteaUtilities.cleanseNBT("TileEntityCollectorUIE", oldTag);
            tag.setFloat("range", (float) (oldTag.getByte("Range") / 2));
            return tag;
        });
    }
}

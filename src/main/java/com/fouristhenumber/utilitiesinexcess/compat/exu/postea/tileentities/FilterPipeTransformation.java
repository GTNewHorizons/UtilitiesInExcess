package com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.gtnewhorizons.postea.utility.BlockInfo;
import com.gtnewhorizons.postea.utility.PosteaUtilities;

public class FilterPipeTransformation {

    public static BlockInfo transform(NBTTagCompound _oldTag, World world, Chunk chunk) {
        return new BlockInfo(ModBlocks.TRANSFER_PIPE.get(), 2, FilterPipeTransformation::transform);
    }

    private static NBTTagCompound transform(NBTTagCompound oldTag) {
        NBTTagCompound tag = PosteaUtilities.cleanseNBT("TileEntityFilterPipeUIE", oldTag);
        NBTTagList filters = new NBTTagList();

        NBTTagCompound oldFilters = oldTag.getCompoundTag("items");
        for (int i = 0; i < 6; i++) {
            if (oldFilters.hasKey("item_" + i)) {
                NBTTagCompound item = oldFilters.getCompoundTag("item_" + i);
                item.setInteger("Slot", i);
                filters.appendTag(item);
            }
        }
        tag.setTag("Items", filters);
        return tag;
    }
}

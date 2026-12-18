package com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.gtnewhorizon.gtnhlib.geometry.Orientation;
import com.gtnewhorizons.postea.api.BlockAccessCompat;
import com.gtnewhorizons.postea.api.TileEntityReplacementManager;
import com.gtnewhorizons.postea.utility.BlockInfo;

public class FilingCabinetTransformation {

    public static BlockInfo transform(NBTTagCompound tag, World world, Chunk chunk) {
        int meta = BlockAccessCompat.getBlockMetaAtTE(tag, chunk);
        return new BlockInfo(ModBlocks.FILING_CABINET.get(), getTargetMeta(meta), (t) -> transformNBT(t, meta));
    }

    private static NBTTagCompound transformNBT(NBTTagCompound oldTag, int meta) {
        NBTTagCompound tag = TileEntityReplacementManager.createTETagAtSamePosition(
            meta < 8 ? "TileEntityFilingCabinetBasicUIE" : "TileEntityFilingCabinetAdvancedUIE",
            oldTag);

        tag.setInteger("orientation", getOrientation(meta));
        tag.setTag("Inventory", transformInventory(oldTag, meta));

        return tag;
    }

    public static NBTTagCompound transformInventory(NBTTagCompound oldTag, int meta) {
        NBTTagCompound inventoryTag = new NBTTagCompound();
        NBTTagList inventoryList = new NBTTagList();

        int i = 0;
        while (oldTag.hasKey("item_" + i)) {
            String itemKey = "item_" + i;
            NBTTagCompound item = oldTag.getCompoundTag(itemKey);

            item.setInteger("Count", item.getInteger("Size"));
            item.setInteger("Slot", i);

            inventoryList.appendTag(item);
            oldTag.removeTag(itemKey);
            i++;
        }

        inventoryTag.setTag("Items", inventoryList);
        inventoryTag.setInteger("Size", getTargetMeta(meta) == 0 ? 256 : 512);

        return inventoryTag;
    }

    public static int getTargetMeta(int meta) {
        return meta < 8 ? 0 : 1;
    }

    private static int getOrientation(int meta) {
        return switch (meta) {
            case 2, 8 -> Orientation.NORTH_NORTH.ordinal();
            case 3, 9 -> Orientation.SOUTH_SOUTH.ordinal();
            case 4, 10 -> Orientation.WEST_WEST.ordinal();
            default -> Orientation.EAST_EAST.ordinal();
        };
    }
}

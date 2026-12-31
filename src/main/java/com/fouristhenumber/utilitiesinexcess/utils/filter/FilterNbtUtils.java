package com.fouristhenumber.utilitiesinexcess.utils.filter;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.fouristhenumber.utilitiesinexcess.transfer.upgrade.TransferUpgrade;

public final class FilterNbtUtils {

    public static final int MAX_FILTER_DEPTH = 3;
    public static final int MAX_FILTER_SLOTS = 9;

    private FilterNbtUtils() {}

    public static void trimDepth(ItemStack filter) {
        trimDepth(filter, 0);
    }

    private static void trimDepth(ItemStack filter, int depth) {
        if (filter == null || filter.getItem() == null
            || TransferUpgrade.getUpgrade(filter) != TransferUpgrade.FILTER
            || !filter.hasTagCompound()) {
            return;
        }

        NBTTagCompound tag = filter.getTagCompound();
        if (depth >= MAX_FILTER_DEPTH) {
            tag.removeTag("Items");
            return;
        }

        NBTTagList items = tag.getTagList("Items", 10);
        int count = Math.min(items.tagCount(), MAX_FILTER_SLOTS);
        if (count < items.tagCount()) {
            NBTTagList boundedItems = new NBTTagList();
            for (int i = 0; i < count; i++) {
                boundedItems.appendTag(items.getCompoundTagAt(i));
            }
            tag.setTag("Items", boundedItems);
            items = boundedItems;
        }
        for (int i = 0; i < count; i++) {
            NBTTagCompound itemTag = items.getCompoundTagAt(i);
            ItemStack contained = ItemStack.loadItemStackFromNBT(itemTag);
            if (contained != null && contained.getItem() != null
                && TransferUpgrade.getUpgrade(contained) == TransferUpgrade.FILTER) {
                trimDepth(contained, depth + 1);
                contained.writeToNBT(itemTag);
            }
        }
    }
}

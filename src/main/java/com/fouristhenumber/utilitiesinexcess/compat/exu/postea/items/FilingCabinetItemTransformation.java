package com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items;

import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.FilingCabinetTransformation;
import com.gtnewhorizons.postea.api.IDExtenderCompat;
import com.gtnewhorizons.postea.api.IItemStackTransformationHandler;

public class FilingCabinetItemTransformation implements IItemStackTransformationHandler {

    @Override
    public boolean apply(String originalId, NBTTagCompound stack) {
        int meta = stack.getInteger("Damage");

        IDExtenderCompat.setItemStackID(stack, Item.getIdFromItem(ModBlocks.FILING_CABINET.getItem()));

        NBTTagCompound itemTag = stack.getCompoundTag("tag");

        if (itemTag.hasKey("item_0")) {
            NBTTagCompound cabinetData = new NBTTagCompound();

            cabinetData.setTag("Inventory", FilingCabinetTransformation.transformInventory(itemTag, meta));

            itemTag.setTag("CabinetData", cabinetData);
            stack.setTag("tag", itemTag);
        }

        return true;
    }
}

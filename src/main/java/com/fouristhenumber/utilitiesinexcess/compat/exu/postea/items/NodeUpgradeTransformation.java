package com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items;

import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;

import com.fouristhenumber.utilitiesinexcess.ModItems;
import com.gtnewhorizons.postea.api.IDExtenderCompat;
import com.gtnewhorizons.postea.api.IItemStackTransformationHandler;

public class NodeUpgradeTransformation implements IItemStackTransformationHandler {

    @Override
    public boolean apply(String originalId, NBTTagCompound stack) {
        IDExtenderCompat.setItemStackID(stack, Item.getIdFromItem(ModItems.UPGRADE.get()));
        int meta = stack.getInteger("Damage");
        // Ender transmitter/receiver
        if (meta == 5 || meta == 6) {
            NBTTagCompound tag = stack.getCompoundTag("tag");
            tag.removeTag("RepairCost");
            tag.removeTag("XU:owner");
            if (tag.hasKey("display")) {
                String frequency = tag.getCompoundTag("display")
                    .getString("Name");
                tag.setString("Frequency", frequency);
                tag.removeTag("display");
            }
            stack.setTag("tag", tag);
        }
        // TODO: Filters
        if (meta == 1) {

        }
        if (meta == 10) {

        }

        return true;
    }
}

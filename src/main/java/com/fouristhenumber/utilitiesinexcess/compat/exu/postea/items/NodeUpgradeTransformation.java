package com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items;

import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.fouristhenumber.utilitiesinexcess.ModItems;
import com.gtnewhorizons.postea.api.IDExtenderCompat;
import com.gtnewhorizons.postea.api.IItemStackTransformationHandler;

public class NodeUpgradeTransformation implements IItemStackTransformationHandler {

    @Override
    public boolean apply(String originalId, NBTTagCompound stack) {
        IDExtenderCompat.setItemStackID(stack, Item.getIdFromItem(ModItems.TRANSFER_UPGRADE.get()));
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
        // Filter and Advanced Filter
        if (meta == 1 || meta == 10) {
            NBTTagCompound tag = stack.getCompoundTag("tag");
            int mode = 0;
            if (tag.hasKey("Inverted")) {
                mode += 1;
                tag.removeTag("Inverted");
            }
            if (tag.hasKey("FuzzyMeta")) {
                mode += 2;
                tag.removeTag("FuzzyMeta");
            }
            if (tag.hasKey("FuzzyNBT")) {
                mode += 4;
                tag.removeTag("FuzzyNBT");
            }
            if (mode != 0) tag.setInteger("Mode", mode);
            if (meta == 1) {
                NBTTagList filters = new NBTTagList();
                for (int i = 0; i < 9; i++) {
                    if (tag.hasKey("items_" + i)) {
                        NBTTagCompound item = tag.getCompoundTag("items_" + i);
                        item.setInteger("Slot", i);
                        filters.appendTag(item);
                        tag.removeTag("items_" + i);
                    }
                }
                if (filters.tagCount() > 0) tag.setTag("Items", filters);
            } else if (tag.hasKey("Matcher")) {
                int matcher = switch (tag.getString("Matcher")) {
                    case "Block" -> 1;
                    case "Item" -> 2;
                    case "HasSubTypes" -> 3;
                    case "StackSize1" -> 4;
                    case "StackSize64" -> 5;
                    case "OreDicOre" -> 6;
                    case "OreDicIngot" -> 7;
                    case "OreDicNugget" -> 8;
                    case "OreDicBlock" -> 9;
                    case "OreDicGem" -> 10;
                    case "OreDicDust" -> 11;
                    case "EnergyItem" -> 12;
                    case "EnergyItemEmpty" -> 13;
                    case "EnergyItem<50" -> 14;
                    case "EnergyItemFull" -> 15;
                    case "Food" -> 16;
                    case "Smeltable" -> 17;
                    case "Enchanted" -> 18;
                    case "Enchantable" -> 19;
                    case "HasContainerItem" -> 20;
                    case "DurabilityBarShown" -> 21;
                    case "DurabilityBarFull" -> 22;
                    case "DurabilityBar<90" -> 23;
                    case "DurabilityBar<50" -> 24;
                    case "DurabilityBar<10" -> 25;
                    case "DurabilityBarEmpty" -> 26;
                    case "HasDisplayName" -> 27;
                    case "Repairable" -> 28;
                    case "HasDispenserBehaviour" -> 29;
                    case "Plantable" -> 30;
                    default -> 0;
                };
                tag.removeTag("Matcher");
                tag.setInteger("AdvMode", matcher);
            }
        }
        return true;
    }
}

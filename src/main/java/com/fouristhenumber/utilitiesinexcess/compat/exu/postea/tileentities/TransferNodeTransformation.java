package com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.gtnewhorizons.postea.api.BlockAccessCompat;
import com.gtnewhorizons.postea.utility.BlockInfo;
import com.gtnewhorizons.postea.utility.PosteaUtilities;

public class TransferNodeTransformation {

    public static BlockInfo transform(NBTTagCompound _oldTag, World world, Chunk chunk) {
        int meta = BlockAccessCompat.getBlockMetaAtTE(_oldTag, chunk);
        if (meta < 6)
            return new BlockInfo(ModBlocks.TRANSFER_NODE.get(), meta * 2, TransferNodeTransformation::transformItem);
        if (meta < 12) return new BlockInfo(
            ModBlocks.TRANSFER_NODE.get(),
            (meta * 2) - 11,
            TransferNodeTransformation::transformFluid);
        return new BlockInfo(
            ModBlocks.TRANSFER_NODE_ENERGY.get(),
            meta - 12,
            TransferNodeTransformation::transformEnergy);
    }

    private static NBTTagCompound transformItem(NBTTagCompound oldTag) {
        NBTTagCompound tag = PosteaUtilities.cleanseNBT("TileEntityItemTransferNodeUIE", oldTag);
        tag.setTag("Buffer", oldTag.getTag("bufferItem"));

        return transformUpgrades(oldTag, tag);
    }

    private static NBTTagCompound transformFluid(NBTTagCompound oldTag) {
        NBTTagCompound tag = PosteaUtilities.cleanseNBT("TileEntityFluidTransferNodeUIE", oldTag);
        tag.setTag("Fluid", oldTag.getTag("buffer"));
        return transformUpgrades(oldTag, tag);
    }

    private static NBTTagCompound transformEnergy(NBTTagCompound oldTag) {
        NBTTagCompound tag = PosteaUtilities.cleanseNBT("TileEntityEnergyTransferNodeUIE", oldTag);
        tag.setTag("Energy", oldTag.getTag("Energy"));
        return transformUpgrades(oldTag, tag);
    }

    private static NBTTagCompound transformUpgrades(NBTTagCompound oldTag, NBTTagCompound tag) {
        NBTTagList upgradesList = new NBTTagList();
        for (int i = 0; i < 6; i++) {
            if (oldTag.hasKey("upgrade_" + i)) {
                ItemStack stack = ItemStack.loadItemStackFromNBT(oldTag.getCompoundTag("upgrade_" + i));
                NBTTagCompound nbttagcompound = new NBTTagCompound();
                nbttagcompound.setByte("Slot", (byte) i);
                stack.writeToNBT(nbttagcompound);
                upgradesList.appendTag(nbttagcompound);
            }
        }
        tag.setTag("Upgrades", upgradesList);
        return tag;
    }
}

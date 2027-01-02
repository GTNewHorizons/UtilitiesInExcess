package com.fouristhenumber.utilitiesinexcess.utils;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class ItemStackInventory implements IInventory {

    public static final int MAX_STORED_ENTRIES = 9;

    private final int size;
    private final ItemStack[] filters;
    private final int stackLimit;
    private boolean dirty = false;
    private boolean allowReplacingFilledSlots;

    public ItemStackInventory(ItemStack stack, int size, int stackLimit) {
        this.stackLimit = stackLimit;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null) {
            nbt = new NBTTagCompound();
        }

        int storedSize = nbt.hasKey("size") ? nbt.getInteger("size") : size;
        this.size = Math.clamp(storedSize, 0, Math.max(0, size));
        this.filters = new ItemStack[this.size];

        NBTTagList list = nbt.getTagList("Items", 10);

        for (int i = 0; i < Math.min(list.tagCount(), this.size); i++) {
            NBTTagCompound itemTag = list.getCompoundTagAt(i);

            int slot = itemTag.getByte("Slot") & 255;

            if (slot >= 0 && slot < this.size) {
                filters[slot] = ItemStack.loadItemStackFromNBT(itemTag);
                if (filters[slot] != null && filters[slot].stackSize > stackLimit) {
                    filters[slot].stackSize = stackLimit;
                }
            }
        }
    }

    public void writeInventoryToStack(EntityPlayer player, int slot, ItemStack expectedStack) {
        if (!dirty || player.getEntityWorld().isRemote) {
            return;
        }
        if (expectedStack == null || slot < 0 || slot >= player.inventory.getSizeInventory()) {
            return;
        }
        ItemStack currentStack = player.inventory.getStackInSlot(slot);
        if (!ItemStack.areItemStacksEqual(currentStack, expectedStack)) {
            return;
        }
        if (currentStack.stackTagCompound == null) {
            currentStack.stackTagCompound = new NBTTagCompound();
        }
        NBTTagCompound compound = currentStack.stackTagCompound;
        compound.setInteger("size", filters.length);
        NBTTagList itemList = new NBTTagList();
        for (int i = 0; i < filters.length; i++) {
            ItemStack stack = filters[i];
            if (stack != null) {
                NBTTagCompound itemCompound = new NBTTagCompound();
                itemCompound.setByte("Slot", (byte) i);
                stack.writeToNBT(itemCompound);
                itemList.appendTag(itemCompound);
            }
        }
        compound.setTag("Items", itemList);
    }

    public static List<ItemStack> getInventoryContentsFromStack(ItemStack itemInventory) {
        if (itemInventory == null || itemInventory.getItem() == null || !itemInventory.hasTagCompound()) {
            return null;
        }

        NBTTagCompound compound = itemInventory.stackTagCompound;

        if (!compound.hasKey("Items")) {
            return null;
        }

        NBTTagList itemList = compound.getTagList("Items", 10); // 10 = NBTTagCompound
        int count = Math.min(itemList.tagCount(), MAX_STORED_ENTRIES);
        List<ItemStack> contents = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            NBTTagCompound itemCompound = itemList.getCompoundTagAt(i);
            ItemStack stack = ItemStack.loadItemStackFromNBT(itemCompound);
            if (stack != null && stack.getItem() != null) contents.add(stack);
        }

        return contents;
    }

    @Override
    public int getSizeInventory() {
        return size;
    }

    @Override
    public ItemStack getStackInSlot(int slotIn) {
        return filters[slotIn];
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        return ItemStackInventory.decrStackSizeInItemStackArray(index, count, filters, this);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        return filters[index];
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (stack != null) {
            stack = stack.copy();
            stack.stackSize = Math.min(stack.stackSize, stackLimit);
        }
        filters[index] = stack;
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "upgrade_inventory";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return stackLimit;
    }

    @Override
    public void markDirty() {
        this.dirty = true;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return false;
    }

    @Override
    public void openInventory() {

    }

    @Override
    public void closeInventory() {

    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return index >= 0 && index < filters.length
            && (stack == null || filters[index] == null || allowReplacingFilledSlots);
    }

    public void setAllowReplacingFilledSlots(boolean allowReplacingFilledSlots) {
        this.allowReplacingFilledSlots = allowReplacingFilledSlots;
    }

    public static ItemStack decrStackSizeInItemStackArray(int index, int count, ItemStack[] arr, IInventory inv) {
        if (arr[index] == null) {
            return null;
        }

        ItemStack itemstack;
        if (arr[index].stackSize <= count) {
            itemstack = arr[index];
            arr[index] = null;
        } else {
            itemstack = arr[index].splitStack(count);

            if (arr[index].stackSize == 0) {
                arr[index] = null;
            }
        }

        if (inv != null) {
            inv.markDirty();
        }
        return itemstack;
    }

    public static ItemStack decrStackSize(int count, IInventory inv) {
        ItemStack item = inv.getStackInSlot(0);

        if (item == null) {
            return null;
        }

        ItemStack result;

        if (item.stackSize <= count) {
            result = item;
            inv.setInventorySlotContents(0, null);
        } else {
            result = item.splitStack(count);

            if (item.stackSize == 0) {
                inv.setInventorySlotContents(0, null);
            }
        }

        inv.markDirty();
        return result;
    }

}

package com.fouristhenumber.utilitiesinexcess.common.tileentities.generators;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.item.IItemHandler;
import com.cleanroommc.modularui.utils.item.InvWrapper;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.slot.ItemSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.cleanroommc.modularui.widgets.slot.SlotGroup;

public abstract class TileEntityBaseGeneratorWithItemFuel extends TileEntityBaseGenerator implements IInventory {

    protected ItemStack fuelStack = null;

    public TileEntityBaseGeneratorWithItemFuel(int capacity) {
        super(capacity);
    }

    /** Override to define how much RF per tick a given fuel stack provides. */
    protected abstract int getRFPerTick(ItemStack stack);

    /** Override to define burn time for a given fuel stack. */
    protected abstract double getFuelBurnTime(ItemStack stack);

    @Override
    protected String getGUIName() {
        return getInventoryName();
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        fuelStack = stack;
        this.markDirty();
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(net.minecraft.entity.player.EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return fuelStack;
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        if (fuelStack != null && count > 0) {
            ItemStack stack;
            if (fuelStack.stackSize <= count) {
                stack = fuelStack;
                fuelStack = null;
            } else {
                stack = fuelStack.splitStack(count);
                if (fuelStack.stackSize <= 0) {
                    fuelStack = null;
                }
            }
            this.markDirty();
            return stack;
        }
        return null;
    }

    @Override
    protected boolean consumeFuel() {
        if (fuelStack == null || fuelStack.stackSize <= 0 || fuelStack.getItem() == null) {
            return false;
        }
        double fuelBurnTime = getFuelBurnTime(fuelStack);
        if (fuelBurnTime <= 0 || energyStorage.getEnergyStored() >= energyStorage.getMaxEnergyStored()
            || !isItemValidForSlot(0, fuelStack)) {
            return false;
        }

        currentRFPerTick = getRFPerTick(fuelStack);

        int fuelCount = 1;
        if (fuelStack.getItem()
            .getContainerItem(fuelStack) == null) {
            int tierBurnLimit = Math.max(1, multiplier);
            double energyPerFuel = fuelBurnTime * currentRFPerTick;
            long bufferSpace = energyStorage.getMaxEnergyStored() - energyStorage.getEnergyStored();
            int bufferFuelLimit = energyPerFuel > 0 ? (int) Math.max(1, bufferSpace / energyPerFuel) : 1;
            int tierFuelLimit = Math.max(1, (int) (tierBurnLimit / fuelBurnTime));
            int fuelLimit = Math.min(tierFuelLimit, bufferFuelLimit);
            fuelCount = Math.max(1, Math.min(fuelLimit, fuelStack.stackSize));
        }

        currentFuelBurnTime = Math.max(1, (int) Math.ceil(fuelBurnTime * fuelCount));
        currentFuelEnergyRemaining = Math.round(fuelBurnTime * fuelCount * currentRFPerTick);
        fuelStack.stackSize -= fuelCount;
        if (fuelStack.stackSize <= 0) {
            fuelStack = fuelStack.getItem()
                .getContainerItem(fuelStack);
        }
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("FuelStack")) {
            fuelStack = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("FuelStack"));
        } else {
            fuelStack = null;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (fuelStack != null) {
            NBTTagCompound fuelStackTag = new NBTTagCompound();
            fuelStack.writeToNBT(fuelStackTag);
            tag.setTag("FuelStack", fuelStackTag);
        }
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        ModularPanel panel = super.buildUI(data, syncManager, settings);

        SlotGroup slotGroup = new SlotGroup("fuel_slot", 1);

        IItemHandler itemHandler = new InvWrapper(this);
        ModularSlot slot = new ModularSlot(itemHandler, 0).slotGroup(slotGroup);

        panel.child(
            new ItemSlot().slot(slot)
                .horizontalCenter()
                .top(34));

        return panel;
    }
}

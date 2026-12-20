package com.fouristhenumber.utilitiesinexcess.common.tileentities;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileEntityRedstoneClock extends TileEntity {

    private boolean powered = false;
    private boolean outputOn = false;
    private boolean initialized = false;
    private int timer = 20;
    private int pulseTicksRemaining = 0;

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;

        if (!initialized) {
            initialized = true;
            powered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
            if (powered) timer = 20;
        }

        boolean prevOutput = outputOn;

        if (outputOn) {
            if (pulseTicksRemaining > 0) {
                pulseTicksRemaining--;
            } else {
                outputOn = false;
                timer = 18;
            }
        } else if (powered) {
            timer = 20;
            pulseTicksRemaining = 0;
        } else if (timer > 0) {
            timer--;
            if (timer == 0) {
                outputOn = true;
                pulseTicksRemaining = 1;
            }
        }

        if (prevOutput != outputOn) updateBlockState();
    }

    public void onInputChanged() {
        boolean newPowered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
        if (newPowered != powered) {
            powered = newPowered;
            if (powered) timer = 20;
        }
    }

    private void updateBlockState() {
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        int newMeta = outputOn ? 1 : 0;

        if (meta != newMeta) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, newMeta, 3);
        }
    }

    public int getOutputPower() {
        return outputOn ? 15 : 0;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        powered = nbt.getBoolean("powered");
        outputOn = nbt.getBoolean("outputOn");
        timer = nbt.getInteger("timer");
        pulseTicksRemaining = nbt.getInteger("pulseTicksRemaining");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("powered", powered);
        nbt.setBoolean("outputOn", outputOn);
        nbt.setInteger("timer", timer);
        nbt.setInteger("pulseTicksRemaining", pulseTicksRemaining);
    }
}

package com.fouristhenumber.utilitiesinexcess.common.tileentities;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fluids.IFluidHandler;

import com.fouristhenumber.utilitiesinexcess.common.tileentities.utils.LoadableTE;
import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;

public class TileEntitySmartPump extends LoadableTE implements IEnergyReceiver, IFluidHandler {

    protected EnergyStorage energyStorage = new EnergyStorage(BlockConfig.smartPump.smartPumpEnergyStorage);

    boolean stalled = false;
    boolean finished = false;

    private int chunkX;
    private int chunkZ;

    private byte xInChunk = 0;
    private byte zInChunk = 0;

    private int currentY = Integer.MIN_VALUE;

    private byte currentChunk = 0;

    FluidTank tank = new FluidTank(1000);

    private static final int[][] CHUNK_OFFSETS = { { 0, 0 }, { 0, 1 }, { 1, 0 }, { 0, -1 }, { -1, 0 }, { 0, 2 },
        { 1, 1 }, { 2, 0 }, { 1, -1 }, { 0, -2 }, { -1, -1 }, { -2, 0 }, { -1, 1 }, { 0, 3 }, { 1, 2 }, { 2, 1 },
        { 3, 0 }, { 2, -1 }, { 1, -2 }, { 0, -3 }, { -1, -2 }, { -2, -1 }, { -3, 0 }, { -2, 1 }, { -1, 2 }, { 0, 4 },
        { 1, 3 }, { 2, 2 }, { 3, 1 }, { 4, 0 }, { 3, -1 }, { 2, -2 }, { 1, -3 }, { 0, -4 }, { -1, -3 }, { -2, -2 },
        { -3, -1 }, { -4, 0 }, { -3, 1 }, { -2, 2 }, { -1, 3 }, { 0, 5 }, { 1, 4 }, { 2, 3 }, { 3, 2 }, { 4, 1 },
        { 5, 0 }, { 4, -1 }, { 3, -2 }, { 2, -3 }, { 1, -4 }, { 0, -5 }, { -1, -4 }, { -2, -3 }, { -3, -2 }, { -4, -1 },
        { -5, 0 }, { -4, 1 }, { -3, 2 }, { -2, 3 }, { -1, 4 } };

    /** How many chunks out the pump's diamond of chunks reaches. */
    public static final int CHUNK_RADIUS = Arrays.stream(CHUNK_OFFSETS)
        .mapToInt(offset -> Math.abs(offset[0]) + Math.abs(offset[1]))
        .max()
        .getAsInt();

    @Override
    public boolean keepsItselfLoaded() {
        return !finished;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || finished) return;

        if (currentY == Integer.MIN_VALUE) {
            currentY = yCoord - 1;
            chunkX = xCoord >> 4;
            chunkZ = zCoord >> 4;
        }
        if (!stalled || worldObj.getTotalWorldTime() % BlockConfig.smartPump.smartPumpStallCooldown == 0) {
            stalled = false;

            if (tank.getFluidAmount() > 0) {
                if (worldObj.getTileEntity(xCoord, yCoord + 1, zCoord) instanceof IFluidHandler fluidHandler) {
                    int canDrain = fluidHandler.fill(ForgeDirection.DOWN, tank.getFluid(), false);
                    fluidHandler.fill(
                        ForgeDirection.DOWN,
                        drain(
                            ForgeDirection.UP,
                            new FluidStack(
                                tank.getFluid()
                                    .getFluid(),
                                canDrain),
                            true),
                        true);
                }
            }

            scanStep();
        }
    }

    public boolean isFinished() {
        return finished;
    }

    public int getWorkingX() {
        return ((chunkX + CHUNK_OFFSETS[currentChunk][0]) * 16) + xInChunk;
    }

    public int getWorkingY() {
        return currentY;
    }

    public int getWorkingZ() {
        return ((chunkZ + CHUNK_OFFSETS[currentChunk][1]) * 16) + zInChunk;
    }

    private void scanStep() {
        int worldX = getWorkingX();
        int worldZ = getWorkingZ();

        Block block = worldObj.getBlock(worldX, currentY, worldZ);
        int metadata = worldObj.getBlockMetadata(worldX, currentY, worldZ);
        FluidStack fluid = null;


        if (block == Blocks.water) {
            if (metadata == 0) fluid = new FluidStack(FluidRegistry.WATER, 1000);
        } else if (block == Blocks.lava) {
            if (metadata == 0) fluid = new FluidStack(FluidRegistry.LAVA, 1000);
        } else if (block instanceof IFluidBlock fluidBlock) {
            fluid = fluidBlock.drain(worldObj, worldX, currentY, worldZ, false);
        }

        if (fluid == null) {
            advanceColumn();
            return;
        }

        if (tank.fill(fluid, false) >= fluid.amount
            && getEnergyStored(ForgeDirection.UNKNOWN) >= BlockConfig.smartPump.smartPumpEnergyUsePerBlock) {
            energyStorage.extractEnergy(BlockConfig.smartPump.smartPumpEnergyUsePerBlock, false);
            tank.fill(fluid, true);

            worldObj.setBlock(worldX, currentY, worldZ, Blocks.stone, 1, 2);
            currentY--;

            if (currentY < 0) {
                advanceColumn();
            }
        } else {
            stalled = true;
        }
    }

    private void advanceColumn() {
        currentY = yCoord - 1;

        xInChunk++;

        if (xInChunk >= 16) {
            xInChunk = 0;
            zInChunk++;

            if (zInChunk >= 16) {

                // Release the finished chunk
                unloadChunkShifted(chunkX + CHUNK_OFFSETS[currentChunk][0], chunkZ + CHUNK_OFFSETS[currentChunk][1]);

                if (currentChunk < CHUNK_OFFSETS.length - 1) {
                    zInChunk = 0;
                    currentChunk++;

                    // Load the next chunk
                    loadChunkShifted(chunkX + CHUNK_OFFSETS[currentChunk][0], chunkZ + CHUNK_OFFSETS[currentChunk][1]);

                } else {
                    finished = true;
                    // Release own chunk
                    invalidateTicket();
                }
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);

        tag.setBoolean("finished", finished);
        tag.setByte("xInChunk", xInChunk);
        tag.setByte("zInChunk", zInChunk);
        tag.setInteger("chunkX", chunkX);
        tag.setInteger("chunkZ", chunkZ);
        tag.setInteger("currentY", currentY);
        tag.setByte("currentChunk", currentChunk);

        energyStorage.writeToNBT(tag);
        tank.writeToNBT(tag);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);

        finished = tag.getBoolean("finished");
        xInChunk = tag.getByte("xInChunk");
        zInChunk = tag.getByte("zInChunk");
        chunkX = tag.getInteger("chunkX");
        chunkZ = tag.getInteger("chunkZ");
        currentY = tag.getInteger("currentY");
        currentChunk = tag.getByte("currentChunk");

        energyStorage.readFromNBT(tag);
        tank.readFromNBT(tag);
    }

    // Chunkload existing progress on initial world load
    @Override
    public void receiveTicketOnLoad(ForgeChunkManager.Ticket ticket) {
        super.receiveTicketOnLoad(ticket);
        if (!finished) {
            loadChunkShifted(chunkX + CHUNK_OFFSETS[currentChunk][0], chunkZ + CHUNK_OFFSETS[currentChunk][1]);
        }
    }

    // IEnergyReceiver
    @Override
    public int receiveEnergy(ForgeDirection forgeDirection, int i, boolean b) {
        return energyStorage.receiveEnergy(i, b);
    }

    @Override
    public int getEnergyStored(ForgeDirection forgeDirection) {
        return energyStorage.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored(ForgeDirection forgeDirection) {
        return energyStorage.getMaxEnergyStored();
    }

    @Override
    public boolean canConnectEnergy(ForgeDirection forgeDirection) {
        return true;
    }

    // IFluidHandler
    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        return 0;
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        if (resource == null || !resource.isFluidEqual(tank.getFluid())) {
            return null;
        }
        final FluidStack drained = tank.drain(resource.amount, doDrain);

        if (doDrain && drained != null && drained.amount > 0) {
            this.markDirty();
        }
        return drained;
    }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        final FluidStack drained = tank.drain(maxDrain, doDrain);

        if (doDrain && drained != null && drained.amount > 0) {
            this.markDirty();
        }
        return drained;
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid) {
        return false;
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid) {
        return true;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from) {
        return new FluidTankInfo[] { tank.getInfo() };
    }
}

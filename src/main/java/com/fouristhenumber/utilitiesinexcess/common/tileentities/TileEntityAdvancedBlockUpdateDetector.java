package com.fouristhenumber.utilitiesinexcess.common.tileentities;

import java.util.Objects;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityAdvancedBlockUpdateDetector extends TileEntity {

    private boolean isProvidingPower = false;
    private int pulseTimer = 0;
    private final boolean[] scanningOnFace = { true, true, true, true, true, true };
    private final Block[] blockOnPreviousTick = new Block[ForgeDirection.VALID_DIRECTIONS.length];
    private final int[] blockMetadataOnPreviousTick = new int[ForgeDirection.VALID_DIRECTIONS.length];
    private final NBTTagCompound[] tileEntityNBTCompoundOnPreviousTick = new NBTTagCompound[ForgeDirection.VALID_DIRECTIONS.length];

    public void toggleFace(int face) {
        scanningOnFace[face] = !scanningOnFace[face];
    }

    public boolean getScanning(int face) {
        return scanningOnFace[face];
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) {
            return;
        }

        if (isProvidingPower) {
            pulseTimer--;
            if (pulseTimer <= 0) {
                isProvidingPower = false;
                updateBlockState();
                worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
            }
            return;
        }

        for (int i = 0; i < ForgeDirection.VALID_DIRECTIONS.length; i++) {
            if (!scanningOnFace[i]) {
                continue;
            }
            ForgeDirection neighborDirection = ForgeDirection.getOrientation(i);
            int neighborX = xCoord + neighborDirection.offsetX;
            int neighborY = yCoord + neighborDirection.offsetY;
            int neighborZ = zCoord + neighborDirection.offsetZ;
            Block blockOnCurrentTick = worldObj.getBlock(neighborX, neighborY, neighborZ);
            int blockMetadataOnCurrentTick = worldObj.getBlockMetadata(neighborX, neighborY, neighborZ);

            if (blockOnPreviousTick[i] == null) {
                blockOnPreviousTick[i] = blockOnCurrentTick;
                blockMetadataOnPreviousTick[i] = blockMetadataOnCurrentTick;
                tileEntityNBTCompoundOnPreviousTick[i] = readTileEntityNBT(neighborX, neighborY, neighborZ);
                continue;
            }

            if (blockOnCurrentTick != blockOnPreviousTick[i] && !(blockOnCurrentTick == Blocks.redstone_wire)) {
                sendRedstonePulse();
                blockOnPreviousTick[i] = blockOnCurrentTick;
                blockMetadataOnPreviousTick[i] = blockMetadataOnCurrentTick;
                tileEntityNBTCompoundOnPreviousTick[i] = readTileEntityNBT(neighborX, neighborY, neighborZ);
                break;
            }

            if (blockMetadataOnCurrentTick != blockMetadataOnPreviousTick[i]) {
                sendRedstonePulse();
                blockOnPreviousTick[i] = blockOnCurrentTick;
                blockMetadataOnPreviousTick[i] = blockMetadataOnCurrentTick;
                tileEntityNBTCompoundOnPreviousTick[i] = readTileEntityNBT(neighborX, neighborY, neighborZ);
                break;
            }

            if (blockOnCurrentTick.hasTileEntity(blockMetadataOnCurrentTick)) {
                NBTTagCompound tileEntityNBTCompoundOnCurrentTick = readTileEntityNBT(neighborX, neighborY, neighborZ);
                if (tileEntityNBTCompoundOnPreviousTick[i] == null) {
                    tileEntityNBTCompoundOnPreviousTick[i] = tileEntityNBTCompoundOnCurrentTick;
                } else
                    if (!Objects.equals(tileEntityNBTCompoundOnCurrentTick, tileEntityNBTCompoundOnPreviousTick[i])) {
                        sendRedstonePulse();
                        blockOnPreviousTick[i] = blockOnCurrentTick;
                        tileEntityNBTCompoundOnPreviousTick[i] = tileEntityNBTCompoundOnCurrentTick;
                        break;
                    }
            } else {
                tileEntityNBTCompoundOnPreviousTick[i] = null;
            }

            blockOnPreviousTick[i] = blockOnCurrentTick;
        }
    }

    private NBTTagCompound readTileEntityNBT(int x, int y, int z) {
        TileEntity tileEntity = worldObj.getTileEntity(x, y, z);
        if (tileEntity == null) {
            return null;
        }
        NBTTagCompound compound = new NBTTagCompound();
        tileEntity.writeToNBT(compound);
        return compound;
    }

    private void updateBlockState() {
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        int newMeta = isProvidingPower ? 1 : 0;

        if (meta != newMeta) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, newMeta, 3);
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        byte scannedFaces = compound.getByte("faces");
        for (int i = 0; i < ForgeDirection.VALID_DIRECTIONS.length; i++) {
            scanningOnFace[i] = ((scannedFaces >> i) & 1) != 0;
        }
        isProvidingPower = compound.getBoolean("powered");
        pulseTimer = compound.getInteger("pulse");
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        byte scannedFaces = 0;
        for (int i = 0; i < ForgeDirection.VALID_DIRECTIONS.length; i++) {
            scannedFaces += (byte) ((scanningOnFace[i] ? 1 : 0) << i);
        }
        compound.setByte("faces", scannedFaces);
        compound.setBoolean("powered", isProvidingPower);
        compound.setInteger("pulse", pulseTimer);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readFromNBT(pkt.func_148857_g());
    }

    private void sendRedstonePulse() {
        if (!isProvidingPower) {
            isProvidingPower = true;
            pulseTimer = 2;
            updateBlockState();
            worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
            worldObj.scheduleBlockUpdate(xCoord, yCoord, zCoord, getBlockType(), 1);
        }
    }

    public int getOutputPower() {
        return isProvidingPower ? 15 : 0;
    }
}

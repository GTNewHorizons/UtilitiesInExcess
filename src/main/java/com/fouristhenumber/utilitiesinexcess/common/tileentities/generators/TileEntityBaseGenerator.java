package com.fouristhenumber.utilitiesinexcess.common.tileentities.generators;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ProgressWidget;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockBaseGenerator;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyProvider;
import cofh.api.energy.IEnergyReceiver;

public abstract class TileEntityBaseGenerator extends TileEntity implements IEnergyProvider, IGuiHolder<PosGuiData> {

    private final int baseEnergyCapacity;
    protected EnergyStorage energyStorage;
    private int configuredMultiplier = -1;
    protected int burnTime;
    protected int currentFuelBurnTime;
    protected int currentRFPerTick;
    protected long currentFuelEnergyRemaining;
    protected boolean isBurning;
    public int multiplier = -1;

    protected IEnergyReceiver[] connectedReceivers = new IEnergyReceiver[6];
    protected boolean receiversDirty = false;

    public static final UITexture ENERGY_PROGRESS = UITexture.builder()
        .location(UtilitiesInExcess.MODID, "gui/progress_energy")
        .adaptable(1)
        .imageSize(16, 128)
        .build();

    public TileEntityBaseGenerator(int capacity) {
        this.baseEnergyCapacity = capacity;
        this.energyStorage = new EnergyStorage(capacity);
    }

    protected void updateGeneratorMultiplier() {
        if (multiplier == -1 && worldObj != null
            && worldObj.getBlock(xCoord, yCoord, zCoord) instanceof BlockBaseGenerator generator) {
            multiplier = generator.multiplier;
        }

        if (multiplier <= 0 || multiplier == configuredMultiplier) return;

        int scaledCapacity = (int) Math.min((long) baseEnergyCapacity * multiplier, Integer.MAX_VALUE);
        energyStorage.setCapacity(scaledCapacity);
        energyStorage.setMaxReceive(scaledCapacity);
        energyStorage.setMaxExtract(scaledCapacity);
        configuredMultiplier = multiplier;
    }

    /**
     * Override to set fuel consumption behavior. Return true if fuel consumption succeeds.
     * A proper implementation of consumeFuel should usually set currentFuelBurnTime and currentRFPerTick!
     */
    protected abstract boolean consumeFuel();

    /**
     * Called every burn tick.
     */
    protected void onBurnTick() {}

    protected boolean canExtract() {
        return true;
    }

    @Override
    public void updateEntity() {
        updateGeneratorMultiplier();
        if (worldObj.isRemote) return;
        boolean dirty = false;

        if (receiversDirty) refreshEnergyReceivers();

        if (burnTime > 0) {
            burnTime--;
            int generated = (int) Math.min((long) currentRFPerTick * multiplier, currentFuelEnergyRemaining);
            energyStorage.receiveEnergy(generated, false);
            currentFuelEnergyRemaining -= generated;
            isBurning = true;
            dirty = true;
            onBurnTick();
        } else {
            isBurning = false;
            currentRFPerTick = 0;
            if (consumeFuel()) {
                int fuelBurnTicks = Math.max(1, currentFuelBurnTime);
                if (currentFuelEnergyRemaining <= 0) {
                    currentFuelEnergyRemaining = (long) fuelBurnTicks * currentRFPerTick;
                }
                burnTime = (int) (((long) fuelBurnTicks + multiplier - 1) / multiplier);
                dirty = true;
            }
        }

        if (canExtract()) pushEnergyToReceivers();

        if (dirty) {
            markDirty();
        }
    }

    protected void pushEnergyToReceivers() {
        if (energyStorage.getEnergyStored() <= 0) return;

        int canSend = energyStorage.getMaxExtract();

        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            IEnergyReceiver receiver = connectedReceivers[dir.ordinal()];
            if (receiver != null) {
                int toSend = Math.min(canSend, energyStorage.getEnergyStored());
                int received = receiver.receiveEnergy(dir.getOpposite(), toSend, false);
                if (received > 0) {
                    canSend -= received;
                    energyStorage.extractEnergy(received, false);
                    if (energyStorage.getEnergyStored() <= 0 || canSend <= 0) {
                        break;
                    }
                }
            }
        }
    }

    public void onNeighborBlockChange() {
        receiversDirty = true;
    }

    @Override
    public void validate() {
        super.validate();
        receiversDirty = true;
    }

    protected void refreshEnergyReceivers() {
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity te = worldObj.getTileEntity(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
            if (te instanceof IEnergyReceiver rec) {
                if (rec.canConnectEnergy(dir.getOpposite())) {
                    connectedReceivers[dir.ordinal()] = rec;
                } else {
                    connectedReceivers[dir.ordinal()] = null;
                }
            } else {
                connectedReceivers[dir.ordinal()] = null;
            }
        }
        receiversDirty = false;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        burnTime = tag.getInteger("BurnTime");
        currentFuelBurnTime = tag.getInteger("currentFuelBurnTime");
        currentRFPerTick = tag.getInteger("CurrentRFPerTick");
        currentFuelEnergyRemaining = tag.getLong("CurrentFuelEnergyRemaining");
        int savedMultiplier = tag.getInteger("GeneratorMultiplier");
        if (savedMultiplier == 1 || savedMultiplier == 8 || savedMultiplier == 64) {
            multiplier = savedMultiplier;
            updateGeneratorMultiplier();
        }
        energyStorage.readFromNBT(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("BurnTime", burnTime);
        tag.setInteger("currentFuelBurnTime", currentFuelBurnTime);
        tag.setInteger("CurrentRFPerTick", currentRFPerTick);
        tag.setLong("CurrentFuelEnergyRemaining", currentFuelEnergyRemaining);
        tag.setInteger("GeneratorMultiplier", multiplier);
        energyStorage.writeToNBT(tag);
    }

    @Override
    public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
        return canExtract() ? energyStorage.extractEnergy(maxExtract, simulate) : 0;
    }

    @Override
    public boolean canConnectEnergy(ForgeDirection from) {
        return true;
    }

    @Override
    public int getEnergyStored(ForgeDirection from) {
        return energyStorage.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored(ForgeDirection from) {
        return energyStorage.getMaxEnergyStored();
    }

    protected abstract String getGUIName();

    protected boolean showGenerationRate() {
        return true;
    }

    protected boolean showBurnTime() {
        return true;
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {

        IntSyncValue energySyncer = new IntSyncValue(() -> energyStorage.getEnergyStored());
        IntSyncValue maxEnergySyncer = new IntSyncValue(() -> energyStorage.getMaxEnergyStored());
        IntSyncValue burnSyncer = new IntSyncValue(() -> burnTime);
        IntSyncValue rftSyncer = new IntSyncValue(() -> currentRFPerTick);
        IntSyncValue multSyncer = new IntSyncValue(() -> multiplier);
        syncManager.syncValue("energySyncer", energySyncer);
        syncManager.syncValue("maxEnergySyncer", maxEnergySyncer);
        syncManager.syncValue("burnSyncer", burnSyncer);
        syncManager.syncValue("rftSyncer", rftSyncer);
        syncManager.syncValue("multSyncer", multSyncer);

        ModularPanel panel = new ModularPanel("panel");
        panel.bindPlayerInventory();

        panel.child(
            IKey.lang(getGUIName())
                .asWidget()
                .marginLeft(5)
                .marginTop(5));
        panel.child(
            new ProgressWidget()
                .value(
                    new DoubleSyncValue(
                        () -> (double) energyStorage.getEnergyStored() / energyStorage.getMaxEnergyStored()))
                .texture(ENERGY_PROGRESS, 16)
                .direction(ProgressWidget.Direction.UP)
                .size(16, 64)
                .posRel(Alignment.TopRight)
                .marginTop(14)
                .marginRight(4)
                .tooltipDynamic(
                    tt -> tt.add(
                        StatCollector.translateToLocalFormatted(
                            "uie.gui.tooltip.generator.energy-max",
                            formatNumber(energySyncer.getIntValue()),
                            formatNumber(maxEnergySyncer.getIntValue())))));

        if (showBurnTime()) panel.child(
            IKey.dynamic(
                () -> StatCollector.translateToLocalFormatted(
                    "uie.common.time.minutes_seconds",
                    formatNumber(burnSyncer.getIntValue() / 1200),
                    formatNumber((burnSyncer.getIntValue() % 1200) / 20)))
                .asWidget()
                .pos(10, 50));

        if (showGenerationRate()) panel.child(IKey.dynamic(() -> {
            int curValue = multSyncer.getIntValue() * rftSyncer.getIntValue();

            String rate = StatCollector.translateToLocalFormatted(
                "uie.gui.text.generator.rate",
                (curValue > 0 ? "+" : "") + formatNumber(curValue));
            return curValue > 0 ? EnumChatFormatting.DARK_GREEN + rate : rate;
        })
            .asWidget()
            .pos(10, 62));

        return panel;
    }

    @Override
    public ModularScreen createScreen(PosGuiData data, ModularPanel mainPanel) {
        return new ModularScreen(UtilitiesInExcess.MODID, mainPanel);
    }
}

package com.fouristhenumber.utilitiesinexcess.compat.opencomputers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

import com.fouristhenumber.utilitiesinexcess.common.blocks.voidquarry.VoidQuarryUpgradeManager.TieredVoidQuarryUpgrade;
import com.fouristhenumber.utilitiesinexcess.common.blocks.voidquarry.VoidQuarryUpgradeManager.VoidQuarryUpgrade;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityVoidQuarry;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityVoidQuarry.Area2d;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityVoidQuarry.QuarryWorkState;

import li.cil.oc.api.Network;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.Visibility;
import li.cil.oc.api.prefab.ManagedEnvironment;

public final class VoidQuarryEnvironment extends ManagedEnvironment {

    private final TileEntityVoidQuarry quarry;

    public VoidQuarryEnvironment(TileEntityVoidQuarry quarry) {
        this.quarry = quarry;
        setNode(
            Network.newNode(this, Visibility.Network)
                .withComponent("void_quarry")
                .create());
    }

    @Callback(doc = "function():string -- Returns the current quarry state.")
    public Object[] getState(Context context, Arguments args) {
        return new Object[] { quarry.getWorkState()
            .name() };
    }

    @Callback(doc = "function():number -- Returns the estimated seconds left, 0 when finished, or -1 if unavailable.")
    public Object[] getTimeLeft(Context context, Arguments args) {
        return new Object[] { quarry.getEstimatedSecondsLeft() };
    }

    @Callback(
        doc = "function():boolean[, string] -- Starts the quarry from the surrounding markers. Does nothing if it is already active. Returns false and a message if ignored or no valid work area was found.")
    public Object[] start(Context context, Arguments args) {
        QuarryWorkState state = quarry.getWorkState();
        if (state != QuarryWorkState.STOPPED && state != QuarryWorkState.FINISHED) {
            return new Object[] { false, "Quarry is already running" };
        }
        if (quarry.restartQuarry()) {
            return new Object[] { true };
        }
        return new Object[] { false, "No valid quarry marker setup found" };
    }

    @Callback(
        doc = "function():boolean[, string] -- Stops an active quarry without resetting its current progress. Returns false and a message if it is already stopped or finished.")
    public Object[] stop(Context context, Arguments args) {
        if (quarry.stopQuarry()) {
            return new Object[] { true };
        }
        if (quarry.getWorkState() == QuarryWorkState.FINISHED) {
            return new Object[] { false, "Quarry is already finished" };
        }
        return new Object[] { false, "Quarry is already stopped" };
    }

    @Callback(
        doc = "function():table -- Returns mined blocks, estimated total, percentage, current scan coordinates, and work area bounds.")
    public Object[] getProgress(Context context, Arguments args) {
        return new Object[] { progressTable() };
    }

    @Callback(
        doc = "function():table -- Returns installed upgrade names, boolean upgrade flags, and speed/fortune tiers.")
    public Object[] getUpgrades(Context context, Arguments args) {
        return new Object[] { upgradesTable() };
    }

    @Callback(
        doc = "function():table -- Returns a snapshot with state, time left, progress, energy, stored items, stored fluids, upgrades, and quarry position.")
    public Object[] getStatus(Context context, Arguments args) {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put(
            "state",
            quarry.getWorkState()
                .name());
        status.put("timeLeft", quarry.getEstimatedSecondsLeft());
        status.put("progress", progressTable());
        status.put("energy", energyTable());
        status.put("items", itemsTable());
        status.put("fluids", fluidsTable());
        status.put("upgrades", upgradesTable());
        Map<String, Object> position = new LinkedHashMap<>();
        position.put("x", quarry.xCoord);
        position.put("y", quarry.yCoord);
        position.put("z", quarry.zCoord);
        status.put("position", position);
        return new Object[] { status };
    }

    private Map<String, Object> progressTable() {
        long mined = quarry.getBrokenBlocksTotal();
        long total = quarry.getEstimatedTotalBlocks();
        double percent;
        if (quarry.getWorkState() == QuarryWorkState.FINISHED) {
            percent = 100.0;
        } else if (total <= 0) {
            percent = 0.0;
        } else {
            percent = Math.min(100.0, (double) mined * 100.0 / Math.max(total, mined));
        }

        Map<String, Object> progress = new LinkedHashMap<>();
        progress.put("mined", mined);
        progress.put("total", total);
        progress.put("percent", percent);
        progress.put("currentX", quarry.getCurrentScanX());
        progress.put("currentY", quarry.getCurrentScanY());
        progress.put("currentZ", quarry.getCurrentScanZ());

        Area2d area = quarry.getWorkArea();
        if (area != null) {
            Map<String, Object> bounds = new LinkedHashMap<>();
            bounds.put("minX", area.low.x);
            bounds.put("minZ", area.low.y);
            bounds.put("maxX", area.high.x);
            bounds.put("maxZ", area.high.y);
            progress.put("area", bounds);
        }
        return progress;
    }

    private Map<String, Object> energyTable() {
        Map<String, Object> energy = new LinkedHashMap<>();
        energy.put("stored", quarry.getEnergyStored(ForgeDirection.UNKNOWN));
        energy.put("max", quarry.getMaxEnergyStored(ForgeDirection.UNKNOWN));
        return energy;
    }

    private Map<String, Object> itemsTable() {
        Map<String, Object> items = new LinkedHashMap<>();
        items.put("stored", quarry.getStoredItemCount());
        items.put("capacity", quarry.getItemBufferCapacity());
        return items;
    }

    private List<Map<String, Object>> fluidsTable() {
        List<Map<String, Object>> fluids = new ArrayList<>();
        for (FluidTankInfo info : quarry.getTankInfo(ForgeDirection.UNKNOWN)) {
            FluidStack fluid = info.fluid;
            if (fluid == null || fluid.amount <= 0) continue;
            Map<String, Object> tank = new LinkedHashMap<>();
            tank.put(
                "name",
                fluid.getFluid()
                    .getName());
            tank.put("amount", fluid.amount);
            tank.put("capacity", info.capacity);
            fluids.add(tank);
        }
        return fluids;
    }

    private Map<String, Object> upgradesTable() {
        List<String> installed = new ArrayList<>();
        for (VoidQuarryUpgrade upgrade : quarry.getActiveUpgrades()) {
            installed.add(upgrade.name());
        }

        Map<String, Object> upgrades = new LinkedHashMap<>();
        upgrades.put("installed", installed);
        upgrades.put("worldHole", quarry.hasUpgrade(VoidQuarryUpgrade.WORLD_HOLE));
        upgrades.put("silkTouch", quarry.hasUpgrade(VoidQuarryUpgrade.SILK_TOUCH));
        upgrades.put("pumpFluids", quarry.hasUpgrade(VoidQuarryUpgrade.PUMP_FLUIDS));
        upgrades.put("speed", quarry.getUpgradeTier(TieredVoidQuarryUpgrade.SPEED));
        upgrades.put("fortune", quarry.getUpgradeTier(TieredVoidQuarryUpgrade.FORTUNE));
        return upgrades;
    }
}

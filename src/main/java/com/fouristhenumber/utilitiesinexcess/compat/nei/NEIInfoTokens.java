package com.fouristhenumber.utilitiesinexcess.compat.nei;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatFluid;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockEndspark;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemTransferUpgrade;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityEnderLocus;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntitySmartPump;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityTradingPost;
import com.fouristhenumber.utilitiesinexcess.compat.tinkers.TinkersCompat;
import com.fouristhenumber.utilitiesinexcess.config.blocks.CursedEarthConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.ErasurePickaxeConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.LiminalSwordConfig;
import com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic.BaseFluidTransferNodeLogic;
import com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic.BaseNodeLogic;
import com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic.EnergyTransferNodeLogic;
import com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic.FluidTransferNodeLogic;
import com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic.ItemTransferNodeLogic;
import com.fouristhenumber.utilitiesinexcess.transfer.walk.insertion.RationedInserter;

import codechicken.nei.api.API;

/**
 * The {uie:name} token for NEI info pages, so the numbers on a page come from the config or the code that uses them
 * and are formatted for the player when the page opens.
 */
public final class NEIInfoTokens {

    private static final Map<String, Supplier<String>> VALUES = new HashMap<>();

    static {
        VALUES.put("erasure_pickaxe_speed", () -> formatNumber(ErasurePickaxeConfig.INSTANCE.effectiveSpeedModifier));
        // Damage is in half hearts
        VALUES.put("liminal_sword_hearts", () -> formatNumber(LiminalSwordConfig.INSTANCE.magicDamage / 2D));
        VALUES.put("smart_pump_radius", () -> formatNumber(TileEntitySmartPump.CHUNK_RADIUS));
        VALUES.put("ender_locus_range", () -> formatNumber(TileEntityEnderLocus.CRYSTAL_RANGE));
        VALUES.put(
            "cursed_earth_lifetime_minutes",
            () -> formatNumber(CursedEarthConfig.INSTANCE.cursedEarthDespawnTime / (60D * 20D)));
        VALUES.put("endspark_bonus", () -> formatNumber(BlockEndspark.ENCHANT_POWER_BONUS));
        VALUES.put("trading_post_range", () -> formatNumber(TileEntityTradingPost.TRADE_RANGE));
        VALUES.put("magic_wood_modifiers", () -> formatNumber(TinkersCompat.FULL_MAGIC_WOOD_MODIFIERS));
        VALUES.put("filter_max_depth", () -> formatNumber(ItemTransferUpgrade.MAX_FILTER_DEPTH));
        VALUES.put("rationing_limit", () -> formatNumber(RationedInserter.RATIONING_LIMIT));

        // Nodes move one item, or one drain's worth of fluid, per action
        VALUES.put("item_node_rate", () -> formatNumber(BaseNodeLogic.DEFAULT_STEPS_PER_SECOND));
        VALUES.put(
            "fluid_node_rate",
            () -> formatFluid(
                BaseNodeLogic.DEFAULT_STEPS_PER_SECOND * BaseFluidTransferNodeLogic.DEFAULT_MAX_DRAIN_AMOUNT));
        VALUES.put("fluid_node_drain", () -> formatFluid(BaseFluidTransferNodeLogic.DEFAULT_MAX_DRAIN_AMOUNT));
        VALUES.put("fluid_node_buffer", () -> formatFluid(BaseFluidTransferNodeLogic.maxFluidAmount));
        VALUES.put("energy_node_capacity", () -> formatNumber(EnergyTransferNodeLogic.CAPACITY));
        VALUES.put("energy_node_transfer", () -> formatNumber(EnergyTransferNodeLogic.TRANSFER));
        VALUES.put("hyper_energy_node_capacity", () -> formatNumber(EnergyTransferNodeLogic.HYPER_CAPACITY));
        VALUES.put("hyper_energy_node_transfer", () -> formatNumber(EnergyTransferNodeLogic.HYPER_TRANSFER));
        VALUES.put("ender_transmitter_speed", () -> formatNumber(EnergyTransferNodeLogic.WIRELESS_TRANSFER_SPEED));
        VALUES.put("ender_transmitter_loss", () -> formatNumber(EnergyTransferNodeLogic.WIRELESS_LOSS_PERCENT));
        VALUES.put("water_per_operation", () -> formatFluid(FluidTransferNodeLogic.WATER_PER_OPERATION));
        VALUES.put("water_per_upgrade", () -> formatFluid(FluidTransferNodeLogic.WATER_PER_EXTRA_UPGRADE));
        VALUES.put("vacuum_range_per_upgrade", () -> formatNumber(ItemTransferNodeLogic.VACUUM_RANGE_PER_UPGRADE));
        VALUES.put("vacuum_max_upgrades", () -> formatNumber(ItemTransferNodeLogic.VACUUM_MAX_UPGRADES));
    }

    private NEIInfoTokens() {}

    public static void register() {
        try {
            API.registerInfoToken("uie", NEIInfoTokens::expand);
        } catch (NoSuchMethodError e) {
            // NEI before 2.9.34 has no info page tokens and shows the pages as written
        }
    }

    private static String expand(String[] args) {
        Supplier<String> value = args.length == 1 ? VALUES.get(args[0].trim()) : null;
        if (value == null) throw new IllegalArgumentException("No UIE info page value " + Arrays.toString(args));
        return value.get();
    }
}

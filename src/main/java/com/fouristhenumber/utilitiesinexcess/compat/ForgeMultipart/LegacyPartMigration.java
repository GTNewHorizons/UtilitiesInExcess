package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.ConversionRegistry;

public final class LegacyPartMigration {

    public enum Kind {
        PIPE,
        ITEM_NODE,
        FLUID_NODE,
        ENERGY_NODE,
        HYPER_ENERGY_NODE,
        RETRIEVAL_ITEM_NODE,
        RETRIEVAL_FLUID_NODE
    }

    public static final class Plan {

        public final Kind kind;
        public final String uieName;
        public final int uieMeta;

        Plan(Kind kind, String uieName, int uieMeta) {
            this.kind = kind;
            this.uieName = uieName;
            this.uieMeta = uieMeta;
        }
    }

    private static final Map<String, Kind> LEGACY_IDS = new HashMap<>();
    private static final Map<Integer, Integer> PIPE_METAS = new HashMap<>();

    static {
        LEGACY_IDS.put("extrautils:transfer_pipe", Kind.PIPE);
        LEGACY_IDS.put("extrautils:transfer_pipe_filter", Kind.PIPE);
        LEGACY_IDS.put("extrautils:transfer_node_inv", Kind.ITEM_NODE);
        LEGACY_IDS.put("extrautils:transfer_node_liquid", Kind.FLUID_NODE);
        LEGACY_IDS.put("extrautils:transfer_node_energy", Kind.ENERGY_NODE);
        LEGACY_IDS.put("extrautils:transfer_node_energy_hyper", Kind.HYPER_ENERGY_NODE);
        LEGACY_IDS.put("extrautils:transfer_node_inv_remote", Kind.RETRIEVAL_ITEM_NODE);
        LEGACY_IDS.put("extrautils:transfer_node_liquid_remote", Kind.RETRIEVAL_FLUID_NODE);

        PIPE_METAS.put(0, 0);
        PIPE_METAS.put(8, 3);
        PIPE_METAS.put(9, 2);
        PIPE_METAS.put(10, 5);
        PIPE_METAS.put(11, 7);
        PIPE_METAS.put(12, 1);
        PIPE_METAS.put(13, 4);
        PIPE_METAS.put(14, 8);
        PIPE_METAS.put(16, 6);
    }

    private LegacyPartMigration() {}

    public static Set<String> legacyIds() {
        return Collections.unmodifiableSet(LEGACY_IDS.keySet());
    }

    @Nullable
    public static Plan plan(String legacyId, @Nullable NBTTagCompound old) {
        Kind kind = LEGACY_IDS.get(legacyId);
        if (kind == null) return null;

        int m = old == null ? 0 : old.getInteger("meta");
        String transferNode = ConversionRegistry.TransferNode.getName();
        String retrievalNode = ConversionRegistry.RetrievalNode.getName();
        String energyNode = ConversionRegistry.EnergyNode.getName();

        return switch (kind) {
            case PIPE -> new Plan(kind, ConversionRegistry.Pipe.getName(), PIPE_METAS.getOrDefault(m, 0));
            case ITEM_NODE -> new Plan(kind, transferNode, m * 2);
            case FLUID_NODE -> new Plan(kind, transferNode, (m * 2) - 11);
            case ENERGY_NODE -> new Plan(kind, energyNode, 0);
            case HYPER_ENERGY_NODE -> new Plan(kind, energyNode, 1);
            case RETRIEVAL_ITEM_NODE -> new Plan(kind, retrievalNode, m * 2);
            case RETRIEVAL_FLUID_NODE -> new Plan(kind, retrievalNode, (m * 2) - 11);
        };
    }

    public static NBTTagCompound toUiETag(Plan plan, NBTTagCompound old) {
        NBTTagCompound out = new NBTTagCompound();
        out.setInteger("meta", plan.uieMeta);

        NBTTagCompound src = old.hasKey("node") ? old.getCompoundTag("node") : old;

        switch (plan.kind) {
            case ITEM_NODE, RETRIEVAL_ITEM_NODE -> {
                copyTag(src, "bufferItem", out, "Buffer");
                copyUpgrades(src, out);
            }
            case FLUID_NODE, RETRIEVAL_FLUID_NODE -> {
                copyTag(src, "buffer", out, "Fluid");
                copyUpgrades(src, out);
            }
            case ENERGY_NODE, HYPER_ENERGY_NODE -> {
                copyTag(src, "Energy", out, "Energy");
                copyUpgrades(src, out);
            }
            case PIPE -> copyFilters(src, out);
        }
        return out;
    }

    private static void copyTag(NBTTagCompound from, String fromKey, NBTTagCompound to, String toKey) {
        NBTBase value = from.getTag(fromKey);
        if (value != null) {
            to.setTag(toKey, value.copy());
        }
    }

    private static void copyUpgrades(NBTTagCompound old, NBTTagCompound out) {
        NBTTagList upgrades = new NBTTagList();
        for (int i = 0; i < 6; i++) {
            if (old.hasKey("upgrade_" + i)) {
                NBTTagCompound upgrade = (NBTTagCompound) old.getCompoundTag("upgrade_" + i)
                    .copy();
                upgrade.setByte("Slot", (byte) i);
                upgrades.appendTag(upgrade);
            }
        }
        out.setTag("Upgrades", upgrades);
    }

    private static void copyFilters(NBTTagCompound old, NBTTagCompound out) {
        if (!old.hasKey("items")) return;
        NBTTagCompound oldFilters = old.getCompoundTag("items");
        NBTTagList filters = new NBTTagList();
        for (int i = 0; i < 6; i++) {
            if (oldFilters.hasKey("item_" + i)) {
                NBTTagCompound item = (NBTTagCompound) oldFilters.getCompoundTag("item_" + i)
                    .copy();
                item.setInteger("Slot", i);
                filters.appendTag(item);
            }
        }
        out.setTag("Items", filters);
    }
}

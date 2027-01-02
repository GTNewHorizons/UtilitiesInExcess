package com.fouristhenumber.utilitiesinexcess.utils;

import java.util.Locale;

import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;

/** N.I.N.A. contents, kept in the item's NBT. Counts are separate ints since stacks cap at 127 over the network. */
public final class NinaStorage {

    /** Block types per Mark. */
    private static final int[] SLOTS = { 3, 6, 12 };
    /** Maximum amount per slot per Mark. */
    private static final int[] MAX_PER_SLOT = { 256, 4096, 16384 };

    private static final String TAG = "Nina";

    private NinaStorage() {}

    /** Mark index, 0 = Mk I (also for invalid damage values). */
    public static int mark(ItemStack nina) {
        int meta = nina.getItemDamage();
        return meta < 0 || meta >= SLOTS.length ? 0 : meta;
    }

    public static int getSlotCount(ItemStack nina) {
        return SLOTS[mark(nina)];
    }

    public static int getMaxPerSlot(ItemStack nina) {
        return MAX_PER_SLOT[mark(nina)];
    }

    /** Blocks only, never another N.I.N.A. */
    public static boolean canStore(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemBlock && !(stack.getItem() instanceof ItemNina);
    }

    /** Same block, same metadata and same NBT. */
    public static boolean sameType(ItemStack a, ItemStack b) {
        return a != null && b != null && a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    /** The tag.Nina compound. With create it's added if missing, otherwise a missing one reads as empty. */
    private static NBTTagCompound root(ItemStack nina, boolean create) {
        if (nina.stackTagCompound == null) {
            if (!create) return new NBTTagCompound();
            nina.stackTagCompound = new NBTTagCompound();
        }
        if (create && !nina.stackTagCompound.hasKey(TAG)) nina.stackTagCompound.setTag(TAG, new NBTTagCompound());
        return nina.stackTagCompound.getCompoundTag(TAG);
    }

    private static NBTTagCompound slotTag(ItemStack nina, int slot, boolean create) {
        NBTTagCompound root = root(nina, create);
        String key = "S" + slot;
        if (!root.hasKey(key)) {
            if (!create) return null;
            root.setTag(key, new NBTTagCompound());
        }
        return root.getCompoundTag(key);
    }

    /** Copy of the slot's block type (stack size 1), or null if empty. */
    public static ItemStack getType(ItemStack nina, int slot) {
        NBTTagCompound tag = slotTag(nina, slot, false);
        if (tag == null || tag.getInteger("Count") <= 0) return null;
        ItemStack type = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Item"));
        if (type != null) type.stackSize = 1;
        return type;
    }

    public static int getCount(ItemStack nina, int slot) {
        NBTTagCompound tag = slotTag(nina, slot, false);
        return tag == null ? 0 : tag.getInteger("Count");
    }

    /** A count of 0 empties the slot. */
    public static void set(ItemStack nina, int slot, ItemStack type, int count) {
        if (count <= 0 || type == null) {
            root(nina, false).removeTag("S" + slot);
            return;
        }
        NBTTagCompound tag = slotTag(nina, slot, true);
        ItemStack one = type.copy();
        one.stackSize = 1;
        tag.setTag("Item", one.writeToNBT(new NBTTagCompound()));
        tag.setInteger("Count", count);
    }

    /** Stores up to amount in a slot (empty or same type). Returns how many went in. */
    public static int insert(ItemStack nina, int slot, ItemStack incoming, int amount) {
        if (!canStore(incoming) || amount <= 0) return 0;
        ItemStack type = getType(nina, slot);
        if (type != null && !sameType(type, incoming)) return 0;
        int count = getCount(nina, slot);
        int stored = Math.min(amount, getMaxPerSlot(nina) - count);
        if (stored <= 0) return 0;
        set(nina, slot, type != null ? type : incoming, count + stored);
        return stored;
    }

    /** Stores in the slot holding that block, else the first empty one. Returns how many went in. */
    public static int insertAnywhere(ItemStack nina, ItemStack incoming, int amount) {
        if (!canStore(incoming)) return 0;
        int slot = findSlot(nina, incoming);
        for (int i = 0; slot < 0 && i < getSlotCount(nina); i++) {
            if (getCount(nina, i) <= 0) slot = i;
        }
        return slot < 0 ? 0 : insert(nina, slot, incoming, amount);
    }

    /** Takes up to amount out of a slot, or null if it's empty. */
    public static ItemStack extract(ItemStack nina, int slot, int amount) {
        ItemStack type = getType(nina, slot);
        if (type == null || amount <= 0) return null;
        int count = getCount(nina, slot);
        int taken = Math.min(amount, count);
        set(nina, slot, type, count - taken);
        ItemStack out = type.copy();
        out.stackSize = taken;
        return out;
    }

    /**
     * The slot placing uses: the selected one, or the first with blocks. -1 if empty. Skips blocks that no longer
     * exist.
     */
    public static int getSelected(ItemStack nina) {
        int slots = getSlotCount(nina);
        int chosen = root(nina, false).getInteger("Sel");
        if (chosen >= 0 && chosen < slots && getType(nina, chosen) != null) return chosen;
        for (int i = 0; i < slots; i++) {
            if (getType(nina, i) != null) return i;
        }
        return -1;
    }

    public static void setSelected(ItemStack nina, int slot) {
        if (slot >= 0 && slot < getSlotCount(nina)) root(nina, true).setInteger("Sel", slot);
    }

    /** Selects the next (1) or previous (-1) slot with blocks. */
    public static void cycleSelected(ItemStack nina, int direction) {
        int slots = getSlotCount(nina);
        int current = getSelected(nina);
        if (current < 0) return;
        for (int step = 1; step < slots; step++) {
            int next = Math.floorMod(current + step * direction, slots);
            if (getType(nina, next) != null) {
                setSelected(nina, next);
                return;
            }
        }
    }

    // ---- settings ----

    /** Setting ids. */
    public static final int SETTING_PICKUP = 0, SETTING_SAVE_LAST = 1;

    /** Pick up blocks into the N.I.N.A. (default on). */
    public static boolean isPickupOn(ItemStack nina) {
        return !root(nina, false).getBoolean("NoPickup");
    }

    /** Never place a slot's last block (default off). */
    public static boolean isSaveLastOn(ItemStack nina) {
        return root(nina, false).getBoolean("SaveLast");
    }

    public static void toggleSetting(ItemStack nina, int setting) {
        NBTTagCompound root = root(nina, true);
        if (setting == SETTING_PICKUP) root.setBoolean("NoPickup", !root.getBoolean("NoPickup"));
        if (setting == SETTING_SAVE_LAST) root.setBoolean("SaveLast", !root.getBoolean("SaveLast"));
    }

    // ---- keep N, void the rest (Mk II+) ----

    /** Keep amounts to pick from (up to the slot max), 0 = off. */
    private static final int[] KEEP_STEPS = { 0, 1, 16, 64, 256, 1024, 4096, 16384 };

    /** Voiding starts at Mk II. */
    public static boolean canVoid(ItemStack nina) {
        return mark(nina) >= 1;
    }

    /** How many to keep before extras are voided, 0 = off. */
    public static int getKeep(ItemStack nina, int slot) {
        if (!canVoid(nina)) return 0;
        NBTTagCompound tag = slotTag(nina, slot, false);
        return tag == null ? 0 : tag.getInteger("Keep");
    }

    /** Steps the keep amount up (1) or down (-1), wrapping around. */
    public static void cycleKeep(ItemStack nina, int slot, int direction) {
        if (!canVoid(nina) || getCount(nina, slot) <= 0) return;
        int steps = 0;
        while (steps < KEEP_STEPS.length && KEEP_STEPS[steps] <= getMaxPerSlot(nina)) steps++;
        int current = 0;
        for (int i = 0; i < steps; i++) {
            if (KEEP_STEPS[i] == getKeep(nina, slot)) current = i;
        }
        int next = Math.floorMod(current + direction, steps);
        slotTag(nina, slot, true).setInteger("Keep", KEEP_STEPS[next]);
    }

    /** Takes a picked-up stack of a block it holds, voiding extras if keep is set. True if the stack changed. */
    public static boolean absorb(ItemStack nina, ItemStack picked) {
        int slot = findSlot(nina, picked);
        if (slot < 0) return false;
        int before = picked.stackSize;
        int keep = getKeep(nina, slot);
        int limit = keep > 0 ? Math.min(keep, getMaxPerSlot(nina)) : getMaxPerSlot(nina);
        int room = Math.max(0, limit - getCount(nina, slot));
        if (room > 0) picked.stackSize -= insert(nina, slot, picked, Math.min(room, picked.stackSize));
        if (keep > 0) picked.stackSize = 0; // void the rest
        return picked.stackSize != before;
    }

    /** First slot holding this type, or -1. */
    public static int findSlot(ItemStack nina, ItemStack type) {
        if (type == null) return -1;
        for (int i = 0; i < getSlotCount(nina); i++) {
            if (getCount(nina, i) > 0 && sameType(getType(nina, i), type)) return i;
        }
        return -1;
    }

    /** Short count for small slot labels: 812, 1.5k, 16k. */
    public static String formatCount(int count) {
        if (count < 1000) return Integer.toString(count);
        if (count < 10000) return String.format(Locale.ROOT, "%.1fk", count / 1000f)
            .replace(".0k", "k");
        return (count / 1000) + "k";
    }
}

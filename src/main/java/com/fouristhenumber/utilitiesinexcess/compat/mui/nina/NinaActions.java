package com.fouristhenumber.utilitiesinexcess.compat.mui.nina;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;

import com.cleanroommc.modularui.factory.PlayerInventoryGuiData;
import com.cleanroommc.modularui.value.sync.SyncHandler;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;

/** Menu actions, run on the server: CLICK, SELECT, KEEP and SETTING (see readOnServer). */
public class NinaActions extends SyncHandler<NinaActions> {

    public static final int CLICK = 0, SELECT = 1, KEEP = 2, SETTING = 3;

    private final PlayerInventoryGuiData data;

    public NinaActions(PlayerInventoryGuiData data) {
        this.data = data;
        allowC2S();
    }

    /** Client side: ask the server to do something. */
    public void send(int action, int value, int extra) {
        syncToServer(action, buf -> {
            buf.writeByte(value);
            buf.writeByte(extra);
        });
    }

    @Override
    public void readOnClient(int id, PacketBuffer buf) {
        // The menu syncs the N.I.N.A. and cursor back
    }

    @Override
    public void readOnServer(int action, PacketBuffer buf) {
        int value = buf.readByte();
        int extra = buf.readByte();
        ItemStack nina = data.getUsedItemStack();
        if (!ItemNina.isNina(nina) || value < 0 || value >= NinaStorage.getSlotCount(nina)) return;

        switch (action) {
            case CLICK:
                click(nina, value, extra & 1, (extra & 2) != 0);
                break;
            case SELECT:
                if (NinaStorage.getType(nina, value) != null) NinaStorage.setSelected(nina, value);
                break;
            case KEEP:
                NinaStorage.cycleKeep(nina, value, extra > 0 ? 1 : -1);
                break;
            case SETTING:
                NinaStorage.toggleSetting(nina, value);
                break;
            default:
                break;
        }
    }

    private void click(ItemStack nina, int slot, int button, boolean shift) {
        EntityPlayer player = data.getPlayer();
        ItemStack cursor = player.inventory.getItemStack();
        ItemStack type = NinaStorage.getType(nina, slot);

        if (shift) {
            // Shift-click: up to one stack into the inventory
            if (type == null) return;
            ItemStack moving = type.copy();
            // Only what fits: in creative a full inventory deletes the stack and reports success
            moving.stackSize = Math.min(NinaStorage.getCount(nina, slot), roomFor(player.inventory, moving));
            if (moving.stackSize <= 0) return;
            int before = moving.stackSize;
            player.inventory.addItemStackToInventory(moving);
            int moved = before - moving.stackSize;
            if (moved > 0) NinaStorage.extract(nina, slot, moved);
            return;
        }

        if (cursor != null) {
            // Put in: left = all on the cursor, right = one
            int stored = NinaStorage.insert(nina, slot, cursor, button == 0 ? cursor.stackSize : 1);
            if (stored <= 0) return;
            cursor.stackSize -= stored;
            getSyncManager().setCursorItem(cursor.stackSize > 0 ? cursor : null);
        } else if (type != null) {
            // Take out: left = a stack, right = half
            int max = type.getMaxStackSize();
            getSyncManager().setCursorItem(NinaStorage.extract(nina, slot, button == 0 ? max : (max + 1) / 2));
        }
    }

    /** How many of stack fit in the main inventory, at most one stack. */
    private static int roomFor(InventoryPlayer inventory, ItemStack stack) {
        int max = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit());
        int room = 0;
        for (ItemStack s : inventory.mainInventory) {
            if (s == null) room += max;
            else if (s.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(s, stack))
                room += Math.max(0, max - s.stackSize);
            if (room >= max) return max;
        }
        return room;
    }
}

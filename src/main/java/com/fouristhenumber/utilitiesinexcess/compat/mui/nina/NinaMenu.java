package com.fouristhenumber.utilitiesinexcess.compat.mui.nina;

import java.util.function.Supplier;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.GuiTextures;
import com.cleanroommc.modularui.drawable.ItemDrawable;
import com.cleanroommc.modularui.factory.PlayerInventoryGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.item.InvWrapper;
import com.cleanroommc.modularui.value.BoolValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.SlotGroupWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.slot.ItemSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;

/** The N.I.N.A. menu: slots (with keep buttons from Mk II), settings, and the player inventory. */
public final class NinaMenu {

    private static final int WIDTH = 176;
    private static final int SLOTS_PER_ROW = 9;
    private static final int SLOT_TOP = 18;
    /** Keep button height plus gap (Mk II+). */
    private static final int KEEP_HEIGHT = 12;

    private NinaMenu() {}

    public static ModularPanel build(PlayerInventoryGuiData data, PanelSyncManager syncManager, UISettings settings) {
        Supplier<ItemStack> nina = data::getUsedItemStack;
        ItemStack stack = nina.get();
        int slots = NinaStorage.getSlotCount(stack);
        boolean hasKeep = NinaStorage.canVoid(stack);
        int rowHeight = 18 + (hasKeep ? KEEP_HEIGHT : 0);
        int rows = (slots + SLOTS_PER_ROW - 1) / SLOTS_PER_ROW;
        int inventoryTop = SLOT_TOP + rows * rowHeight + 10;

        settings.customContainer(() -> new NinaContainer(nina));
        // Close if the N.I.N.A. moved
        settings.canInteractWith(player -> ItemNina.isNina(nina.get()));

        NinaActions actions = new NinaActions(data);
        syncManager.syncValue("nina_actions", 0, actions);

        ModularPanel panel = ModularPanel.defaultPanel("nina", WIDTH, inventoryTop + 83);
        panel.child(
            IKey.str(stack.getDisplayName())
                .asWidget()
                .pos(8, 6));

        // Settings, top right.
        panel.child(
            settingButton(
                nina,
                actions,
                NinaStorage.SETTING_PICKUP,
                "pickup",
                new ItemDrawable(new ItemStack(Blocks.hopper)),
                new ItemDrawable(new ItemStack(Blocks.hopper))).pos(WIDTH - 36, 3));
        panel.child(
            settingButton(
                nina,
                actions,
                NinaStorage.SETTING_SAVE_LAST,
                "saveLast",
                GuiTextures.LOCKED,
                GuiTextures.UNLOCKED).pos(WIDTH - 21, 3));

        // Slots, centered, up to 9 per row.
        for (int i = 0; i < slots; i++) {
            int row = i / SLOTS_PER_ROW;
            int inRow = Math.min(SLOTS_PER_ROW, slots - row * SLOTS_PER_ROW);
            int x = WIDTH / 2 - inRow * 9 + (i % SLOTS_PER_ROW) * 18;
            int y = SLOT_TOP + row * rowHeight;
            panel.child(new NinaSlotWidget(nina, actions, i).pos(x, y));
            if (hasKeep) panel.child(keepButton(nina, actions, i).pos(x, y + 18));
        }

        // Player inventory; the N.I.N.A. itself is locked
        InvWrapper inventory = new InvWrapper(data.getPlayer().inventory) {

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return slot == data.getSlotIndex() ? null : super.extractItem(slot, amount, simulate);
            }
        };
        panel.child(
            SlotGroupWidget.builder()
                .row("PPPPPPPPP")
                .row("PPPPPPPPP")
                .row("PPPPPPPPP")
                .key('P', i -> new ItemSlot().slot(new ModularSlot(inventory, 9 + i).slotGroup("player_inventory")))
                .build()
                .pos(7, inventoryTop));
        panel.child(
            SlotGroupWidget.builder()
                .row("HHHHHHHHH")
                .key('H', i -> new ItemSlot().slot(new ModularSlot(inventory, i).slotGroup("player_inventory")))
                .build()
                .pos(7, inventoryTop + 58));
        return panel;
    }

    /** Setting switch: shows the N.I.N.A.'s state, asks the server to flip it. */
    private static ToggleButton settingButton(Supplier<ItemStack> nina, NinaActions actions, int setting, String name,
        IDrawable on, IDrawable off) {
        String key = "uie.nina.setting." + name;
        return new ToggleButton().size(14)
            .value(
                new BoolValue.Dynamic(
                    () -> isOn(nina.get(), setting),
                    value -> actions.send(NinaActions.SETTING, setting, 0)))
            .overlay(true, on)
            .overlay(false, off)
            .tooltipDynamic(tooltip -> {
                boolean isOn = isOn(nina.get(), setting);
                tooltip.addLine(
                    StatCollector.translateToLocal(key) + ": "
                        + (isOn ? EnumChatFormatting.GREEN + StatCollector.translateToLocal("uie.nina.on")
                            : EnumChatFormatting.RED + StatCollector.translateToLocal("uie.nina.off")));
                tooltip.addLine(EnumChatFormatting.GRAY + StatCollector.translateToLocal(key + ".desc"));
            })
            .tooltipAutoUpdate(true);
    }

    private static boolean isOn(ItemStack nina, int setting) {
        if (nina == null) return false;
        return setting == NinaStorage.SETTING_PICKUP ? NinaStorage.isPickupOn(nina) : NinaStorage.isSaveLastOn(nina);
    }

    /** Keep button: left click more, right click less. */
    private static ButtonWidget<?> keepButton(Supplier<ItemStack> nina, NinaActions actions, int slot) {
        return new ButtonWidget<>().size(18, 10)
            .overlay(IKey.dynamic(() -> {
                int keep = keep(nina, slot);
                return keep > 0 ? NinaStorage.formatCount(keep) : StatCollector.translateToLocal("uie.nina.off");
            })
                .scale(0.5F))
            .onMousePressed(button -> {
                if (button != 0 && button != 1) return false;
                actions.send(NinaActions.KEEP, slot, button == 0 ? 1 : -1);
                return true;
            })
            .tooltipDynamic(tooltip -> {
                int keep = keep(nina, slot);
                tooltip.addLine(
                    keep > 0 ? StatCollector.translateToLocalFormatted("uie.nina.keep.on", keep)
                        : StatCollector.translateToLocal("uie.nina.keep.off"));
                tooltip.addLine(EnumChatFormatting.GRAY + StatCollector.translateToLocal("uie.nina.keep.help"));
            })
            .tooltipAutoUpdate(true);
    }

    private static int keep(Supplier<ItemStack> nina, int slot) {
        ItemStack stack = nina.get();
        return stack == null ? 0 : NinaStorage.getKeep(stack, slot);
    }
}

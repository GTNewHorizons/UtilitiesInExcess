package com.fouristhenumber.utilitiesinexcess.compat.mui.nina;

import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.drawable.GuiTextures;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;

/** A N.I.N.A. slot in the menu (not an inventory slot: it holds more than a stack). */
public class NinaSlotWidget extends Widget<NinaSlotWidget> implements Interactable {

    /** Outline around the slot selected for placing. */
    private static final int SELECTED_COLOR = 0xFFFFFFFF;

    private final Supplier<ItemStack> nina;
    private final NinaActions actions;
    private final int slot;

    public NinaSlotWidget(Supplier<ItemStack> nina, NinaActions actions, int slot) {
        this.nina = nina;
        this.actions = actions;
        this.slot = slot;
        size(18);
        background(GuiTextures.SLOT_ITEM);
        tooltipDynamic(tooltip -> {
            ItemStack type = type();
            if (type == null) return;
            ItemStack stack = nina.get();
            tooltip.addLine(type.getDisplayName());
            tooltip.addLine(
                EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                    "uie.nina.slot.count",
                    NinaStorage.getCount(stack, slot),
                    NinaStorage.getMaxPerSlot(stack)));
        });
        tooltipAutoUpdate(true);
    }

    private ItemStack type() {
        ItemStack stack = nina.get();
        return stack == null ? null : NinaStorage.getType(stack, slot);
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        ItemStack stack = nina.get();
        ItemStack type = type();
        if (type == null) return;
        GuiDraw.drawItem(type, 1, 1, 16, 16, context.getCurrentDrawingZ());

        String count = NinaStorage.formatCount(NinaStorage.getCount(stack, slot));
        GuiDraw.drawText(
            count,
            17 - Minecraft.getMinecraft().fontRenderer.getStringWidth(count) * 0.75F,
            11,
            0.75F,
            0xFFFFFFFF,
            true);

        if (NinaStorage.getSelected(stack) == slot) {
            GuiDraw.drawOutline(0, 0, 18, 18, SELECTED_COLOR);
        }
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        if (mouseButton == 2) {
            actions.send(NinaActions.SELECT, slot, 0);
        } else if (mouseButton == 0 || mouseButton == 1) {
            actions.send(NinaActions.CLICK, slot, mouseButton | (Interactable.hasShiftDown() ? 2 : 0));
        } else {
            return Result.ACCEPT;
        }
        return Result.SUCCESS;
    }
}

package com.fouristhenumber.utilitiesinexcess.compat.chromatictooltips;

import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import com.fouristhenumber.utilitiesinexcess.render.ItemGridTooltip;
import com.slprime.chromatictooltips.api.ITooltipComponent;
import com.slprime.chromatictooltips.api.TooltipContext;
import com.slprime.chromatictooltips.event.ItemInfoEnricherEvent;
import com.slprime.chromatictooltips.util.TooltipFontContext;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Shows {@link ItemGridTooltip.Provider} contents in tooltips drawn by ChromaticTooltips, which doesn't post the
 * GTNHLib event that {@link ItemGridTooltip} relies on.
 */
public class ItemGridChromaticTooltip implements ITooltipComponent {

    private final List<ItemStack> stacks;
    private final int columns;
    private final int rows;

    public ItemGridChromaticTooltip(List<ItemStack> stacks, int columns, int rows) {
        this.stacks = stacks;
        this.columns = columns;
        this.rows = rows;
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.register(new EventHandler());
    }

    @Override
    public int getWidth() {
        return ItemGridTooltip.gridWidth(stacks.size(), columns);
    }

    @Override
    public int getHeight() {
        return ItemGridTooltip.gridHeight(stacks.size(), columns, rows);
    }

    @Override
    public int getSpacing() {
        return TooltipFontContext.DEFAULT_SPACING;
    }

    @Override
    public void draw(int x, int y, int availableWidth, TooltipContext context) {
        ItemGridTooltip.drawGrid(TooltipFontContext.getFontRenderer(), stacks, x, y, columns, rows);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * stacks.size() + columns) + rows;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ItemGridChromaticTooltip other) || columns != other.columns
            || rows != other.rows
            || stacks.size() != other.stacks.size()) {
            return false;
        }
        for (int i = 0; i < stacks.size(); i++) {
            if (!ItemStack.areItemStacksEqual(stacks.get(i), other.stacks.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static class EventHandler {

        @SubscribeEvent
        public void onItemInfo(ItemInfoEnricherEvent event) {
            ItemStack stack = event.target.getItem();
            if (stack == null || !(stack.getItem() instanceof ItemGridTooltip.Provider provider)) {
                return;
            }

            event.tooltip.addAll(provider.getGridHeader(stack, Collections.emptyList()));
            List<ItemStack> contents = provider.getGridContents(stack);
            if (!contents.isEmpty()) {
                event.tooltip
                    .add(new ItemGridChromaticTooltip(contents, provider.getGridColumns(), provider.getGridRows()));
            }
            event.tooltip.addAll(provider.getGridFooter(stack));
        }
    }
}

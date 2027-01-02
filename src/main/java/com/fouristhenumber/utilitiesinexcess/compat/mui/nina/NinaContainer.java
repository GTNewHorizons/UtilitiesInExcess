package com.fouristhenumber.utilitiesinexcess.compat.mui.nina;

import java.util.function.Supplier;

import net.minecraft.item.ItemStack;

import com.cleanroommc.modularui.screen.ModularContainer;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;

/** N.I.N.A. menu container: shift-clicking a block puts it into the N.I.N.A. first. */
public class NinaContainer extends ModularContainer {

    private final Supplier<ItemStack> nina;

    public NinaContainer(Supplier<ItemStack> nina) {
        this.nina = nina;
    }

    @Override
    protected ItemStack transferItem(ModularSlot fromSlot, ItemStack fromStack) {
        ItemStack stack = nina.get();
        if (ItemNina.isNina(stack) && NinaStorage.canStore(fromStack)) {
            fromStack.stackSize -= NinaStorage.insertAnywhere(stack, fromStack, fromStack.stackSize);
            if (fromStack.stackSize <= 0) return fromStack;
        }
        return super.transferItem(fromSlot, fromStack);
    }
}

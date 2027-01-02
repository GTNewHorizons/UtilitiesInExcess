package com.fouristhenumber.utilitiesinexcess.compat.opencomputers;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import com.fouristhenumber.utilitiesinexcess.common.blocks.voidquarry.BlockVoidQuarry;

import li.cil.oc.api.driver.EnvironmentProvider;

public final class VoidQuarryEnvironmentProvider implements EnvironmentProvider {

    @Override
    public Class<?> getEnvironment(ItemStack stack) {
        if (stack == null || stack.getItem() == null
            || !(Block.getBlockFromItem(stack.getItem()) instanceof BlockVoidQuarry)) {
            return null;
        }
        return VoidQuarryEnvironment.class;
    }
}

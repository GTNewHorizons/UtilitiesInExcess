package com.fouristhenumber.utilitiesinexcess.common.recipe;

import java.util.Random;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.fouristhenumber.utilitiesinexcess.ModItems;

public class RecipeUnsigil implements IRecipe {

    private long resultSeed;

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        resultSeed = world.rand.nextLong();
        int sigilCount = 0;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() != ModItems.INVERSION_SIGIL_INACTIVE.get() || stack.hasTagCompound()
                || stack.stackSize != 1) return false;
            sigilCount++;
        }
        return sigilCount == 1;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        Random rand = new Random(resultSeed);
        return new ItemStack(net.minecraft.init.Items.iron_ingot, 1 + rand.nextInt(63));
    }

    @Override
    public int getRecipeSize() {
        return 1;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(net.minecraft.init.Items.iron_ingot);
    }
}

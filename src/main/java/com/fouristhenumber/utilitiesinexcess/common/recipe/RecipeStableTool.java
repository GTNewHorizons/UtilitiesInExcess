package com.fouristhenumber.utilitiesinexcess.common.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.fouristhenumber.utilitiesinexcess.ModItems;

/**
 * Tool recipe that gives a stable enchanted result when a Mobius-quality ingot is used.
 */
public class RecipeStableTool extends ShapedOreRecipe {

    private final ItemStack stableOutput;

    public RecipeStableTool(ItemStack output, ItemStack stableOutput, Object... params) {
        super(output, params);
        this.stableOutput = stableOutput == null ? output : stableOutput;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        if (hasStableIngredient(inv)) {
            return stableOutput.copy();
        }
        return super.getCraftingResult(inv);
    }

    private static boolean hasStableIngredient(InventoryCrafting inv) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack != null && stack.getItem() == ModItems.INVERTED_INGOT.get()) {
                int meta = stack.getItemDamage();
                if (meta == 1 || meta == 2) return true;
            }
        }
        return false;
    }
}

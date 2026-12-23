package com.fouristhenumber.utilitiesinexcess.common.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;

/** Upgrade to the next Mark, keeping the stored blocks and settings. */
public class RecipeNinaUpgrade extends ShapedOreRecipe {

    static {
        RecipeSorter.register(
            "utilitiesinexcess:nina_upgrade",
            RecipeNinaUpgrade.class,
            RecipeSorter.Category.SHAPED,
            "after:forge:shapedore");
    }

    public RecipeNinaUpgrade(ItemStack result, Object... recipe) {
        super(result, recipe);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack result = super.getCraftingResult(grid);
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (ItemNina.isNina(stack) && stack.stackTagCompound != null) {
                result.stackTagCompound = (NBTTagCompound) stack.stackTagCompound.copy();
                break;
            }
        }
        return result;
    }
}

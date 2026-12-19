package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.world.World;

/**
 * Shaped recipe that compares item NBT as well as item and damage. Vanilla shaped recipes ignore NBT, which makes
 * all ForgeMultipart material recipes with the same part shape match each other.
 */
public class NBTShapedRecipe extends ShapedRecipes {

    public NBTShapedRecipe(int width, int height, ItemStack[] items, ItemStack output) {
        super(width, height, items, output);
    }

    /**
     * Builds a shaped recipe from CraftingManager-style parameters (pattern strings/arrays plus char-key pairs).
     * All ingredients must already be ItemStacks.
     */
    public static NBTShapedRecipe fromParams(ItemStack output, Object[] params) {
        int index = 0;
        List<String> rows = new ArrayList<>();
        if (index < params.length && params[index] instanceof String[]array) {
            rows.addAll(Arrays.asList(array));
            index++;
        } else {
            while (index < params.length && params[index] instanceof String row) {
                rows.add(row);
                index++;
            }
        }
        if (rows.isEmpty()) return null;

        Map<Character, ItemStack> keys = new HashMap<>();
        for (; index + 1 < params.length; index += 2) {
            if (params[index] instanceof Character key && params[index + 1] instanceof ItemStack stack) {
                keys.put(key, stack);
            }
        }

        int width = rows.get(0)
            .length();
        int height = rows.size();
        ItemStack[] items = new ItemStack[width * height];
        for (int y = 0; y < height; y++) {
            String row = rows.get(y);
            if (row.length() != width) return null;
            for (int x = 0; x < width; x++) {
                ItemStack ingredient = keys.get(row.charAt(x));
                items[x + y * width] = ingredient == null ? null : ingredient.copy();
            }
        }
        return new NBTShapedRecipe(width, height, items, output);
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        for (int x = 0; x <= 3 - recipeWidth; x++) {
            for (int y = 0; y <= 3 - recipeHeight; y++) {
                if (checkMatch(inventory, x, y, false) || checkMatch(inventory, x, y, true)) return true;
            }
        }
        return false;
    }

    private boolean checkMatch(InventoryCrafting inventory, int startX, int startY, boolean mirror) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int recipeX = col - startX;
                int recipeY = row - startY;
                ItemStack expected = null;
                if (recipeX >= 0 && recipeY >= 0 && recipeX < recipeWidth && recipeY < recipeHeight) {
                    int x = mirror ? recipeWidth - recipeX - 1 : recipeX;
                    expected = recipeItems[x + recipeY * recipeWidth];
                }
                if (!matchesIngredient(expected, inventory.getStackInRowAndColumn(row, col))) return false;
            }
        }
        return true;
    }

    private static boolean matchesIngredient(ItemStack expected, ItemStack actual) {
        if (expected == null || actual == null) return expected == actual;
        if (expected.getItem() != actual.getItem()) return false;
        if (expected.getItemDamage() != 32767 && expected.getItemDamage() != actual.getItemDamage()) return false;
        return ItemStack.areItemStackTagsEqual(expected, actual);
    }
}

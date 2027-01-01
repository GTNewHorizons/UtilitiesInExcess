package com.fouristhenumber.utilitiesinexcess.common.recipe;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.fouristhenumber.utilitiesinexcess.ModItems;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemInversionSigilActive;
import com.fouristhenumber.utilitiesinexcess.config.items.InversionConfig;

public class RecipeUnEnchanting implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return getCraftingResult(inv) != null;
    }

    @SuppressWarnings("unchecked")
    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        if (inv.getSizeInventory() != 9) return null;

        int sigilCol = -1;
        for (int col = 0; col < 3; col++) {
            boolean any = false;
            boolean all = true;
            for (int row = 0; row < 3; row++) {
                ItemStack stack = inv.getStackInRowAndColumn(col, row);
                if (stack != null) any = true;
                else all = false;
            }
            if (any) {
                if (sigilCol != -1 || !all) return null;
                sigilCol = col;
            }
        }
        if (sigilCol == -1) return null;

        ItemStack top = inv.getStackInRowAndColumn(sigilCol, 0);
        ItemStack middle = inv.getStackInRowAndColumn(sigilCol, 1);
        ItemStack bottom = inv.getStackInRowAndColumn(sigilCol, 2);
        if (top == null || middle == null || bottom == null) return null;
        if (top.getItem()
            .hasContainerItem(top)) return null;

        if (middle.getItem() != ModItems.INVERSION_SIGIL_ACTIVE.get()) return null;
        if (InversionConfig.INSTANCE.awakenedInversionDurability > 0) {
            if (!middle.hasTagCompound() || !middle.getTagCompound()
                .hasKey(ItemInversionSigilActive.DURABILITY_NBT_KEY)) return null;
            int uses = middle.getTagCompound()
                .getInteger(ItemInversionSigilActive.DURABILITY_NBT_KEY);
            if (uses <= 0) return null;
        }

        if (top.getItem() == Items.iron_ingot && bottom.getItem() == Items.diamond) return null;

        Map<Integer, Integer> topEnchants = EnchantmentHelper.getEnchantments(top);
        Map<Integer, Integer> bottomEnchants = EnchantmentHelper.getEnchantments(bottom);

        if (bottomEnchants == null || bottomEnchants.isEmpty()) {
            if (bottom.getItem() != Items.book || top.getItem() == Items.book
                || topEnchants == null
                || topEnchants.isEmpty()) return null;

            Map<Integer, Integer> result = new LinkedHashMap<>();
            for (Map.Entry<Integer, Integer> entry : topEnchants.entrySet()) {
                int level = entry.getValue();
                if (level > 1) result.put(entry.getKey(), level - 1);
            }
            return withEnchantments(top, result);
        }

        Map<Integer, Integer> result = new LinkedHashMap<>();
        boolean matched = false;
        for (Map.Entry<Integer, Integer> entry : topEnchants.entrySet()) {
            int level = entry.getValue();
            if (bottomEnchants.containsKey(entry.getKey())) {
                matched = true;
                level -= bottomEnchants.get(entry.getKey());
                if (level > 0) result.put(entry.getKey(), level);
            } else {
                result.put(entry.getKey(), level);
            }
        }
        if (!matched) return null;

        return withEnchantments(top, result);
    }

    private static ItemStack withEnchantments(ItemStack stack, Map<Integer, Integer> enchantments) {
        ItemStack copy = stack.copy();
        copy.stackSize = 1;
        if (copy.getItem() == Items.enchanted_book) {
            if (copy.hasTagCompound()) {
                copy.getTagCompound()
                    .removeTag("StoredEnchantments");
            }
            if (enchantments.isEmpty()) return new ItemStack(Items.book);
        } else if (copy.hasTagCompound()) {
            copy.getTagCompound()
                .removeTag("ench");
        }
        EnchantmentHelper.setEnchantments(enchantments, copy);
        return copy;
    }

    @Override
    public int getRecipeSize() {
        return 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}

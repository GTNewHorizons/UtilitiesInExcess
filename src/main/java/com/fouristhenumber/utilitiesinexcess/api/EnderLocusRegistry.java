package com.fouristhenumber.utilitiesinexcess.api;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.ModItems;
import com.fouristhenumber.utilitiesinexcess.common.recipe.DisableableItemStack;

import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;

public final class EnderLocusRegistry {

    private static final EnderLocusRegistry REGISTRY = new EnderLocusRegistry();

    private final ObjectList<EnderLocusRecipe> recipes = new ObjectArrayList<>();

    private EnderLocusRegistry() {}

    public static EnderLocusRegistry instance() {
        return REGISTRY;
    }

    public void addRecipe(ItemStack output, String[] pattern, Object... inputs) {
        verifyPattern(pattern);

        // Parse the input mapping
        Char2ObjectMap<Object> mapping = new Char2ObjectOpenHashMap<>();
        for (int i = 0; i < inputs.length; i += 2) {
            char symbol = (char) inputs[i];
            Object rawInput = inputs[i + 1];

            if (rawInput instanceof Item item) {
                mapping.put(symbol, new ItemStack(item));
            } else if (rawInput instanceof Block block) {
                mapping.put(symbol, new ItemStack(block, 1, OreDictionary.WILDCARD_VALUE));
            } else if (rawInput instanceof ItemStack stack) {
                mapping.put(symbol, stack.copy());
            } else if (rawInput instanceof DisableableItemStack stack) {
                mapping.put(symbol, stack.theStack);
            } else if (rawInput instanceof ModItems item) {
                mapping.put(symbol, item.newItemStack());
            } else if (rawInput instanceof ModBlocks block) {
                mapping.put(symbol, block.newItemStack());
            } else if (rawInput instanceof String ore) {
                mapping.put(
                    symbol,
                    OreDictionary.getOres(ore)
                        .toArray(new ItemStack[0]));
            }
        }

        // Build the input array, a 3x3 going left->right then top->bottom
        Object[] inputArray = new Object[9];
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                char symbol = pattern[row].charAt(col);

                if (mapping.containsKey(symbol)) {
                    inputArray[row * 3 + col] = mapping.get(symbol);
                } else {
                    inputArray[row * 3 + col] = null;
                }
            }
        }

        if (!isRecipeEnabled(output, inputArray)) return;

        EnderLocusRecipe enderLocusRecipe = new EnderLocusRecipe(inputArray, output);
        this.recipes.add(enderLocusRecipe);
    }

    public void addRecipe(EnderLocusRecipe recipe) {
        if (recipe == null || !isRecipeEnabled(recipe.getOutput(), recipe.getInputs())) return;
        this.recipes.add(recipe);
    }

    public void removeDisabledRecipes() {
        this.recipes.removeIf(recipe -> !isRecipeEnabled(recipe.getOutput(), recipe.getInputs()));
    }

    private static boolean isRecipeEnabled(ItemStack output, Object[] inputs) {
        if (output == null || !DisableableItemStack.isEnabled(output)) return false;
        if (inputs != null) {
            for (Object input : inputs) {
                if (input != null && !DisableableItemStack.isIngredientEnabled(input)) return false;
            }
        }
        return true;
    }

    private void verifyPattern(String[] pattern) {
        if (pattern == null || pattern.length != 3
            || pattern[0].length() != 3
            || pattern[1].length() != 3
            || pattern[2].length() != 3) {
            throw new IllegalArgumentException("Ender Locus recipe pattern must be 3 strings each with 3 characters");
        }
    }

    public List<EnderLocusRecipe> removeRecipes(Predicate<EnderLocusRecipe> test) {
        ArrayList<EnderLocusRecipe> removed = new ArrayList<>(3);

        this.recipes.removeIf(recipe -> {
            if (test.test(recipe)) {
                removed.add(recipe);
                return true;
            } else {
                return false;
            }
        });

        return removed;
    }

    public void removeRecipe(EnderLocusRecipe recipe) {
        this.recipes.remove(recipe);
    }

    public ItemStack findRecipe(InventoryCrafting inv, boolean consume) {
        for (EnderLocusRecipe recipe : this.recipes) {
            if (recipe.matches(inv)) {
                if (consume) {
                    for (int i = 0; i < 9; i++) {
                        inv.decrStackSize(i, 1);
                    }
                }
                return recipe.getResult();
            }
        }
        return null;
    }

    public List<EnderLocusRecipe> getAllRecipes() {
        return ObjectLists.unmodifiable(this.recipes);
    }
}

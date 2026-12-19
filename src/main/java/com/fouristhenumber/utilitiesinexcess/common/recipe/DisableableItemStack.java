package com.fouristhenumber.utilitiesinexcess.common.recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.ModItems;

import cpw.mods.fml.common.registry.GameRegistry;

public class DisableableItemStack {

    public static boolean addFurnaceRecipe(Object inputObject, Object outputObject, float exp) {
        if (!isEnabled(inputObject) || !isEnabled(outputObject)) return false;
        ItemStack input = getItem(inputObject);
        ItemStack output = getItem(outputObject);
        if (input == null || output == null) return false;

        FurnaceRecipes.smelting()
            .func_151394_a(input, output, exp);
        return true;
    }

    public static boolean addShapedRecipe(Object outputObject, Object... params) {
        if (!isEnabled(outputObject)) return false;
        ItemStack output = getItem(outputObject);
        if (output == null) return false;
        for (Object o : params) if (!isEnabled(o)) return false;
        GameRegistry.addShapedRecipe(output, parseParams(params));
        return true;
    }

    public static boolean addShapelessRecipe(Object outputObject, Object... params) {
        if (!isEnabled(outputObject)) return false;
        ItemStack output = getItem(outputObject);
        if (output == null) return false;
        for (Object o : params) if (!isEnabled(o)) return false;
        GameRegistry.addShapelessRecipe(output, parseParams(params));
        return true;
    }

    public static boolean isEnabled(Object disableable) {
        if (disableable == null) return true;
        if (disableable instanceof ModItems mi) return mi.isEnabled();
        if (disableable instanceof ModBlocks mb) return mb.isEnabled();
        if (disableable instanceof DisableableItemStack dstack) {
            return isEnabled(dstack.disableable) && isEnabled(dstack.theStack);
        }
        if (disableable instanceof ItemStack stack) return !isDisabledStack(stack);
        if (disableable instanceof Item item) return !isDisabledItem(item);
        if (disableable instanceof Block block) return !isDisabledBlock(block);
        if (disableable instanceof Object[]inputs) {
            for (Object input : inputs) if (!isEnabled(input)) return false;
            return true;
        }
        if (disableable instanceof Iterable<?>inputs) {
            for (Object input : inputs) if (!isEnabled(input)) return false;
            return true;
        }
        return true;
    }

    public static boolean isIngredientEnabled(Object ingredient) {
        if (ingredient instanceof Object[]alternatives) {
            for (Object alternative : alternatives) {
                if (alternative != null && isIngredientEnabled(alternative)) return true;
            }
            return false;
        }
        if (ingredient instanceof Iterable<?>alternatives) {
            for (Object alternative : alternatives) {
                if (alternative != null && isIngredientEnabled(alternative)) return true;
            }
            return false;
        }
        return isEnabled(ingredient);
    }

    public static void removeDisabledRecipes() {
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        recipes.removeIf(DisableableItemStack::recipeUsesDisabled);
        PeacefulRecipe.shapedPeacefulRecipes.removeIf(DisableableItemStack::recipeUsesDisabled);

        Map<ItemStack, ItemStack> smelting = FurnaceRecipes.smelting()
            .getSmeltingList();
        smelting.entrySet()
            .removeIf(entry -> !isEnabled(entry.getKey()) || !isEnabled(entry.getValue()));
    }

    private static boolean recipeUsesDisabled(IRecipe recipe) {
        if (recipe == null) return false;
        if (recipe.getRecipeOutput() != null && !isEnabled(recipe.getRecipeOutput())) return true;
        if (recipe instanceof PeacefulRecipe peaceful) return recipeUsesDisabled(peaceful.getDelegate());
        if (recipe instanceof ShapedRecipes shaped) {
            return hasDisabledStack(shaped.recipeItems == null ? null : Arrays.asList(shaped.recipeItems));
        }
        if (recipe instanceof ShapelessRecipes shapeless) return hasDisabledStack(shapeless.recipeItems);
        if (recipe instanceof ShapedOreRecipe shapedOre) {
            return hasDisabledIngredient(shapedOre.getInput() == null ? null : Arrays.asList(shapedOre.getInput()));
        }
        if (recipe instanceof ShapelessOreRecipe shapelessOre) return hasDisabledIngredient(shapelessOre.getInput());
        return false;
    }

    private static boolean hasDisabledStack(Iterable<?> stacks) {
        if (stacks == null) return false;
        for (Object stack : stacks) {
            if (stack instanceof ItemStack s && isDisabledStack(s)) return true;
        }
        return false;
    }

    private static boolean hasDisabledIngredient(Iterable<?> inputs) {
        if (inputs == null) return false;
        for (Object input : inputs) {
            if (input != null && !isIngredientEnabled(input)) return true;
        }
        return false;
    }

    private static boolean isDisabledStack(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        if (item == null) return true;
        if (isDisabledItem(item)) return true;
        return item instanceof ItemBlock && isDisabledBlock(Block.getBlockFromItem(item));
    }

    private static boolean isDisabledItem(Item item) {
        if (item == null) return true;
        for (ModItems modItem : ModItems.VALUES) {
            if (!modItem.isEnabled() && modItem.get() == item) return true;
        }
        return false;
    }

    private static boolean isDisabledBlock(Block block) {
        if (block == null) return false;
        for (ModBlocks modBlock : ModBlocks.VALUES) {
            if (!modBlock.isEnabled() && modBlock.get() == block) return true;
        }
        return false;
    }

    public static ItemStack getItem(Object disableable) {
        if (disableable instanceof ModItems mi) return new ItemStack(mi.get());
        if (disableable instanceof ModBlocks mb) return new ItemStack(mb.getItem());
        if (disableable instanceof Item i) return new ItemStack(i);
        if (disableable instanceof ItemStack stack) return stack;
        if (disableable instanceof DisableableItemStack dstack) return dstack.theStack;
        return null;
    }

    public static Object[] parseParams(Object... params) {
        ArrayList<Object> parsedParams = new ArrayList<>();
        for (Object o : params) {
            ItemStack parsedItem = getItem(o);
            if (parsedItem != null) parsedParams.add(parsedItem);
            else parsedParams.add(o);
        }
        return parsedParams.toArray();
    }

    public final ItemStack theStack;
    public final Object disableable;

    public DisableableItemStack(ItemStack theStack, Object disableable) {
        this.theStack = theStack;
        this.disableable = disableable;
    }

    public DisableableItemStack(ModItems mi) {
        this.theStack = new ItemStack(mi.get());
        this.disableable = mi;
    }

    public DisableableItemStack(ModItems mi, int amount) {
        this.theStack = new ItemStack(mi.get(), amount);
        this.disableable = mi;

    }

    public DisableableItemStack(ModItems mi, int amount, int meta) {
        this.theStack = new ItemStack(mi.get(), amount, meta);
        this.disableable = mi;

    }

    public DisableableItemStack(ModBlocks mi) {
        this.theStack = new ItemStack(mi.get());
        this.disableable = mi;

    }

    public DisableableItemStack(ModBlocks mi, int amount) {
        this.theStack = new ItemStack(mi.get(), amount);
        this.disableable = mi;

    }

    public DisableableItemStack(ModBlocks mi, int amount, int meta) {
        this.theStack = new ItemStack(mi.get(), amount, meta);
        this.disableable = mi;

    }
}

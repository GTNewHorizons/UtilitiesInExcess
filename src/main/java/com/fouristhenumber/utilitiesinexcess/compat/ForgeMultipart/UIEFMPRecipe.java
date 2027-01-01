package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart;

import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import codechicken.microblock.ItemMicroPart;
import codechicken.microblock.MicroMaterialRegistry;
import codechicken.microblock.MicroRecipe;
import codechicken.microblock.handler.MicroblockProxy;

/**
 * This class is a recipe matcher for microblocks. Define a recipe similar to a shaped recipe but mapping
 * characters to the listed helper functions (fixed, rawBlock, and part)
 */
public class UIEFMPRecipe implements IRecipe {

    private static final String ANY = "";
    private final String pattern;
    private final Map<Character, Ingredient> keys;
    private final ItemStack output;

    public UIEFMPRecipe(ItemStack output, String pattern, Map<Character, Ingredient> keys) {
        this.output = output;
        this.pattern = pattern;
        this.keys = keys;
    }

    /**
     * @param material finds the material name of a matching item, {@link #ANY} if it has none, or null if the item does
     *                 not match
     * @param example  the item to show in NEI for a material ID
     */
    record Ingredient(Function<ItemStack, String> material, IntFunction<ItemStack> example) {}

    /**
     * Item will be considered matching if it is a forge microblock with the correct meta.
     * {@link #getCraftingResult(InventoryCrafting)} will verify that all materials match.
     */
    static Ingredient part(int damage) {
        return new Ingredient(s -> {
            if (s.getItem() != MicroblockProxy.itemMicro() || s.getItemDamage() != damage || !s.hasTagCompound())
                return null;
            String mat = s.getTagCompound()
                .getString("mat");
            return mat.isEmpty() ? null : mat;
        }, id -> ItemMicroPart.create(damage, id));
    }

    /**
     * Item will be considered matching if it is a block which maps to a micromaterial.
     * {@link #getCraftingResult(InventoryCrafting)} will verify that all materials match.
     */
    static Ingredient rawBlock() {
        return new Ingredient(s -> {
            int id = MicroRecipe.findMaterial(s);
            return id < 0 ? null : MicroMaterialRegistry.materialName(id);
        },
            id -> MicroMaterialRegistry.getMaterial(id)
                .getItem());
    }

    /**
     * Item will be considered matching if it is the exact item and meta provided.
     */
    static Ingredient fixed(Item item, int meta) {
        return new Ingredient(
            s -> s.getItem() == item && (meta == OreDictionary.WILDCARD_VALUE || s.getItemDamage() == meta) ? ANY
                : null,
            id -> new ItemStack(item, 1, meta));
    }

    /** The ingredients for one material. {@link UIEFMPMaterialRecipe} passes this on to NEI. */
    public ItemStack[] getMaterialGrid(int material) {
        ItemStack[] grid = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            char c = pattern.charAt(i);
            if (c != ' ') grid[i] = keys.get(c)
                .example()
                .apply(material);
        }
        return grid;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        if (inv.getSizeInventory() != 9) return null;
        String material = null;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getStackInSlot(i);
            char c = pattern.charAt(i);
            if (c == ' ') {
                if (stack != null) return null;
                continue;
            }
            if (stack == null) return null;
            String found = keys.get(c)
                .material()
                .apply(stack);
            if (found == null) return null;
            if (found.equals(ANY)) continue;
            if (material != null && !material.equals(found)) return null;
            material = found;
        }
        if (material == null || "forgemicroblock:missing".equals(material)
            || MicroMaterialRegistry.getMaterial(material) == null) return null;

        ItemStack result = output.copy();
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("mat", material);
        result.setTagCompound(tag);
        return result;
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return getCraftingResult(inv) != null;
    }

    @Override
    public int getRecipeSize() {
        return 9;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return output.copy();
    }
}

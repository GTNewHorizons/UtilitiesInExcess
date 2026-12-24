package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart;

import java.util.Map;
import java.util.function.Function;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import codechicken.microblock.MicroMaterialRegistry;
import codechicken.microblock.MicroRecipe$;
import codechicken.microblock.handler.MicroblockProxy;

/**
 * This class is a recipe matcher for microblocks. Define a recipe similar to a shaped recipe but mapping
 * characters to the listed helper functions (fixed, rawBlock, and part)
 */
public class UIEFMPRecipe implements IRecipe {

    private static final String ANY = "";
    private final String pattern;
    private final Map<Character, Function<ItemStack, String>> keys;
    private final ItemStack output;

    public UIEFMPRecipe(ItemStack output, String pattern, Map<Character, Function<ItemStack, String>> keys) {
        this.output = output;
        this.pattern = pattern;
        this.keys = keys;
    }

    /**
     * Item will be considered matching if it is a forge microblock with the correct meta.
     * {@link #getCraftingResult(InventoryCrafting)} will verify that all materials match.
     */
    static Function<ItemStack, String> part(int damage) {
        return s -> {
            if (s.getItem() != MicroblockProxy.itemMicro() || s.getItemDamage() != damage || !s.hasTagCompound())
                return null;
            String mat = s.getTagCompound()
                .getString("mat");
            return mat.isEmpty() ? null : mat;
        };
    }

    /**
     * Item will be considered matching if it is a block which maps to a micromaterial.
     * {@link #getCraftingResult(InventoryCrafting)} will verify that all materials match.
     */
    static Function<ItemStack, String> rawBlock() {
        return s -> {
            int id = MicroRecipe$.MODULE$.findMaterial(s);
            return id < 0 ? null : MicroMaterialRegistry.materialName(id);
        };
    }

    /**
     * Item will be considered matching if it is the exact item and meta provided.
     */
    static Function<ItemStack, String> fixed(Item item, int meta) {
        return s -> s.getItem() == item && (meta == OreDictionary.WILDCARD_VALUE || s.getItemDamage() == meta) ? ANY
            : null;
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

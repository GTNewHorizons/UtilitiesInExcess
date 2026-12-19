package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.common.recipe.DisableableItemStack;

import codechicken.microblock.EdgeMicroClass;
import codechicken.microblock.FaceMicroClass;
import codechicken.microblock.ItemMicroPart;
import codechicken.microblock.MicroMaterialRegistry;

public class FMPRecipeLoader {

    private static final String MISSING_MATERIAL = "forgemicroblock:missing";

    public static void run() {

        int materialCount = FMPMaterials.materialCount();
        for (int id = 0; id < materialCount; id++) {
            String materialName = MicroMaterialRegistry.materialName(id);
            if (materialName == null || materialName.isEmpty()
                || MISSING_MATERIAL.equals(materialName)
                || MicroMaterialRegistry.getMaterial(materialName) == null) {
                continue;
            }
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("mat", materialName);

            // Pipe Jacket
            addShapedRecipe(
                withTag(FMPItems.UE_MULTI_PART.newItemStack(8, 0), tag),
                "CCC",
                "CWC",
                "CCC",
                'W',
                new ItemStack(Blocks.wool, 1, OreDictionary.WILDCARD_VALUE),
                'C',
                ItemMicroPart.create((FaceMicroClass.getClassId() << 8) | 1, materialName) // Cover
            );

            // Fence
            addShapedRecipe(
                withTag(FMPItems.UE_MULTI_PART.newItemStack(2, 1), tag),
                "pPp",
                "pPp",
                " P ",
                'p',
                ItemMicroPart.create((EdgeMicroClass.getClassId() << 8) | 2, materialName), // Post
                'P',
                ItemMicroPart.create((EdgeMicroClass.getClassId() << 8) | 4, materialName) // Pillar
            );

            // Wall
            addShapedRecipe(
                withTag(FMPItems.UE_MULTI_PART.newItemStack(5, 2), tag),
                " B ",
                "SBS",
                "SBS",
                'B',
                MicroMaterialRegistry.getMaterial(materialName)
                    .getItem(), // Block the material is derived from
                'S',
                ItemMicroPart.create((FaceMicroClass.getClassId() << 8) | 4, materialName) // Slab
            );

            // Sphere
            addShapedRecipe(
                withTag(FMPItems.UE_MULTI_PART.newItemStack(1, 3), tag),
                "CSC",
                "SUS",
                "CSC",
                'S',
                ItemMicroPart.create((FaceMicroClass.getClassId() << 8) | 4, materialName), // Slab
                'U',
                ModBlocks.INVERTED_BLOCK.newItemStack(),
                'C',
                ItemMicroPart.create((FaceMicroClass.getClassId() << 8) | 1, materialName) // Cover
            );
        }
    }

    public static ItemStack withTag(ItemStack stack, NBTTagCompound tag) {
        stack.setTagCompound(tag);
        return stack;
    }

    private static boolean addShapedRecipe(Object outputObject, Object... params) {
        if (!DisableableItemStack.isEnabled(outputObject)) return false;
        for (Object param : params) {
            if (!DisableableItemStack.isEnabled(param)) return false;
        }
        ItemStack output = DisableableItemStack.getItem(outputObject);
        if (output == null) return false;
        NBTShapedRecipe recipe = NBTShapedRecipe.fromParams(output, DisableableItemStack.parseParams(params));
        if (recipe == null) return false;
        CraftingManager.getInstance()
            .getRecipeList()
            .add(recipe);
        return true;
    }
}

package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart;

import static com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.UIEFMPRecipe.fixed;
import static com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.UIEFMPRecipe.part;
import static com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.UIEFMPRecipe.rawBlock;
import static net.minecraft.item.Item.getItemFromBlock;

import net.minecraft.init.Blocks;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.config.items.InversionConfig;
import com.google.common.collect.ImmutableMap;

import codechicken.microblock.EdgeMicroClass;
import codechicken.microblock.FaceMicroClass;
import cpw.mods.fml.common.registry.GameRegistry;

public class FMPRecipeLoader {

    public static void run() {

        RecipeSorter.register(
            "utilitiesinexcess:micro_shape",
            UIEFMPRecipe.class,
            RecipeSorter.Category.SHAPED,
            "after:forge:shapelessore");

        int face = FaceMicroClass.getClassId() << 8;
        int edge = EdgeMicroClass.getClassId() << 8;

        // Pipe Jacket
        GameRegistry.addRecipe(
            new UIEFMPRecipe(
                FMPItems.UE_MULTI_PART.newItemStack(8, 0),
                "CCC" + "CWC" + "CCC",
                ImmutableMap.of(
                    'C',
                    part(face | 1), // Cover
                    'W',
                    fixed(getItemFromBlock(Blocks.wool), OreDictionary.WILDCARD_VALUE))));

        // Fence
        GameRegistry.addRecipe(
            new UIEFMPRecipe(
                FMPItems.UE_MULTI_PART.newItemStack(2, 1),
                "pPp" + "pPp" + " P ",
                ImmutableMap.of(
                    'p',
                    part(edge | 2), // Post
                    'P',
                    part(edge | 4)))); // Pillar

        // Wall

        GameRegistry.addRecipe(
            new UIEFMPRecipe(
                FMPItems.UE_MULTI_PART.newItemStack(5, 2),
                " B " + "SBS" + "SBS",
                ImmutableMap.of(
                    'S',
                    part(face | 4), // Slab
                    'B',
                    rawBlock())));

        // Sphere
        GameRegistry.addRecipe(
            new UIEFMPRecipe(
                FMPItems.UE_MULTI_PART.newItemStack(1, 3),
                "CSC" + "SUS" + "CSC",
                ImmutableMap.of(
                    'S',
                    part(face | 4), // Slab
                    'U',
                    fixed(
                        InversionConfig.INSTANCE.enableInvertedIngot ? ModBlocks.INVERTED_BLOCK.getItem()
                            : getItemFromBlock(Blocks.diamond_block),
                        0), // Inverted block or fallback diamond block
                    'C',
                    part((face | 1))))); // Cover
    }
}

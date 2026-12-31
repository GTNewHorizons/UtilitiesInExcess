package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart;

import java.util.Map;

import net.minecraft.item.ItemStack;

import codechicken.microblock.IMicroMaterialRecipe;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Makes ForgeMultipart show the recipe on its NEI page. Only loaded if ForgeMultipart has {@link IMicroMaterialRecipe}.
 */
final class UIEFMPMaterialRecipe extends UIEFMPRecipe implements IMicroMaterialRecipe {

    private UIEFMPMaterialRecipe(ItemStack output, String pattern, Map<Character, Ingredient> keys) {
        super(output, pattern, keys);
    }

    static void register(ItemStack output, String pattern, Map<Character, Ingredient> keys) {
        GameRegistry.addRecipe(new UIEFMPMaterialRecipe(output, pattern, keys));
    }
}

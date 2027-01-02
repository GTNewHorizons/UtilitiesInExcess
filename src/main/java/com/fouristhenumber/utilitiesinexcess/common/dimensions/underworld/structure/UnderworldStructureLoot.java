package com.fouristhenumber.utilitiesinexcess.common.dimensions.underworld.structure;

import net.minecraft.init.Items;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

public final class UnderworldStructureLoot {

    public static final String PYRAMID = "uie:underworldPyramid";

    private UnderworldStructureLoot() {}

    public static void init() {
        ChestGenHooks pyramid = ChestGenHooks.getInfo(PYRAMID);
        pyramid.setMin(4);
        pyramid.setMax(7);
        pyramid.addItem(new WeightedRandomChestContent(Items.iron_ingot, 0, 3, 8, 10));
        pyramid.addItem(new WeightedRandomChestContent(Items.gold_ingot, 0, 2, 6, 8));
        pyramid.addItem(new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 5));
        pyramid.addItem(new WeightedRandomChestContent(Items.emerald, 0, 2, 5, 5));
        pyramid.addItem(new WeightedRandomChestContent(Items.gold_nugget, 0, 3, 9, 8));
        pyramid.addItem(new WeightedRandomChestContent(Items.bone, 0, 2, 6, 6));
        pyramid.addItem(new WeightedRandomChestContent(Items.golden_apple, 0, 1, 2, 2));
        pyramid.addItem(new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1));
    }
}

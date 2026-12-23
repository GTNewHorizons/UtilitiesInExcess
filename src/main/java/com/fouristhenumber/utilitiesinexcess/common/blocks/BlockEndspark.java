package com.fouristhenumber.utilitiesinexcess.common.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class BlockEndspark extends Block {

    public static final float ENCHANT_POWER_BONUS = 20f;

    public BlockEndspark() {
        super(Material.rock);
        setBlockName("endspark");
        setBlockTextureName("utilitiesinexcess:endspark");

        setResistance(2000F);
        setHardness(30F);
    }

    @Override
    public float getEnchantPowerBonus(World world, int x, int y, int z) {
        return ENCHANT_POWER_BONUS;
    }
}

package com.fouristhenumber.utilitiesinexcess.common.blocks;

import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityRadicallyReducedChest;

public class BlockRadicallyReducedChest extends BlockSignificantlyShrunkChest {

    public BlockRadicallyReducedChest() {
        super();
        setBlockName("radically_reduced_chest");
        setBlockBounds(0.4f, 0, 0.4f, 0.6f, 0.2f, 0.6f);
        setHardness(0.5F);
        setResistance(0.5F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityRadicallyReducedChest();
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof IInventory inventory && inventory.getStackInSlot(0) != null ? 15 : 0;
    }
}

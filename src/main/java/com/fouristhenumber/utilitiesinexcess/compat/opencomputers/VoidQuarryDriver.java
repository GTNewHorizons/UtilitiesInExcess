package com.fouristhenumber.utilitiesinexcess.compat.opencomputers;

import net.minecraft.world.World;

import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityVoidQuarry;

import li.cil.oc.api.network.ManagedEnvironment;
import li.cil.oc.api.prefab.DriverTileEntity;

public final class VoidQuarryDriver extends DriverTileEntity {

    @Override
    public Class<?> getTileEntityClass() {
        return TileEntityVoidQuarry.class;
    }

    @Override
    public ManagedEnvironment createEnvironment(World world, int x, int y, int z) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityVoidQuarry quarry) {
            return new VoidQuarryEnvironment(quarry);
        }
        return null;
    }
}

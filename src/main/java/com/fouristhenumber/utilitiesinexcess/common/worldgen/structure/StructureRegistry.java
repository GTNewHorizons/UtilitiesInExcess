package com.fouristhenumber.utilitiesinexcess.common.worldgen.structure;

import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureComponent;

public final class StructureRegistry {

    private static boolean singlePieceStartRegistered;

    private StructureRegistry() {}

    public static void registerSinglePieceStructure(Class<? extends StructureComponent> pieceClass, String pieceId) {
        if (!singlePieceStartRegistered) {
            MapGenStructureIO.registerStructure(SinglePieceStructureStart.class, "UIESinglePieceStart");
            singlePieceStartRegistered = true;
        }

        MapGenStructureIO.func_143031_a(pieceClass, pieceId);
    }
}

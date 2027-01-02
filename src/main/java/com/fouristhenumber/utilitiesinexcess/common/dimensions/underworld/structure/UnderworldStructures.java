package com.fouristhenumber.utilitiesinexcess.common.dimensions.underworld.structure;

import com.fouristhenumber.utilitiesinexcess.common.worldgen.structure.StructureRegistry;

public final class UnderworldStructures {

    private UnderworldStructures() {}

    public static void init() {
        UnderworldStructureLoot.init();
        StructureRegistry.registerSinglePieceStructure(UnderworldPyramidPiece.class, "UIEUnderworldPyramid");
    }
}

package com.fouristhenumber.utilitiesinexcess.common.worldgen.structure;

import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;

public class SinglePieceStructureStart extends StructureStart {

    public SinglePieceStructureStart() {}

    public SinglePieceStructureStart(int chunkX, int chunkZ, StructureComponent piece) {
        super(chunkX, chunkZ);
        this.components.add(piece);
        this.updateBoundingBox();
    }
}

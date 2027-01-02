package com.fouristhenumber.utilitiesinexcess.common.dimensions.underworld.structure;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import com.fouristhenumber.utilitiesinexcess.common.worldgen.structure.StructureTemplate;
import com.fouristhenumber.utilitiesinexcess.common.worldgen.structure.TemplateComponent;

public class UnderworldPyramidPiece extends TemplateComponent {

    public static final StructureTemplate TEMPLATE = StructureTemplate.builder()
        .palette('.', Blocks.air)
        .palette('B', Blocks.stonebrick, 0)
        .palette('M', Blocks.stonebrick, 1)
        .palette('C', Blocks.stonebrick, 2)
        .palette('K', Blocks.cobblestone, 0)
        .palette('N', Blocks.nether_brick, 0)
        .palette('O', Blocks.obsidian, 0)
        .palette('G', Blocks.glowstone, 0)
        .floorLayer(5)
        // Foundation layers
        .layer(
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK")
        .layer(
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK")
        .layer(
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK")
        .layer(
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK")
        .layer(
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK",
            "KKKKKKKKKKKKKKK")
        // Room floor
        .layer(
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB",
            "BBBBBBBBBBBBBBB")
        // Room walls
        .layer(
            "OBBBBBB.BBBBBBO",
            "B.............B",
            "B.............B",
            "B..NN.....NN..B",
            "B..NN.....NN..B",
            "B.............B",
            "B.............B",
            "C.............C",
            "B.............B",
            "B.............B",
            "B..NN.....NN..B",
            "B..NN.....NN..B",
            "B.............B",
            "B.............B",
            "OBBBBBBMBBBBBBO")
        .layer(
            "OBBBBBB.BBBBBBO",
            "B.............B",
            "B.............B",
            "B..NN.....NN..B",
            "B..NN.....NN..B",
            "B.............B",
            "B.............B",
            "C.............C",
            "B.............B",
            "B.............B",
            "B..NN.....NN..B",
            "B..NN.....NN..B",
            "B.............B",
            "B.............B",
            "OBBBBBBMBBBBBBO")
        .layer(
            "OBBBBBBMBBBBBBO",
            "B.............B",
            "B.............B",
            "B..NN.....NN..B",
            "B..NN.....NN..B",
            "B.............B",
            "B.............B",
            "C.............C",
            "B.............B",
            "B.............B",
            "B..NN.....NN..B",
            "B..NN.....NN..B",
            "B.............B",
            "B.............B",
            "OBBBBBBMBBBBBBO")
        // Room ceiling
        .layer(
            "...............",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBGBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BGBBBBGBBBBGB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBGBBBBBB.",
            ".BBBBBBBBBBBBB.",
            "...............")
        // Pyramid steps
        .layer(
            "...............",
            ".MBBBBBBBBBBBM.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".BBBBBBBBBBBBB.",
            ".MBBBBBBBBBBBM.",
            "...............")
        .layer(
            "...............",
            "...............",
            "..MBBBBBBBBBM..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..MBBBBBBBBBM..",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "..MBBBBBBBBBM..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..BBBBBBBBBBB..",
            "..MBBBBBBBBBM..",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...MBBBBBBBM...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...MBBBBBBBM...",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...MBBBBBBBM...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...BBBBBBBBB...",
            "...MBBBBBBBM...",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...............",
            "....MBBBBBM....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....MBBBBBM....",
            "...............",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...............",
            "....MBBBBBM....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....BBBBBBB....",
            "....MBBBBBM....",
            "...............",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            ".....MBBBM.....",
            ".....BBBBB.....",
            ".....BBBBB.....",
            ".....BBBBB.....",
            ".....MBBBM.....",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            ".....MBBBM.....",
            ".....BBBBB.....",
            ".....BBBBB.....",
            ".....BBBBB.....",
            ".....MBBBM.....",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "......MBM......",
            "......BBB......",
            "......MBM......",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "......MBM......",
            "......BBB......",
            "......MBM......",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............")
        .layer(
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            ".......G.......",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............",
            "...............")
        .build();

    public UnderworldPyramidPiece() {}

    public UnderworldPyramidPiece(int rotation, int minX, int minY, int minZ) {
        super(1);
        this.coordBaseMode = rotation;
        this.boundingBox = TEMPLATE.boundingBox(minX, minY, minZ, rotation);
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {}

    @Override
    protected void func_143011_b(NBTTagCompound tag) {}

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox clip) {
        placeTemplate(world, clip, TEMPLATE);

        placeLootChest(world, clip, random, 1, 6, 1, UnderworldStructureLoot.PYRAMID);
        placeLootChest(world, clip, random, 13, 6, 1, UnderworldStructureLoot.PYRAMID);
        placeLootChest(world, clip, random, 1, 6, 13, UnderworldStructureLoot.PYRAMID);
        placeLootChest(world, clip, random, 13, 6, 13, UnderworldStructureLoot.PYRAMID);

        placeSpawner(world, clip, random, 2, 6, 7);
        placeSpawner(world, clip, random, 12, 6, 7);
        placeSpawner(world, clip, random, 7, 6, 12);

        return true;
    }
}

package com.fouristhenumber.utilitiesinexcess.common.dimensions.underworld.structure;

import java.util.Random;

import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;

import com.fouristhenumber.utilitiesinexcess.common.dimensions.underworld.ChunkProviderUnderWorld;
import com.fouristhenumber.utilitiesinexcess.common.worldgen.structure.SinglePieceStructureStart;
import com.fouristhenumber.utilitiesinexcess.common.worldgen.structure.StructureTemplate;
import com.fouristhenumber.utilitiesinexcess.config.dimensions.UnderWorldConfig;
import com.gtnewhorizon.gtnhlib.hash.Fnv1a64;

public class MapGenUnderworldStructures extends MapGenStructure {

    // The template has five foundation layers below the floor, so a floor difference up to this value is covered.
    private static final int MAX_FLOOR_DIFFERENCE = 5;
    // The feature noise makes pillars above 0.75 and void holes at or below -0.7. Keep a small margin from both.
    private static final double MAX_STRUCTURE_FEATURE = 0.65;
    // Vanilla metadata rotation has no case for mode 2, so this generator only uses rotations 0, 1 and 3.
    private static final int[] ROTATIONS = { 0, 1, 3 };

    private final ChunkProviderUnderWorld provider;

    public MapGenUnderworldStructures(ChunkProviderUnderWorld provider) {
        this.provider = provider;
    }

    @Override
    public String func_143025_a() {
        return "UIEUnderworldStructures";
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
        if (!UnderWorldConfig.INSTANCE.enablePyramids) return false;

        int rarity = Math.max(1, UnderWorldConfig.INSTANCE.pyramidRarity);
        if (this.rand.nextInt(rarity) != 0) return false;

        return findPlacement(chunkX, chunkZ, true) != null;
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        Placement placement = findPlacement(chunkX, chunkZ, false);
        if (placement == null) return null;

        UnderworldPyramidPiece piece = new UnderworldPyramidPiece(
            placement.rotation,
            placement.minX,
            placement.minY,
            placement.minZ);

        return new SinglePieceStructureStart(chunkX, chunkZ, piece);
    }

    /**
     * Finds the placement of the pyramid in the given chunk. The result only depends on the world seed, the chunk
     * coordinates and the terrain, so this method is deterministic. When validate is true, the placement must also
     * fit the terrain, or null is returned.
     */
    private Placement findPlacement(int chunkX, int chunkZ, boolean validate) {
        Random random = new Random(placementSeed(chunkX, chunkZ));

        StructureTemplate template = UnderworldPyramidPiece.TEMPLATE;
        int rotation = ROTATIONS[random.nextInt(ROTATIONS.length)];

        boolean swapped = rotation == 1 || rotation == 3;
        int sizeX = swapped ? template.getDepth() : template.getWidth();
        int sizeZ = swapped ? template.getWidth() : template.getDepth();

        if (sizeX > 16 || sizeZ > 16) return null;

        int minX = chunkX * 16 + (16 - sizeX) / 2;
        int minZ = chunkZ * 16 + (16 - sizeZ) / 2;

        if (validate && !isClearOfFeatures(minX, minZ, minX + sizeX - 1, minZ + sizeZ - 1)) return null;

        int maxFloor = Integer.MIN_VALUE;
        int minFloor = Integer.MAX_VALUE;
        int minCeiling = Integer.MAX_VALUE;

        for (int x = minX; x < minX + sizeX; x++) {
            for (int z = minZ; z < minZ + sizeZ; z++) {
                int floor = this.provider.getFloorLevel(x, z);
                maxFloor = Math.max(maxFloor, floor);

                if (validate) {
                    int ceiling = this.provider.getCeilingLevel(x, z);
                    minFloor = Math.min(minFloor, floor);
                    minCeiling = Math.min(minCeiling, ceiling);
                }
            }
        }

        if (validate && maxFloor - minFloor > MAX_FLOOR_DIFFERENCE) return null;

        int minY = maxFloor - template.getFloorLayer();
        if (minY < 1) return null;
        if (validate && minY + template.getHeight() > minCeiling) return null;

        return new Placement(rotation, minX, minY, minZ);
    }

    /**
     * Checks that the footprint is not on a pillar or a void hole. It samples the corners, the edge midpoints and
     * the center, because the feature noise changes slowly and these points cover the whole footprint.
     */
    private boolean isClearOfFeatures(int minX, int minZ, int maxX, int maxZ) {
        int midX = (minX + maxX) / 2;
        int midZ = (minZ + maxZ) / 2;

        return isFeatureClear(minX, minZ) && isFeatureClear(maxX, minZ)
            && isFeatureClear(minX, maxZ)
            && isFeatureClear(maxX, maxZ)
            && isFeatureClear(midX, midZ)
            && isFeatureClear(midX, minZ)
            && isFeatureClear(midX, maxZ)
            && isFeatureClear(minX, midZ)
            && isFeatureClear(maxX, midZ);
    }

    private boolean isFeatureClear(int x, int z) {
        double feature = this.provider.getFeatureValue(x, z);
        return feature >= -MAX_STRUCTURE_FEATURE && feature <= MAX_STRUCTURE_FEATURE;
    }

    private long placementSeed(int chunkX, int chunkZ) {
        long seed = Fnv1a64.initialState();
        seed = Fnv1a64.hashStep(seed, this.worldObj.getSeed());
        seed = Fnv1a64.hashStep(seed, chunkX);
        seed = Fnv1a64.hashStep(seed, chunkZ);
        return seed;
    }

    private static final class Placement {

        final int rotation, minX, minY, minZ;

        Placement(int rotation, int minX, int minY, int minZ) {
            this.rotation = rotation;
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
        }
    }
}

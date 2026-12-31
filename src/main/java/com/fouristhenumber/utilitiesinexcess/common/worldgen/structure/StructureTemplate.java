package com.fouristhenumber.utilitiesinexcess.common.worldgen.structure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import com.gtnewhorizon.gtnhlib.util.data.BlockMeta;
import com.gtnewhorizon.gtnhlib.util.data.ImmutableBlockMeta;

/**
 * An immutable structure shape defined in code. A template is built from a palette of characters and a list of
 * horizontal layers, from the bottom layer to the top layer. Each layer is a list of rows. Row 0 is the northern-most
 * row (minimum Z). Characters in a row go from west to east (minimum X to maximum X).
 * The space character (' ') leaves the existing block in place. Every other character must be registered in the
 * palette, usually including '.' for air.
 */
public final class StructureTemplate {

    private final int width, height, depth, floorLayer;
    private final ImmutableBlockMeta[] blocks;

    private StructureTemplate(int width, int height, int depth, int floorLayer, ImmutableBlockMeta[] blocks) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.floorLayer = floorLayer;
        this.blocks = blocks;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getDepth() {
        return depth;
    }

    /**
     * Gets the layer that is the walk surface of the structure. The generator uses this to decide where the floor is
     * relative to the terrain.
     */
    public int getFloorLayer() {
        return floorLayer;
    }

    /**
     * Gets the block at the given template position, or null when the template leaves that position unchanged.
     */
    public ImmutableBlockMeta getBlock(int x, int y, int z) {
        return blocks[(y * depth + z) * width + x];
    }

    /**
     * Creates a bounding box for this template placed at the given position. Rotations 1 and 3 swap width and depth,
     * so this method accounts for the rotation to keep the bounding box correct.
     */
    public StructureBoundingBox boundingBox(int minX, int minY, int minZ, int rotation) {
        boolean swapped = rotation == 1 || rotation == 3;
        int sizeX = swapped ? depth : width;
        int sizeZ = swapped ? width : depth;

        return new StructureBoundingBox(minX, minY, minZ, minX + sizeX - 1, minY + height - 1, minZ + sizeZ - 1);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final Map<Character, ImmutableBlockMeta> palette = new HashMap<>();
        private final List<String[]> layers = new ArrayList<>();
        private int floorLayer = 0;

        private Builder() {}

        public Builder palette(char symbol, Block block) {
            return palette(symbol, block, 0);
        }

        public Builder palette(char symbol, Block block, int meta) {
            palette.put(symbol, new BlockMeta(block, meta));
            return this;
        }

        public Builder floorLayer(int floorLayer) {
            this.floorLayer = floorLayer;
            return this;
        }

        /**
         * Adds one horizontal layer, from bottom to top. The first row is the northern-most row (minimum Z).
         */
        public Builder layer(String... rows) {
            layers.add(rows);
            return this;
        }

        public StructureTemplate build() {
            if (layers.isEmpty()) throw new IllegalArgumentException("template needs at least one layer");

            int depth = layers.get(0).length;
            if (depth == 0) throw new IllegalArgumentException("template layer needs at least one row");

            int width = layers.get(0)[0].length();
            if (width == 0) throw new IllegalArgumentException("template row needs at least one character");

            int height = layers.size();
            if (floorLayer < 0 || floorLayer >= height)
                throw new IllegalArgumentException("floor layer must be between 0 and " + (height - 1));

            ImmutableBlockMeta[] blocks = new ImmutableBlockMeta[width * height * depth];

            for (int y = 0; y < height; y++) {
                String[] rows = layers.get(y);

                if (rows.length != depth) throw new IllegalArgumentException(
                    "layer " + y + " has " + rows.length + " rows, expected " + depth);

                for (int z = 0; z < depth; z++) {
                    String row = rows[z];

                    if (row.length() != width) throw new IllegalArgumentException(
                        "layer " + y + " row " + z + " has length " + row.length() + ", expected " + width);

                    for (int x = 0; x < width; x++) {
                        char symbol = row.charAt(x);

                        if (symbol == ' ') continue;

                        ImmutableBlockMeta block = palette.get(symbol);
                        if (block == null) throw new IllegalArgumentException(
                            "layer " + y + " row " + z + " uses unknown palette symbol '" + symbol + "'");

                        blocks[(y * depth + z) * width + x] = block;
                    }
                }
            }

            return new StructureTemplate(width, height, depth, floorLayer, blocks);
        }
    }
}

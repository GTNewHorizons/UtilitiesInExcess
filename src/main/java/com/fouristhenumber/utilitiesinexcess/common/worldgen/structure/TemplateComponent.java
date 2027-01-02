package com.fouristhenumber.utilitiesinexcess.common.worldgen.structure;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.DungeonHooks;

import com.gtnewhorizon.gtnhlib.util.data.ImmutableBlockMeta;

/**
 * Base class for a structure piece that is built from a {@link StructureTemplate}. It handles rotation, bounding box
 * clipping and metadata rotation for every block in the template.
 */
public abstract class TemplateComponent extends StructureComponent {

    protected TemplateComponent() {}

    protected TemplateComponent(int componentType) {
        super(componentType);
    }

    /**
     * Places all blocks of the template. The template's origin is the minimum corner of this component's bounding
     * box. Blocks outside the given clip box are skipped, which lets one piece spread over several chunks.
     */
    protected void placeTemplate(World world, StructureBoundingBox clip, StructureTemplate template) {
        for (int y = 0; y < template.getHeight(); y++) {
            for (int z = 0; z < template.getDepth(); z++) {
                for (int x = 0; x < template.getWidth(); x++) {
                    ImmutableBlockMeta block = template.getBlock(x, y, z);

                    if (block != null) {
                        placeTemplateBlock(world, clip, block.getBlock(), block.getBlockMeta(), x, y, z);
                    }
                }
            }
        }
    }

    /**
     * Places one block at a template position. The position is rotated to match the component's rotation, and the
     * metadata is rotated for directional blocks.
     */
    protected void placeTemplateBlock(World world, StructureBoundingBox clip, Block block, int meta, int x, int y,
        int z) {
        int worldX = getXWithOffset(x, z);
        int worldY = getYWithOffset(y);
        int worldZ = getZWithOffset(x, z);

        if (!clip.isVecInside(worldX, worldY, worldZ)) return;

        int rotatedMeta = getMetadataWithOffset(block, meta);
        if (world.getBlock(worldX, worldY, worldZ) == block
            && world.getBlockMetadata(worldX, worldY, worldZ) == rotatedMeta) return;

        world.setBlock(worldX, worldY, worldZ, block, rotatedMeta, 2);
    }

    /**
     * Places a chest with loot from the given Forge chest category at a template position. Does nothing when a chest
     * is already there.
     */
    protected boolean placeLootChest(World world, StructureBoundingBox clip, Random random, int x, int y, int z,
        String lootCategory) {
        int worldX = getXWithOffset(x, z);
        int worldY = getYWithOffset(y);
        int worldZ = getZWithOffset(x, z);

        if (!clip.isVecInside(worldX, worldY, worldZ)) return false;
        if (world.getBlock(worldX, worldY, worldZ) == Blocks.chest) return false;

        int chestMeta = getRotatedChestMetadata();
        if (!world.setBlock(worldX, worldY, worldZ, Blocks.chest, chestMeta, 2)) return false;

        if (!(world.getTileEntity(worldX, worldY, worldZ) instanceof TileEntityChest chest)) return false;
        ChestGenHooks loot = ChestGenHooks.getInfo(lootCategory);
        WeightedRandomChestContent.generateChestContents(random, loot.getItems(random), chest, loot.getCount(random));
        return true;
    }

    /**
     * Places a mob spawner at a template position. The mob comes from the Forge dungeon mob list, so mods and configs
     * can change it. Does nothing when a spawner is already there.
     */
    protected boolean placeSpawner(World world, StructureBoundingBox clip, Random random, int x, int y, int z) {
        int worldX = getXWithOffset(x, z);
        int worldY = getYWithOffset(y);
        int worldZ = getZWithOffset(x, z);

        if (!clip.isVecInside(worldX, worldY, worldZ)) return false;
        if (world.getBlock(worldX, worldY, worldZ) == Blocks.mob_spawner) return false;

        if (!world.setBlock(worldX, worldY, worldZ, Blocks.mob_spawner, 0, 2)) return false;
        if (!(world.getTileEntity(worldX, worldY, worldZ) instanceof TileEntityMobSpawner spawner)) return false;

        spawner.func_145881_a()
            .setEntityName(DungeonHooks.getRandomDungeonMob(random));
        return true;
    }

    /**
     * Returns chest metadata facing north, rotated to match this component's coordinate transform.
     * Chest metadata uses 2=north, 3=south, 4=west and 5=east.
     */
    private int getRotatedChestMetadata() {
        return switch (this.coordBaseMode) {
            case 1 -> 5; // east
            case 2 -> 3; // south
            case 3 -> 4; // west
            default -> 2; // north
        };
    }
}

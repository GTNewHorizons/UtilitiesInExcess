package com.fouristhenumber.utilitiesinexcess;

import net.minecraftforge.oredict.OreDictionary;

import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;

public class ModOreDictionary {

    public static void init() {
        // Items
        registerOre("ingotBedrockium", ModItems.BEDROCKIUM_INGOT);
        registerOre("ingotUnstable", ModItems.INVERTED_INGOT, OreDictionary.WILDCARD_VALUE);
        registerOre("ingotInverted", ModItems.INVERTED_INGOT, OreDictionary.WILDCARD_VALUE);
        registerOre("nuggetUnstable", ModItems.INVERTED_NUGGET);
        registerOre("nuggetInverted", ModItems.INVERTED_NUGGET);
        registerOre("craftingToolShears", ModItems.RECALL_SHEARS);

        // Blocks
        registerOre("burntQuartz", ModBlocks.DECORATIVE_BLOCKS, 2);
        registerOre("blockIcestone", ModBlocks.DECORATIVE_BLOCKS, 4);
        registerOre("blockEnderObsidian", ModBlocks.DECORATIVE_BLOCKS, 5);
        registerOre("bricksGravel", ModBlocks.DECORATIVE_BLOCKS, 6);
        registerOre("blockGlassSandy", ModBlocks.DECORATIVE_BLOCKS, 3);
        registerOre("blockMagicWood", ModBlocks.MAGIC_WOOD);
        registerOre("blockBedrockium", ModBlocks.BEDROCKIUM_BLOCK);
        registerOre("blockUnstable", ModBlocks.INVERTED_BLOCK);
        registerOre("blockInverted", ModBlocks.INVERTED_BLOCK);
        registerOre("blockEnderCore", ModBlocks.ENDSPARK);

        // Only registers the non-colored decorative glass, for parity with ExU.
        int[] glassMetas = { 0, 1, 2, 3, 6, 9, 12 };
        for (int meta : glassMetas) {
            registerOre("blockGlass", ModBlocks.DECORATIVE_GLASS, meta);
        }
        for (int i = 0; i < 9; i++) {
            registerOre("compressedCobblestone" + (i + 1) + "x", ModBlocks.COMPRESSED_COBBLESTONE, i);
            registerOre("compressedDirt" + (i + 1) + "x", ModBlocks.COMPRESSED_DIRT, i);
            registerOre("compressedSand" + (i + 1) + "x", ModBlocks.COMPRESSED_SAND, i);
            registerOre("compressedGravel" + (i + 1) + "x", ModBlocks.COMPRESSED_GRAVEL, i);
        }
        if (BlockConfig.coloredBlocks.coloredBlockOredict) {
            registerOre("bricksStone", ModBlocks.COLORED_STONE_BRICKS, OreDictionary.WILDCARD_VALUE);
            registerOre("plankWood", ModBlocks.COLORED_WOOD_PLANKS, OreDictionary.WILDCARD_VALUE);
            registerOre("glowstone", ModBlocks.COLORED_GLOWSTONE, OreDictionary.WILDCARD_VALUE);
            registerOre("stone", ModBlocks.COLORED_STONE, OreDictionary.WILDCARD_VALUE);
            registerOre("stoneSmooth", ModBlocks.COLORED_STONE, OreDictionary.WILDCARD_VALUE);
            registerOre("soulsand", ModBlocks.COLORED_SOUL_SAND, OreDictionary.WILDCARD_VALUE);
            registerOre("bricksClay", ModBlocks.COLORED_BRICKS, OreDictionary.WILDCARD_VALUE);
            registerOre("stoneCobble", ModBlocks.COLORED_COBBLESTONE, OreDictionary.WILDCARD_VALUE);
            registerOre("cobblestone", ModBlocks.COLORED_COBBLESTONE, OreDictionary.WILDCARD_VALUE);
            registerOre("blockLapis", ModBlocks.COLORED_LAPIS_BLOCK, OreDictionary.WILDCARD_VALUE);
            registerOre("obsidian", ModBlocks.COLORED_OBSIDIAN, OreDictionary.WILDCARD_VALUE);
            registerOre("blockRedstone", ModBlocks.COLORED_REDSTONE_BLOCK, OreDictionary.WILDCARD_VALUE);
            registerOre("blockAnyCarbon", ModBlocks.COLORED_COAL_BLOCK, OreDictionary.WILDCARD_VALUE);
            registerOre("blockCoal", ModBlocks.COLORED_COAL_BLOCK, OreDictionary.WILDCARD_VALUE);
        }
    }

    private static void registerOre(String name, ModItems item) {
        if (!item.isEnabled()) return;
        OreDictionary.registerOre(name, item.get());
    }

    private static void registerOre(String name, ModItems item, int meta) {
        if (!item.isEnabled()) return;
        OreDictionary.registerOre(name, item.newItemStack(1, meta));
    }

    private static void registerOre(String name, ModBlocks block) {
        if (!block.isEnabled()) return;
        OreDictionary.registerOre(name, block.get());
    }

    private static void registerOre(String name, ModBlocks block, int meta) {
        if (!block.isEnabled()) return;
        OreDictionary.registerOre(name, block.newItemStack(1, meta));
    }
}

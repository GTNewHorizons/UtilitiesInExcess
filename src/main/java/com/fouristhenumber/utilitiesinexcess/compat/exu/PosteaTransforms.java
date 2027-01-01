package com.fouristhenumber.utilitiesinexcess.compat.exu;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.ModItems;
import com.fouristhenumber.utilitiesinexcess.compat.Mods;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.blocks.ColoredBlocksTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items.DivisionSigilTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items.FilingCabinetItemTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items.ForgeMicroblockItemTransformer;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items.GoldenBagTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items.GoldenLassoTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.items.NodeUpgradeTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.CollectorTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.DrumTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.EnderQuarryTransform;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.FilingCabinetTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.FilterPipeTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.FullChestTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.GeneratorTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.MiniChestTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.QEDTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.RetrievalNodeTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.SpikeTransformation;
import com.fouristhenumber.utilitiesinexcess.compat.exu.postea.tileentities.TransferNodeTransformation;
import com.fouristhenumber.utilitiesinexcess.config.OtherConfig;
import com.gtnewhorizons.postea.api.BlockReplacementManager;
import com.gtnewhorizons.postea.api.FluidStackReplacementManager;
import com.gtnewhorizons.postea.api.ItemStackReplacementManager;
import com.gtnewhorizons.postea.api.TileEntityReplacementManager;

public class PosteaTransforms {

    public static void postInit() {
        transformItems();
        transformBlocks();
        transformTileEntities();
        transformFluids();
        ignoreMissingMappings();
    }

    private static void transformItems() {
        // Simple item transformers
        simpleItemMapping("ExtraUtilities:glove", ModItems.GLOVE);
        simpleItemMapping("ExtraUtilities:angelRing", 0, ModItems.HEAVENLY_RING_MAGIC, 0);
        simpleItemMapping("ExtraUtilities:angelRing", 1, ModItems.HEAVENLY_RING_FEATHER, 0);
        simpleItemMapping("ExtraUtilities:angelRing", 2, ModItems.HEAVENLY_RING_FAIRY, 0);
        simpleItemMapping("ExtraUtilities:angelRing", 3, ModItems.HEAVENLY_RING_DRAGON, 0);
        simpleItemMapping("ExtraUtilities:angelRing", 4, ModItems.HEAVENLY_RING_METAL, 0);
        simpleItemMapping("ExtraUtilities:heatingElement", ModItems.FIRE_BATTERY);
        simpleItemMapping("ExtraUtilities:builderswand", ModItems.BUILDERS_WAND);
        simpleItemMapping("ExtraUtilities:creativebuilderswand", ModItems.SUPER_BUILDERS_WAND);
        simpleItemMapping("ExtraUtilities:ethericsword", ModItems.LIMINAL_SWORD);
        simpleItemMapping("ExtraUtilities:destructionpickaxe", ModItems.ERASURE_PICKAXE);
        simpleItemMapping("ExtraUtilities:defoliageAxe", ModItems.SATING_AXE);
        simpleItemMapping("ExtraUtilities:erosionShovel", ModItems.ANTI_GRAVITY_SHOVEL);
        simpleItemMapping("ExtraUtilities:temporalHoe", ModItems.RETROGRADE_HOE);
        simpleItemMapping("ExtraUtilities:shears", ModItems.RECALL_SHEARS);
        simpleItemMapping("ExtraUtilities:sonar_goggles", ModItems.XRAY_GLASSES);
        simpleItemMapping("ExtraUtilities:paintbrush", ModItems.PAINT_ROLLER);
        simpleItemMapping("ExtraUtilities:bedrockiumIngot", ModItems.BEDROCKIUM_INGOT);
        simpleItemMapping("ExtraUtilities:scanner", ModItems.BLOCK_ANALYZER);
        simpleItemMapping("ExtraUtilities:unstableingot", 0, ModItems.INVERTED_INGOT, 1);
        simpleItemMapping("ExtraUtilities:unstableingot", 2, ModItems.INVERTED_INGOT, 2);
        simpleItemMapping("ExtraUtilities:unstableingot", 1, ModItems.INVERTED_NUGGET, 0);
        simpleItemMapping("ExtraUtilities:watering_can", 0, ModItems.WATERING_CAN_BASIC, 0);
        simpleItemMapping("ExtraUtilities:watering_can", 1, ModItems.WATERING_CAN_BASIC, 0);
        simpleItemMapping("ExtraUtilities:watering_can", 2, ModItems.WATERING_CAN_BASIC, 0);
        simpleItemMapping("ExtraUtilities:watering_can", 3, ModItems.WATERING_CAN_ELITE, 0);
        simpleItemMapping("ExtraUtilities:plant/ender_lilly", ModItems.ENDER_LOTUS_SEED);
        simpleItemMapping("ExtraUtilities:lawSword", ModItems.CHUNCHUNMARU);

        simpleBlockItemMapping("ExtraUtilities:drum", 0, ModBlocks.DRUM, 0);
        simpleBlockItemMapping("ExtraUtilities:drum", 1, ModBlocks.BEDROCKIUM_DRUM, 0);
        simpleBlockItemMapping("ExtraUtilities:endConstructor", 0, ModBlocks.ENDER_LOCUS, 0);
        simpleBlockItemMapping("ExtraUtilities:endConstructor", 2, ModBlocks.CONVERGENCE_CRYSTAL, 0);
        simpleBlockItemMapping("ExtraUtilities:endConstructor", 3, ModBlocks.CONVERGENCE_CRYSTAL, 0);

        // Custom transformers
        ItemStackReplacementManager
            .addTransformationHandler("ExtraUtilities:microblocks", new ForgeMicroblockItemTransformer());

        if (ModItems.PSEUDO_REVERSION_SIGIL.isEnabled() && ModItems.INVERSION_SIGIL_ACTIVE.isEnabled()
            && ModItems.INVERSION_SIGIL_INACTIVE.isEnabled()) {
            ItemStackReplacementManager
                .addTransformationHandler("ExtraUtilities:divisionSigil", new DivisionSigilTransformation());
        }
        if (ModItems.GOLDEN_BAG.isEnabled()) {
            ItemStackReplacementManager
                .addTransformationHandler("ExtraUtilities:golden_bag", new GoldenBagTransformation());
        }
        if (ModItems.MOB_JAR.isEnabled()) {
            ItemStackReplacementManager
                .addTransformationHandler("ExtraUtilities:golden_lasso", new GoldenLassoTransformation());
        }
        if (ModItems.TRANSFER_UPGRADE.isEnabled()) {
            ItemStackReplacementManager
                .addTransformationHandler("ExtraUtilities:nodeUpgrade", new NodeUpgradeTransformation());
        }
        if (ModBlocks.FILING_CABINET.isEnabled()) {
            ItemStackReplacementManager
                .addTransformationHandler("ExtraUtilities:filing", new FilingCabinetItemTransformation());
        }
    }

    private static void transformBlocks() {
        compressedBlocks();
        coloredBlocks();
        decoBlocks();
        generatorBlocks();
        enderQuarryUpgrades();

        simpleBlockMapping("ExtraUtilities:chestFull", ModBlocks.MARGINALLY_MAXIMISED_CHEST);
        simpleBlockMapping("ExtraUtilities:chestMini", ModBlocks.SIGNIFICANTLY_SHRUNK_CHEST);
        simpleBlockMapping("ExtraUtilities:enderCollector", ModBlocks.COLLECTOR);
        simpleBlockMapping("ExtraUtilities:decorativeBlock2", ModBlocks.DECORATIVE_GLASS);
        simpleBlockMapping("ExtraUtilities:sound_muffler", 0, ModBlocks.SOUND_MUFFLER, 0);
        simpleBlockMapping("ExtraUtilities:sound_muffler", 1, ModBlocks.RAIN_MUFFLER, 0);
        simpleBlockMapping("ExtraUtilities:trashcan", 0, ModBlocks.TRASH_CAN_ITEM, 0);
        simpleBlockMapping("ExtraUtilities:trashcan", 1, ModBlocks.TRASH_CAN_FLUID, 0);
        simpleBlockMapping("ExtraUtilities:trashcan", 2, ModBlocks.TRASH_CAN_ENERGY, 0);

        // Our conveyors have inverted meta for whatever reason
        simpleBlockMapping("ExtraUtilities:conveyor", 0, ModBlocks.CONVEYOR, 2);
        simpleBlockMapping("ExtraUtilities:conveyor", 1, ModBlocks.CONVEYOR, 3);
        simpleBlockMapping("ExtraUtilities:conveyor", 2, ModBlocks.CONVEYOR, 0);
        simpleBlockMapping("ExtraUtilities:conveyor", 3, ModBlocks.CONVEYOR, 1);

        simpleBlockMapping("ExtraUtilities:dark_portal", 0, ModBlocks.UNDERWORLD_PORTAL, 0);
        simpleBlockMapping("ExtraUtilities:dark_portal", 1, ModBlocks.UNDERWORLD_PORTAL, 0);
        simpleBlockMapping("ExtraUtilities:dark_portal", 2, ModBlocks.END_OF_TIME_PORTAL, 0);
        simpleBlockMapping("ExtraUtilities:dark_portal", 3, ModBlocks.END_OF_TIME_PORTAL, 0);
        simpleBlockMapping("ExtraUtilities:angelBlock", ModBlocks.HEAVENLY_BLOCK);
        simpleBlockMapping("ExtraUtilities:budoff", 3, ModBlocks.ADVANCED_BLOCK_UPDATE_DETECTOR, 0);
        simpleBlockMapping("ExtraUtilities:budoff", ModBlocks.BLOCK_UPDATE_DETECTOR);
        simpleBlockMapping("ExtraUtilities:curtains", ModBlocks.BLACKOUT_CURTAINS);
        simpleBlockMapping("ExtraUtilities:pureLove", ModBlocks.PURE_LOVE);
        simpleBlockMapping("ExtraUtilities:block_bedrockium", ModBlocks.BEDROCKIUM_BLOCK);
        simpleBlockMapping("ExtraUtilities:greenscreen", ModBlocks.LAPIS_AETHERIUS);
        simpleBlockMapping("ExtraUtilities:peaceful_table_top", ModBlocks.PACIFISTS_BENCH);
        simpleBlockMapping("ExtraUtilities:cursedearthside", 0, ModBlocks.CURSED_EARTH);
        simpleBlockMapping("ExtraUtilities:cursedearthside", 2, ModBlocks.BLESSED_EARTH);
        spikeMapping("ExtraUtilities:spike_base_wood", ModBlocks.SPIKE_WOOD);
        spikeMapping("ExtraUtilities:spike_base", ModBlocks.SPIKE_IRON);
        spikeMapping("ExtraUtilities:spike_base_gold", ModBlocks.SPIKE_GOLD);
        spikeMapping("ExtraUtilities:spike_base_diamond", ModBlocks.SPIKE_DIAMOND);
        simpleBlockMapping("ExtraUtilities:timer", ModBlocks.REDSTONE_CLOCK);
        simpleBlockMapping("ExtraUtilities:etherealglass", ModBlocks.ETHEREAL_GLASS);
        simpleBlockMapping("ExtraUtilities:enderThermicPump", ModBlocks.SMART_PUMP);
        simpleBlockMapping("ExtraUtilities:plant/ender_lilly", ModBlocks.ENDER_LOTUS, true);
        simpleBlockMapping("ExtraUtilities:magnumTorch", ModBlocks.GIGA_TORCH);
        simpleBlockMapping("ExtraUtilities:chandelier", ModBlocks.CHANDELIER);
        simpleBlockMapping("ExtraUtilities:trading_post", ModBlocks.TRADING_POST);
        simpleBlockMapping("ExtraUtilities:endMarker", ModBlocks.VOID_MARKER);
        simpleBlockMapping("ExtraUtilities:enderQuarry", ModBlocks.VOID_QUARRY);
        simpleBlockMapping("ExtraUtilities:filing", ModBlocks.FILING_CABINET);
        simpleBlockMapping("ExtraUtilities:extractor_base", 0, ModBlocks.TRANSFER_NODE, 0);
        simpleBlockMapping("ExtraUtilities:extractor_base", 6, ModBlocks.TRANSFER_NODE, 1);
        simpleBlockMapping("ExtraUtilities:extractor_base", 12, ModBlocks.TRANSFER_NODE_ENERGY, 0);
        simpleBlockMapping("ExtraUtilities:extractor_base", 13, ModBlocks.TRANSFER_NODE_ENERGY, 1);
        simpleBlockMapping("ExtraUtilities:extractor_base_remote", 0, ModBlocks.RETRIEVAL_NODE, 0);
        simpleBlockMapping("ExtraUtilities:extractor_base_remote", 6, ModBlocks.RETRIEVAL_NODE, 1);
        simpleBlockMapping("ExtraUtilities:pipes", 0, ModBlocks.TRANSFER_PIPE, 0);
        simpleBlockMapping("ExtraUtilities:pipes", 8, ModBlocks.TRANSFER_PIPE, 3);
        simpleBlockMapping("ExtraUtilities:pipes", 9, ModBlocks.TRANSFER_PIPE, 2);
        simpleBlockMapping("ExtraUtilities:pipes", 10, ModBlocks.TRANSFER_PIPE, 5);
        simpleBlockMapping("ExtraUtilities:pipes", 11, ModBlocks.TRANSFER_PIPE, 7);
        simpleBlockMapping("ExtraUtilities:pipes", 12, ModBlocks.TRANSFER_PIPE, 1);
        simpleBlockMapping("ExtraUtilities:pipes", 13, ModBlocks.TRANSFER_PIPE, 4);
        simpleBlockMapping("ExtraUtilities:pipes", 14, ModBlocks.TRANSFER_PIPE, 8);
        simpleBlockMapping("ExtraUtilities:pipes.1", 0, ModBlocks.TRANSFER_PIPE, 6);
    }

    private static void transformTileEntities() {
        if (ModBlocks.MARGINALLY_MAXIMISED_CHEST.isEnabled()) {
            TileEntityReplacementManager.tileEntityTransformer("TileFullChest", FullChestTransformation::transform);
        }
        if (ModBlocks.SIGNIFICANTLY_SHRUNK_CHEST.isEnabled()) {
            TileEntityReplacementManager.tileEntityTransformer("TileMiniChest", MiniChestTransformation::transform);
        }
        if (ModBlocks.COLLECTOR.isEnabled()) {
            TileEntityReplacementManager
                .tileEntityTransformer("TileEnderCollector", CollectorTransformation::transform);
        }
        if (ModBlocks.DRUM.isEnabled() && ModBlocks.BEDROCKIUM_DRUM.isEnabled()) {
            TileEntityReplacementManager.tileEntityTransformer("drum", DrumTransformation::transform);
        }
        if (ModBlocks.ENDER_LOCUS.isEnabled()) {
            TileEntityReplacementManager.tileEntityTransformer("TileEnderConstructor", QEDTransformation::transform);
        }
        if (ModBlocks.VOID_QUARRY.isEnabled()) {
            TileEntityReplacementManager.tileEntityTransformer("enderQuarry", EnderQuarryTransform::transform);
        }

        SpikeTransformation.registerIDResolvers();
        TileEntityReplacementManager.tileEntityTransformer("TileEntityEnchantedSpike", SpikeTransformation::transform);
        GeneratorTransformation.postLoad();

        if (ModBlocks.FILING_CABINET.isEnabled()) {
            TileEntityReplacementManager
                .tileEntityTransformer("TileEntityFilingCabinet", FilingCabinetTransformation::transform);
        }
        if (ModBlocks.TRANSFER_NODE.isEnabled()) {
            TileEntityReplacementManager
                .tileEntityTransformer("TileEntityTransferNodeInventory", TransferNodeTransformation::transform);
            TileEntityReplacementManager
                .tileEntityTransformer("TileEntityTransferNodeLiquid", TransferNodeTransformation::transform);
        }
        if (ModBlocks.TRANSFER_NODE_ENERGY.isEnabled()) {
            TileEntityReplacementManager
                .tileEntityTransformer("TileEntityTransferNodeEnergy", TransferNodeTransformation::transform);
        }
        if (ModBlocks.RETRIEVAL_NODE.isEnabled()) {
            TileEntityReplacementManager
                .tileEntityTransformer("TileEntityRetrievalNodeInventory", RetrievalNodeTransformation::transform);
            TileEntityReplacementManager
                .tileEntityTransformer("TileEntityRetrievalNodeLiquid", RetrievalNodeTransformation::transform);
        }
        if (ModBlocks.TRANSFER_PIPE.isEnabled()) {
            TileEntityReplacementManager
                .tileEntityTransformer("TileEntityFilterPipe", FilterPipeTransformation::transform);
        }
    }

    private static void enderQuarryUpgrades() {
        // We don't have an equivalent of the "base" upgrade
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 0, ModBlocks.DECORATIVE_BLOCKS, 2);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 1, ModBlocks.VOID_QUARRY_UPGRADE, 0);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 2, ModBlocks.VOID_QUARRY_UPGRADE, 1);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 3, ModBlocks.VOID_QUARRY_UPGRADE, 6);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 4, ModBlocks.VOID_QUARRY_UPGRADE, 7);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 5, ModBlocks.VOID_QUARRY_UPGRADE, 8);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 6, ModBlocks.VOID_QUARRY_UPGRADE, 3);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 7, ModBlocks.VOID_QUARRY_UPGRADE, 4);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 8, ModBlocks.VOID_QUARRY_UPGRADE, 5);
        simpleBlockMapping("ExtraUtilities:enderQuarryUpgrade", 9, ModBlocks.VOID_QUARRY_UPGRADE, 2);
    }

    private static void compressedBlocks() {
        for (int i = 0; i < 8; i++) {
            simpleBlockMapping("ExtraUtilities:cobblestone_compressed", i, ModBlocks.COMPRESSED_COBBLESTONE, i);
        }
        for (int i = 8; i < 12; i++) {
            simpleBlockMapping("ExtraUtilities:cobblestone_compressed", i, ModBlocks.COMPRESSED_DIRT, i - 8);
        }
        for (int i = 12; i < 14; i++) {
            simpleBlockMapping("ExtraUtilities:cobblestone_compressed", i, ModBlocks.COMPRESSED_GRAVEL, i - 12);
        }
        for (int i = 14; i < 16; i++) {
            simpleBlockMapping("ExtraUtilities:cobblestone_compressed", i, ModBlocks.COMPRESSED_SAND, i - 14);
        }
    }

    private static void decoBlocks() {
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 0, ModBlocks.DECORATIVE_BLOCKS, 7);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 1, ModBlocks.DECORATIVE_BLOCKS, 5);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 2, ModBlocks.DECORATIVE_BLOCKS, 2);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 3, ModBlocks.DECORATIVE_BLOCKS, 4);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 4, ModBlocks.DECORATIVE_BLOCKS, 8);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 5, ModBlocks.INVERTED_BLOCK, 0);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 6, ModBlocks.DECORATIVE_BLOCKS, 6);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 7, ModBlocks.DECORATIVE_BLOCKS, 9);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 8, ModBlocks.MAGIC_WOOD, 0);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 9, ModBlocks.DECORATIVE_BLOCKS, 3);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 10, ModBlocks.DECORATIVE_BLOCKS, 10);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 11, ModBlocks.ENDSPARK, 0);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 12, ModBlocks.DECORATIVE_BLOCKS, 0);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 13, ModBlocks.DECORATIVE_BLOCKS, 1);
        simpleBlockMapping("ExtraUtilities:decorativeBlock1", 14, ModBlocks.DECORATIVE_BLOCKS, 11);
    }

    private static void coloredBlocks() {
        coloredBlockMapping("ExtraUtilities:colorStoneBrick", ModBlocks.COLORED_STONE_BRICKS);
        coloredBlockMapping("ExtraUtilities:colorWoodPlanks", ModBlocks.COLORED_WOOD_PLANKS);
        coloredBlockMapping("ExtraUtilities:color_lightgem", ModBlocks.COLORED_GLOWSTONE);
        coloredBlockMapping("ExtraUtilities:color_stone", ModBlocks.COLORED_STONE);
        coloredBlockMapping("ExtraUtilities:color_quartzBlock", ModBlocks.COLORED_QUARTZ_BLOCK);
        coloredBlockMapping("ExtraUtilities:color_hellsand", ModBlocks.COLORED_SOUL_SAND);
        coloredBlockMapping("ExtraUtilities:color_redstoneLight", ModBlocks.COLORED_REDSTONE_LAMP);
        coloredBlockMapping("ExtraUtilities:color_brick", ModBlocks.COLORED_BRICKS);
        coloredBlockMapping("ExtraUtilities:color_stonebrick", ModBlocks.COLORED_COBBLESTONE);
        coloredBlockMapping("ExtraUtilities:color_blockLapis", ModBlocks.COLORED_LAPIS_BLOCK);
        coloredBlockMapping("ExtraUtilities:color_obsidian", ModBlocks.COLORED_OBSIDIAN);
        coloredBlockMapping("ExtraUtilities:color_blockRedstone", ModBlocks.COLORED_REDSTONE_BLOCK);
        coloredBlockMapping("ExtraUtilities:color_blockCoal", ModBlocks.COLORED_COAL_BLOCK);
    }

    private static void generatorBlocks() {
        simpleBlockMapping("ExtraUtilities:generator", 0, ModBlocks.LOW_TEMPERATURE_FURNACE_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 1, ModBlocks.FURNACE_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 2, ModBlocks.LAVA_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 3, ModBlocks.ENDER_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 4, ModBlocks.REDSTONE_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 5, ModBlocks.FOOD_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 6, ModBlocks.POTION_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 7, ModBlocks.SOLAR_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 8, ModBlocks.TNT_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 9, ModBlocks.PINK_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 10, ModBlocks.HIGH_TEMPERATURE_FURNACE_GENERATOR, 0);
        simpleBlockMapping("ExtraUtilities:generator", 11, ModBlocks.NETHER_STAR_GENERATOR, 0);

        simpleBlockMapping("ExtraUtilities:generator.8", 0, ModBlocks.LOW_TEMPERATURE_FURNACE_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 1, ModBlocks.FURNACE_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 2, ModBlocks.LAVA_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 3, ModBlocks.ENDER_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 4, ModBlocks.REDSTONE_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 5, ModBlocks.FOOD_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 6, ModBlocks.POTION_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 7, ModBlocks.SOLAR_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 8, ModBlocks.TNT_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 9, ModBlocks.PINK_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 10, ModBlocks.HIGH_TEMPERATURE_FURNACE_SUBSTATION, 0);
        simpleBlockMapping("ExtraUtilities:generator.8", 11, ModBlocks.NETHER_STAR_SUBSTATION, 0);

        simpleBlockMapping("ExtraUtilities:generator.64", 0, ModBlocks.LOW_TEMPERATURE_FURNACE_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 1, ModBlocks.FURNACE_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 2, ModBlocks.LAVA_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 3, ModBlocks.ENDER_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 4, ModBlocks.REDSTONE_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 5, ModBlocks.FOOD_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 6, ModBlocks.POTION_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 7, ModBlocks.SOLAR_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 8, ModBlocks.TNT_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 9, ModBlocks.PINK_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 10, ModBlocks.HIGH_TEMPERATURE_FURNACE_POWERPLANT, 0);
        simpleBlockMapping("ExtraUtilities:generator.64", 11, ModBlocks.NETHER_STAR_POWERPLANT, 0);
    }

    private static void transformFluids() {
        if (Mods.Tinkers.isLoaded() && OtherConfig.enableTinkersIntegration) {
            FluidStackReplacementManager.addSimpleReplacement("molten.bedrockiumingots", "bedrockium_uie.molten");
            FluidStackReplacementManager.addSimpleReplacement("molten.unstableingots", "inverted.molten");
        }
    }

    private static void ignoreMissingMappings() {
        // Items
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:angelRing");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:bedrockiumIngot");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:builderswand");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:creativebuilderswand");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:defoliageAxe");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:destructionpickaxe");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:divisionSigil");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:erosionShovel");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:ethericsword");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:glove");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:golden_bag");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:golden_lasso");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:heatingElement");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:lawSword");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:scanner");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:shears");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:sonar_goggles");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:temporalHoe");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:unstableingot");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:watering_can");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:microblocks");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:paintbrush");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:nodeUpgrade");
        ItemStackReplacementManager.ignoreMissingMapping("ExtraUtilities:mini-soul");

        // Blocks
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:angelBlock");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:block_bedrockium");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:budoff");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:chandelier");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:chestFull");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:chestMini");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:cobblestone_compressed");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:colorStoneBrick");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:colorWoodPlanks");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_blockCoal");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_blockLapis");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_blockRedstone");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_brick");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_hellsand");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_lightgem");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_obsidian");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_quartzBlock");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_redstoneLight");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_stone");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:color_stonebrick");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:conveyor");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:cursedearthside");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:curtains");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:dark_portal");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:decorativeBlock1");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:decorativeBlock2");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:drum");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:enderCollector");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:enderThermicPump");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:etherealglass");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:filing");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:generator");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:generator.8");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:generator.64");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:greenscreen");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:magnumTorch");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:peaceful_table_top");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:plant/ender_lilly");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:pureLove");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:sound_muffler");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:spike_base");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:spike_base_diamond");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:spike_base_gold");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:spike_base_wood");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:timer");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:trading_post");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:trashcan");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:endConstructor");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:enderQuarry");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:endMarker");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:enderQuarryUpgrade");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:extractor_base");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:extractor_base_remote");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:pipes");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:pipes.1");
        BlockReplacementManager.ignoreMissingMapping("ExtraUtilities:datablock");
    }

    private static void simpleItemMapping(String oldId, ModItems target) {
        if (!target.isEnabled()) return;
        ItemStackReplacementManager.addSimpleReplacement(oldId, target.get(), true);
    }

    private static void simpleItemMapping(String oldId, int oldMeta, ModItems target, int newMeta) {
        if (!target.isEnabled()) return;
        ItemStackReplacementManager.addSimpleReplacement(oldId, oldMeta, target.get(), newMeta, true);
    }

    private static void simpleBlockItemMapping(String oldId, int oldMeta, ModBlocks target, int newMeta) {
        if (!target.isEnabled()) return;
        ItemStackReplacementManager.addSimpleReplacement(oldId, oldMeta, target.getItem(), newMeta);
    }

    private static void simpleBlockMapping(String oldId, ModBlocks target) {
        if (!target.isEnabled()) return;
        BlockReplacementManager.addSimpleReplacement(oldId, target.get());
    }

    private static void simpleBlockMapping(String oldId, ModBlocks target, boolean flag) {
        if (!target.isEnabled()) return;
        BlockReplacementManager.addSimpleReplacement(oldId, target.get(), flag);
    }

    private static void simpleBlockMapping(String oldId, ModBlocks target, int newMeta) {
        if (!target.isEnabled()) return;
        BlockReplacementManager.addSimpleReplacement(oldId, target.get(), newMeta);
    }

    private static void simpleBlockMapping(String oldId, int oldMeta, ModBlocks target) {
        if (!target.isEnabled()) return;
        BlockReplacementManager.addSimpleReplacement(oldId, oldMeta, target.get());
    }

    private static void simpleBlockMapping(String oldId, int oldMeta, ModBlocks target, int newMeta) {
        if (!target.isEnabled()) return;
        BlockReplacementManager.addSimpleReplacement(oldId, oldMeta, target.get(), newMeta);
    }

    private static void spikeMapping(String oldId, ModBlocks target) {
        if (!target.isEnabled()) return;
        // This mapping is for the itemstack
        simpleBlockMapping(oldId, target, 0);
        for (int oldMeta = 0; oldMeta < 16; oldMeta++) {
            BlockReplacementManager
                .addSimpleReplacement(oldId, oldMeta, target.get(), SpikeTransformation.convertMeta(oldMeta), true);
        }
    }

    private static void coloredBlockMapping(String oldId, ModBlocks target) {
        if (!target.isEnabled()) return;
        BlockReplacementManager.addTransformationHandler(oldId, new ColoredBlocksTransformation(target.get()));
    }
}

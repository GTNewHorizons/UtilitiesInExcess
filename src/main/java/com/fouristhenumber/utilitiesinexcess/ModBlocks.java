package com.fouristhenumber.utilitiesinexcess;

import com.fouristhenumber.utilitiesinexcess.compat.Mods;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.fouristhenumber.utilitiesinexcess.common.IUIERegistered;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockAdvancedUpdateDetector;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockBedrockium;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockBlackoutCurtains;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockChandelier;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockCollector;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockColored;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockCompressed;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockConvergenceCrystal;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockConveyor;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockCursedEarth;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockDecorative;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockDecorativeGlass;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockDrum;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockEnderLocus;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockEnderLotus;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockEndspark;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockEtherealGlass;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockFilingCabinet;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockGigaTorch;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockHeavenly;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockInverted;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockLapisAetherius;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockLapisAetheriusDyable;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockMagicWood;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockMarginallyMaximisedChest;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockPacifistsBench;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockPortalEndOfTime;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockPortalUnderWorld;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockPureLove;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockRadicallyReducedChest;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockRainMuffler;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockRedstoneClock;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSignificantlyShrunkChest;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSmartPump;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSoundMuffler;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSpike;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockTradingPost;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockTrashCanEnergy;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockTrashCanFluid;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockTrashCanItem;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockTrueGreenscreen;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockUpdateDetector;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockEnderGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockFoodGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockFurnaceGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockHighTemperatureFurnaceGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockLavaGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockLowTemperatureFurnaceGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockNetherStarGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockPinkGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockPotionGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockRedstoneGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockSolarGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.generators.BlockTNTGenerator;
import com.fouristhenumber.utilitiesinexcess.common.blocks.transfer.BlockPipe;
import com.fouristhenumber.utilitiesinexcess.common.blocks.transfer.BlockRetrievalNode;
import com.fouristhenumber.utilitiesinexcess.common.blocks.transfer.BlockTransferNode;
import com.fouristhenumber.utilitiesinexcess.common.blocks.transfer.BlockTransferNodeEnergy;
import com.fouristhenumber.utilitiesinexcess.common.blocks.voidquarry.BlockVoidMarker;
import com.fouristhenumber.utilitiesinexcess.common.blocks.voidquarry.BlockVoidQuarry;
import com.fouristhenumber.utilitiesinexcess.common.blocks.voidquarry.BlockVoidQuarryUpgrade;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemBlockRotatable;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemEnergyNode;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemPipe;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemRetrievalNode;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemTransferNode;
import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;
import com.fouristhenumber.utilitiesinexcess.config.blocks.CursedEarthConfig;
import com.fouristhenumber.utilitiesinexcess.config.blocks.EnderLotusConfig;
import com.fouristhenumber.utilitiesinexcess.config.blocks.GeneratorConfig;
import com.fouristhenumber.utilitiesinexcess.config.blocks.VoidQuarryConfig;
import com.fouristhenumber.utilitiesinexcess.config.dimensions.EndOfTimeConfig;
import com.fouristhenumber.utilitiesinexcess.config.dimensions.UnderWorldConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.InversionConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.ItemConfig;
import com.fouristhenumber.utilitiesinexcess.config.transfer.TransferConfig;

import cpw.mods.fml.common.registry.GameRegistry;

// Credit to Et Futurum (Requiem)
public enum ModBlocks {
    // spotless:off

    // make sure to leave a trailing comma
    HEAVENLY_BLOCK(BlockConfig.enableHeavenlyBlock, new BlockHeavenly(), BlockHeavenly.ItemBlockHeavenly.class, "heavenly_block"),
    COMPRESSED_COBBLESTONE(BlockConfig.enableCompressedCobblestone, new BlockCompressed(Blocks.cobblestone, "compressed_cobblestone"), BlockCompressed.ItemCompressedBlock.class, "compressed_cobblestone"),
    COMPRESSED_DIRT(BlockConfig.enableCompressedDirt, new BlockCompressed(Blocks.dirt, "compressed_dirt"), BlockCompressed.ItemCompressedBlock.class, "compressed_dirt"),
    COMPRESSED_SAND(BlockConfig.enableCompressedSand, new BlockCompressed(Blocks.sand, "compressed_sand"), BlockCompressed.ItemCompressedBlock.class, "compressed_sand"),
    COMPRESSED_GRAVEL(BlockConfig.enableCompressedGravel, new BlockCompressed(Blocks.gravel, "compressed_gravel"), BlockCompressed.ItemCompressedBlock.class, "compressed_gravel"),
    COLORED_WOOD_PLANKS(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.planks), BlockColored.ItemBlockColored.class, "colored_planks"),
    COLORED_GLOWSTONE(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.glowstone).setLightLevel(1f), BlockColored.ItemBlockColored.class, "colored_glowstone"),
    COLORED_STONE(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.stone), BlockColored.ItemBlockColored.class, "colored_stone"),
    COLORED_COBBLESTONE(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.cobblestone), BlockColored.ItemBlockColored.class, "colored_cobblestone"),
    COLORED_QUARTZ_BLOCK(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.quartz_block, 1f), BlockColored.ItemBlockColored.class, "colored_quartz_block"),
    COLORED_SOUL_SAND(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.soul_sand), BlockColored.ItemBlockColored.class, "colored_soul_sand"),
    COLORED_REDSTONE_LAMP(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.redstone_lamp).setLightLevel(1f), BlockColored.ItemBlockColored.class, "colored_redstone_lamp"),
    COLORED_BRICKS(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.brick_block), BlockColored.ItemBlockColored.class, "colored_bricks"),
    COLORED_STONE_BRICKS(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.stonebrick), BlockColored.ItemBlockColored.class, "colored_stone_bricks"),
    COLORED_LAPIS_BLOCK(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.lapis_block), BlockColored.ItemBlockColored.class, "colored_lapis_block"),
    COLORED_OBSIDIAN(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.obsidian), BlockColored.ItemBlockColored.class, "colored_obsidian"),
    COLORED_REDSTONE_BLOCK(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.redstone_block, 2f), BlockColored.ItemBlockColored.class, "colored_redstone_block"),
    COLORED_COAL_BLOCK(BlockConfig.coloredBlocks.enableColoredBlocks, new BlockColored(Blocks.coal_block, 2), BlockColored.ItemBlockColored.class, "colored_coal_block"),
    REDSTONE_CLOCK(BlockConfig.enableRedstoneClock, new BlockRedstoneClock(), "redstone_clock"),
    ETHEREAL_GLASS(BlockConfig.enableEtherealGlass, new BlockEtherealGlass(), BlockEtherealGlass.ItemBlockEtherealGlass.class, "ethereal_glass"),
    TRASH_CAN_ITEM(BlockConfig.enableTrashCanItem, new BlockTrashCanItem(), "trash_can_item"),
    TRASH_CAN_FLUID(BlockConfig.enableTrashCanFluid, new BlockTrashCanFluid(), "trash_can_fluid"),
    TRASH_CAN_ENERGY(BlockConfig.enableTrashCanEnergy, new BlockTrashCanEnergy(), "trash_can_energy"),
    DRUM(BlockConfig.enableDrum, new BlockDrum(256_000, "drum"), BlockDrum.ItemBlockDrum.class, "drum"),
    BEDROCKIUM_DRUM(BlockConfig.enableDrum, new BlockDrum(65_536_000, "bedrockium_drum"), BlockDrum.ItemBlockDrum.class, "bedrockium_drum"),
    SOUND_MUFFLER(BlockConfig.mufflers.enableSoundMuffler, new BlockSoundMuffler(), BlockSoundMuffler.ItemBlockSoundMuffler.class, "sound_muffler"),
    RAIN_MUFFLER(BlockConfig.mufflers.enableRainMuffler, new BlockRainMuffler(), BlockRainMuffler.ItemBlockRainMuffler.class, "rain_muffler"),
    MAGIC_WOOD(BlockConfig.enableMagicWood, new BlockMagicWood(), "magic_wood"),
    ENDSPARK(BlockConfig.enableEndspark, new BlockEndspark(), "endspark"),
    PURE_LOVE(BlockConfig.pureLove.enablePureLove, new BlockPureLove(), BlockPureLove.ItemBlockPureLove.class, "pure_love"),
    MARGINALLY_MAXIMISED_CHEST(BlockConfig.enableMarginallyMaximisedChest, new BlockMarginallyMaximisedChest(), "marginally_maximised_chest"),
    SIGNIFICANTLY_SHRUNK_CHEST(BlockConfig.enableSignificantlyShrunkChest, new BlockSignificantlyShrunkChest(), "significantly_shrunk_chest"),
    RADICALLY_REDUCED_CHEST(BlockConfig.enableRadicallyReducedChest, new BlockRadicallyReducedChest(), "radically_reduced_chest"),
    CURSED_EARTH(CursedEarthConfig.INSTANCE.enableCursedEarth, new BlockCursedEarth(false), BlockCursedEarth.ItemBlockCursedEarth.class, "cursed_earth"),
    BLESSED_EARTH(CursedEarthConfig.INSTANCE.enableBlessedEarth, new BlockCursedEarth(true), BlockCursedEarth.ItemBlockCursedEarth.class, "blessed_earth"),
    LAPIS_AETHERIUS(BlockConfig.enableLapisAetherius, new BlockLapisAetherius(), BlockLapisAetherius.ItemLapisAetherius.class, "lapis_aetherius"),
    LAPIS_AETHERIUS_DYEABLE(BlockConfig.enableLapisAetherius && Mods.EndlessIDs.isLoaded(), new BlockLapisAetheriusDyable(), BlockLapisAetheriusDyable.ItemLapisAetherius.class, "lapis_aetherius_dyeable"),
    BEDROCKIUM_BLOCK(ItemConfig.enableBedrockium, new BlockBedrockium(), BlockBedrockium.ItemBlockBedrockium.class, "bedrockium_block"),
    INVERTED_BLOCK(InversionConfig.INSTANCE.enableInvertedIngot, new BlockInverted(), "inverted_block"),
    LOW_TEMPERATURE_FURNACE_GENERATOR(GeneratorConfig.enableLowTemperatureFurnaceGenerator, new BlockLowTemperatureFurnaceGenerator("low_temperature_furnace_generator", 1), "low_temperature_furnace_generator"),
    LOW_TEMPERATURE_FURNACE_SUBSTATION(GeneratorConfig.enableLowTemperatureFurnaceGenerator, new BlockLowTemperatureFurnaceGenerator("low_temperature_furnace_substation", 8), "low_temperature_furnace_substation"),
    LOW_TEMPERATURE_FURNACE_POWERPLANT(GeneratorConfig.enableLowTemperatureFurnaceGenerator, new BlockLowTemperatureFurnaceGenerator("low_temperature_furnace_powerplant", 64), "low_temperature_furnace_powerplant"),
    FURNACE_GENERATOR(GeneratorConfig.enableFurnaceGenerator, new BlockFurnaceGenerator("furnace_generator", 1), "furnace_generator"),
    FURNACE_SUBSTATION(GeneratorConfig.enableFurnaceGenerator, new BlockFurnaceGenerator("furnace_substation", 8), "furnace_substation"),
    FURNACE_POWERPLANT(GeneratorConfig.enableFurnaceGenerator, new BlockFurnaceGenerator("furnace_powerplant", 64), "furnace_powerplant"),
    HIGH_TEMPERATURE_FURNACE_GENERATOR(GeneratorConfig.enableHighTemperatureFurnaceGenerator, new BlockHighTemperatureFurnaceGenerator("high_temperature_furnace_generator", 1), "high_temperature_furnace_generator"),
    HIGH_TEMPERATURE_FURNACE_SUBSTATION(GeneratorConfig.enableHighTemperatureFurnaceGenerator, new BlockHighTemperatureFurnaceGenerator("high_temperature_furnace_substation", 8), "high_temperature_furnace_substation"),
    HIGH_TEMPERATURE_FURNACE_POWERPLANT(GeneratorConfig.enableHighTemperatureFurnaceGenerator, new BlockHighTemperatureFurnaceGenerator("high_temperature_furnace_powerplant", 64), "high_temperature_furnace_powerplant"),
    LAVA_GENERATOR(GeneratorConfig.enableLavaGenerator, new BlockLavaGenerator("lava_generator", 1), "lava_generator"),
    LAVA_SUBSTATION(GeneratorConfig.enableLavaGenerator, new BlockLavaGenerator("lava_substation", 8), "lava_substation"),
    LAVA_POWERPLANT(GeneratorConfig.enableLavaGenerator, new BlockLavaGenerator("lava_powerplant", 64), "lava_powerplant"),
    ENDER_GENERATOR(GeneratorConfig.enableEnderGenerator, new BlockEnderGenerator("ender_generator", 1), "ender_generator"),
    ENDER_SUBSTATION(GeneratorConfig.enableEnderGenerator, new BlockEnderGenerator("ender_substation", 8), "ender_substation"),
    ENDER_POWERPLANT(GeneratorConfig.enableEnderGenerator, new BlockEnderGenerator("ender_powerplant", 64), "ender_powerplant"),
    REDSTONE_GENERATOR(GeneratorConfig.enableRedstoneGenerator, new BlockRedstoneGenerator("redstone_generator", 1), "redstone_generator"),
    REDSTONE_SUBSTATION(GeneratorConfig.enableRedstoneGenerator, new BlockRedstoneGenerator("redstone_substation", 8), "redstone_substation"),
    REDSTONE_POWERPLANT(GeneratorConfig.enableRedstoneGenerator, new BlockRedstoneGenerator("redstone_powerplant", 64), "redstone_powerplant"),
    FOOD_GENERATOR(GeneratorConfig.enableFoodGenerator, new BlockFoodGenerator("food_generator", 1), "food_generator"),
    FOOD_SUBSTATION(GeneratorConfig.enableFoodGenerator, new BlockFoodGenerator("food_substation", 8), "food_substation"),
    FOOD_POWERPLANT(GeneratorConfig.enableFoodGenerator, new BlockFoodGenerator("food_powerplant", 64), "food_powerplant"),
    POTION_GENERATOR(GeneratorConfig.enablePotionGenerator, new BlockPotionGenerator("potion_generator", 1), "potion_generator"),
    POTION_SUBSTATION(GeneratorConfig.enablePotionGenerator, new BlockPotionGenerator("potion_substation", 8), "potion_substation"),
    POTION_POWERPLANT(GeneratorConfig.enablePotionGenerator, new BlockPotionGenerator("potion_powerplant", 64), "potion_powerplant"),
    SOLAR_GENERATOR(GeneratorConfig.enableSolarGenerator, new BlockSolarGenerator("solar_generator", 1), "solar_generator"),
    SOLAR_SUBSTATION(GeneratorConfig.enableSolarGenerator, new BlockSolarGenerator("solar_substation", 8), "solar_substation"),
    SOLAR_POWERPLANT(GeneratorConfig.enableSolarGenerator, new BlockSolarGenerator("solar_powerplant", 64), "solar_powerplant"),
    TNT_GENERATOR(GeneratorConfig.enableTNTGenerator, new BlockTNTGenerator("tnt_generator", 1), "tnt_generator"),
    TNT_SUBSTATION(GeneratorConfig.enableTNTGenerator, new BlockTNTGenerator("tnt_substation", 8), "tnt_substation"),
    TNT_POWERPLANT(GeneratorConfig.enableTNTGenerator, new BlockTNTGenerator("tnt_powerplant", 64), "tnt_powerplant"),
    PINK_GENERATOR(GeneratorConfig.enablePinkGenerator, new BlockPinkGenerator("pink_generator", 1), "pink_generator"),
    PINK_SUBSTATION(GeneratorConfig.enablePinkGenerator, new BlockPinkGenerator("pink_substation", 8), "pink_substation"),
    PINK_POWERPLANT(GeneratorConfig.enablePinkGenerator, new BlockPinkGenerator("pink_powerplant", 64), "pink_powerplant"),
    NETHER_STAR_GENERATOR(GeneratorConfig.enableNetherStarGenerator, new BlockNetherStarGenerator("nether_star_generator", 1), "nether_star_generator"),
    NETHER_STAR_SUBSTATION(GeneratorConfig.enableNetherStarGenerator, new BlockNetherStarGenerator("nether_star_substation", 8), "nether_star_substation"),
    NETHER_STAR_POWERPLANT(GeneratorConfig.enableNetherStarGenerator, new BlockNetherStarGenerator("nether_star_powerplant", 64), "nether_star_powerplant"),
    BLOCK_UPDATE_DETECTOR(BlockConfig.enableBlockUpdateDetector, new BlockUpdateDetector(), "block_update_detector"),
    ADVANCED_BLOCK_UPDATE_DETECTOR(BlockConfig.enableBlockUpdateDetector, new BlockAdvancedUpdateDetector(), "advanced_block_update_detector"),
    ENDER_LOTUS(EnderLotusConfig.INSTANCE.enableEnderLotus, new BlockEnderLotus(), null, "ender_lotus"),
    BLACKOUT_CURTAINS(BlockConfig.enableBlackoutCurtains, new BlockBlackoutCurtains(), "blackout_curtains"),
    CONVEYOR(BlockConfig.enableConveyor, new BlockConveyor(), ItemBlockRotatable.class, "conveyor"),
    SPIKE_WOOD(BlockConfig.spikes.enableWoodenSpike, new BlockSpike(BlockSpike.SpikeType.WOOD, "wood_spike"), BlockSpike.ItemSpike.class, "wood_spike"),
    SPIKE_IRON(BlockConfig.spikes.enableIronSpike, new BlockSpike(BlockSpike.SpikeType.IRON, "iron_spike"), BlockSpike.ItemSpike.class, "iron_spike"),
    SPIKE_GOLD(BlockConfig.spikes.enableGoldSpike, new BlockSpike(BlockSpike.SpikeType.GOLD, "gold_spike"), BlockSpike.ItemSpike.class, "gold_spike"),
    SPIKE_DIAMOND(BlockConfig.spikes.enableDiamondSpike, new BlockSpike(BlockSpike.SpikeType.DIAMOND, "diamond_spike"), BlockSpike.ItemSpike.class, "diamond_spike"),
    UNDERWORLD_PORTAL(BlockConfig.enableUnderWorldPortal && UnderWorldConfig.INSTANCE.enableUnderWorld, new BlockPortalUnderWorld(), "underworld_portal"),
    END_OF_TIME_PORTAL(BlockConfig.enableEndOfTimePortal && EndOfTimeConfig.INSTANCE.enableEndOfTime, new BlockPortalEndOfTime(), BlockPortalEndOfTime.ItemBlockPortalEndOfTime.class, "temporal_gate"),
    ENDER_LOCUS(BlockConfig.enableEnderLocus, new BlockEnderLocus(), "ender_locus"),
    CONVERGENCE_CRYSTAL(BlockConfig.enableEnderLocus, new BlockConvergenceCrystal(), "convergence_crystal"),
    DECORATIVE_GLASS(BlockConfig.enableDecorativeGlass, new BlockDecorativeGlass(), BlockDecorativeGlass.ItemBlockDecorativeGlass.class, "decorative_glass"),
    PACIFISTS_BENCH(BlockConfig.pacifistsBench.enablePacifistsBench, new BlockPacifistsBench(), ItemBlockRotatable.class, "pacifists_bench"),
    SMART_PUMP(BlockConfig.smartPump.enableSmartPump, new BlockSmartPump(), "smart_pump"),
    TRADING_POST(BlockConfig.enableTradingPost, new BlockTradingPost(), "trading_post"),
    DECORATIVE_BLOCKS(BlockConfig.enableDecorativeBlocks, new BlockDecorative(), BlockDecorative.ItemBlockDecorative.class, "decorative_block"),
    TRANSFER_PIPE(TransferConfig.INSTANCE.EnableTransferSystem, new BlockPipe(), ItemPipe.class, "transfer_pipe"),
    TRANSFER_NODE(TransferConfig.INSTANCE.EnableTransferSystem, new BlockTransferNode(), ItemTransferNode.class, "transfer_node"),
    TRANSFER_NODE_ENERGY(TransferConfig.INSTANCE.EnableTransferSystem, new BlockTransferNodeEnergy(), ItemEnergyNode.class, "transfer_node_energy"),
    RETRIEVAL_NODE(TransferConfig.INSTANCE.EnableTransferSystem, new BlockRetrievalNode(), ItemRetrievalNode.class, "retrieval_node"),
    CHANDELIER(BlockConfig.chandelier.enableChandelier, new BlockChandelier(), BlockChandelier.ItemBlockChandelier.class, "chandelier"),
    GIGA_TORCH(BlockConfig.gigaTorch.enableGigaTorch, new BlockGigaTorch(), BlockGigaTorch.ItemBlockGigaTorch.class, "giga_torch"),
    COLLECTOR(BlockConfig.enableCollector, new BlockCollector(), "collector"),
    VOID_QUARRY(VoidQuarryConfig.INSTANCE.enableVoidQuarry, new BlockVoidQuarry(), "void_quarry"),
    VOID_MARKER(VoidQuarryConfig.INSTANCE.enableVoidQuarry, new BlockVoidMarker(), "void_marker"),
    VOID_QUARRY_UPGRADE(VoidQuarryConfig.INSTANCE.enableVoidQuarry, new BlockVoidQuarryUpgrade(), BlockVoidQuarryUpgrade.ItemVoidQuarryUpgrade.class, "void_quarry_upgrade"),
    TRUE_GREENSCREEN(BlockConfig.enableTrueGreenscreen, new BlockTrueGreenscreen(), BlockTrueGreenscreen.ItemBlockTrueGreenscreen.class, "true_greenscreen"),
    FILING_CABINET(BlockConfig.filingCabinets.enableFilingCabinets,new BlockFilingCabinet() , BlockFilingCabinet.ItemBlockFilingCabinet.class,"filing_cabinet"),
    ; // leave trailing semicolon
    // spotless:on

    public static final ModBlocks[] VALUES = values();

    public static void init() {
        for (ModBlocks block : VALUES) {
            if (block.isEnabled()) {
                block.theBlock.setCreativeTab(UtilitiesInExcess.uieTab);

                if (block.getItemBlock() != null || !block.getHasItemBlock()) {
                    GameRegistry.registerBlock(block.get(), block.getItemBlock(), block.name);
                    // This part is used if the getItemBlock() is not ItemBlock.class, so we register a custom ItemBlock
                    // class as the ItemBlock
                    // It is also used if the getItemBlock() == null and getHasItemBlock() is false, meaning we WANT to
                    // register it as null, making the block have no inventory item.
                } else {
                    GameRegistry.registerBlock(block.get(), block.name);
                    // Used if getItemBlock() == null but getHasItemBlock() is true, registering it with a default
                    // inventory item.
                }

                if (block.theBlock instanceof IUIERegistered iUIERegistered) {
                    iUIERegistered.setWasRegistered(true);
                }
            }
        }
    }

    private final boolean isEnabled;
    private final Block theBlock;
    /**
     * null == default ItemBlock
     */
    private final Class<? extends ItemBlock> itemBlock;
    /**
     * Determines if we should register the block with an ItemBlock.
     * Set to false when the constructor that specifies the ItemBlock is specifically set to false.
     */
    private boolean hasItemBlock;
    private final String name;

    ModBlocks(Boolean enabled, Block block, String name) {
        this(enabled, block, null, name);
        hasItemBlock = true;
    }

    ModBlocks(Boolean enabled, Block block, Class<? extends ItemBlock> iblock, String name) {
        isEnabled = enabled;
        theBlock = block;
        itemBlock = iblock;
        hasItemBlock = iblock != null;
        this.name = name;

        if (block instanceof IUIERegistered iUIERegistered) {
            iUIERegistered.setRegistryName(name);
        }
    }

    /**
     * If this is false, the block is initialized without an inventory item, or ItemBlock.
     */
    public boolean getHasItemBlock() {
        return hasItemBlock;
    }

    public Block get() {
        return theBlock;
    }

    public Class<? extends ItemBlock> getItemBlock() {
        return itemBlock;
    }

    public Item getItem() {
        return Item.getItemFromBlock(get());
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public ItemStack newItemStack() {
        return newItemStack(1);
    }

    public ItemStack newItemStack(int count) {
        return newItemStack(count, 0);
    }

    public ItemStack newItemStack(int count, int meta) {
        return new ItemStack(this.get(), count, meta);
    }
}

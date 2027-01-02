package com.fouristhenumber.utilitiesinexcess;

import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.fouristhenumber.utilitiesinexcess.common.IUIERegistered;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemAnalyzer;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemBedrockiumIngot;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemBuildersWand;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemCapacityUpgrade;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemChunchunmaru;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemEnderLotusSeed;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemFireBattery;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemGlove;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemGoldenBag;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemHeavenlyRing;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemInversionSigilActive;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemInversionSigilInactive;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemInvertedIngot;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemMobJar;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemPaintRoller;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemPseudoReversionSigil;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemTransferUpgrade;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemWateringCan;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemXRayGlasses;
import com.fouristhenumber.utilitiesinexcess.common.items.tools.ItemAntiGravityShovel;
import com.fouristhenumber.utilitiesinexcess.common.items.tools.ItemErasurePickaxe;
import com.fouristhenumber.utilitiesinexcess.common.items.tools.ItemLiminalSword;
import com.fouristhenumber.utilitiesinexcess.common.items.tools.ItemRecallShears;
import com.fouristhenumber.utilitiesinexcess.common.items.tools.ItemRetrogradeHoe;
import com.fouristhenumber.utilitiesinexcess.common.items.tools.ItemSatingAxe;
import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;
import com.fouristhenumber.utilitiesinexcess.config.blocks.ColoredBlocksConfig;
import com.fouristhenumber.utilitiesinexcess.config.blocks.EnderLotusConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.BuildersWandsConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.ChunchunmaruConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.FireBatteryConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.InversionConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.ItemConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.WateringCanConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.AntiGravityShovelConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.ErasurePickaxeConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.LiminalSwordConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.RecallShearsConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.RetrogradeHoeConfig;
import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.SatingAxeConfig;
import com.fouristhenumber.utilitiesinexcess.config.transfer.TransferConfig;

import cpw.mods.fml.common.registry.GameRegistry;

// Credit to Et Futurum (Requiem)
public enum ModItems {
    // spotless:off

    // make sure to leave a trailing comma
    SATING_AXE(SatingAxeConfig.INSTANCE.enable, new ItemSatingAxe(), "sating_axe"),
    ERASURE_PICKAXE(ErasurePickaxeConfig.INSTANCE.enable, new ItemErasurePickaxe(), "erasure_pickaxe"),
    ANTI_GRAVITY_SHOVEL(AntiGravityShovelConfig.INSTANCE.enable, new ItemAntiGravityShovel(), "anti_gravity_shovel"),
    RECALL_SHEARS(RecallShearsConfig.INSTANCE.enable, new ItemRecallShears(), "recall_shears"),
    LIMINAL_SWORD(LiminalSwordConfig.INSTANCE.enable, new ItemLiminalSword(), "liminal_sword"),
    RETROGRADE_HOE(RetrogradeHoeConfig.INSTANCE.enable, new ItemRetrogradeHoe(), "retrograde_hoe"),
    HEAVENLY_RING_FEATHER(ItemConfig.heavenlyRing.enable, new ItemHeavenlyRing("feather", 8), "heavenly_ring_feather"),
    HEAVENLY_RING_DRAGON(ItemConfig.heavenlyRing.enable, new ItemHeavenlyRing("dragon", 8), "heavenly_ring_dragon"),
    HEAVENLY_RING_FAIRY(ItemConfig.heavenlyRing.enable, new ItemHeavenlyRing("fairy", 8), "heavenly_ring_fairy"),
    HEAVENLY_RING_METAL(ItemConfig.heavenlyRing.enable, new ItemHeavenlyRing("metal", 8), "heavenly_ring_metal"),
    HEAVENLY_RING_MAGIC(ItemConfig.heavenlyRing.enable, new ItemHeavenlyRing("magic", 8), "heavenly_ring_magic"),
    MOB_JAR(ItemConfig.enableMobJar, new ItemMobJar(), "mob_jar"),
    WATERING_CAN_BASIC(WateringCanConfig.INSTANCE.Tier.enableWateringCanBasic, new ItemWateringCan(1,3), "watering_can_basic"),
    WATERING_CAN_ADVANCED(WateringCanConfig.INSTANCE.Tier.enableWateringCanAdvanced, new ItemWateringCan(2,5), "watering_can_advanced"),
    WATERING_CAN_ELITE(WateringCanConfig.INSTANCE.Tier.enableWateringCanElite, new ItemWateringCan(3,7), "watering_can_elite"),
    INVERSION_SIGIL_INACTIVE(InversionConfig.INSTANCE.enableReversionSigil, new ItemInversionSigilInactive(), "inversion_sigil_inactive"),
    INVERSION_SIGIL_ACTIVE(InversionConfig.INSTANCE.enableReversionSigil, new ItemInversionSigilActive(), "inversion_sigil_active"),
    PSEUDO_REVERSION_SIGIL(InversionConfig.INSTANCE.enableReversionSigil, new ItemPseudoReversionSigil(), "pseudo_reversion_sigil"),
    INVERTED_INGOT(InversionConfig.INSTANCE.enableInvertedIngot, new ItemInvertedIngot(), "inverted_ingot"),
    INVERTED_NUGGET(InversionConfig.INSTANCE.enableInvertedIngot, new ItemInvertedIngot.InvertedNugget(), "inverted_nugget"),
    BUILDERS_WAND(BuildersWandsConfig.INSTANCE.enableBuildersWand, new ItemBuildersWand(BuildersWandsConfig.INSTANCE.buildersWandBuildLimit).setTextureName("utilitiesinexcess:builders_wand"), "builders_wand"),
    SUPER_BUILDERS_WAND(BuildersWandsConfig.INSTANCE.enableSuperBuildersWand, new ItemBuildersWand(BuildersWandsConfig.INSTANCE.superBuildersWandBuildLimit).setTextureName("utilitiesinexcess:super_builders_wand"), "super_builders_wand"),
    BEDROCKIUM_INGOT(ItemConfig.enableBedrockium, new ItemBedrockiumIngot().setUnlocalizedName("bedrockium_ingot").setTextureName("utilitiesinexcess:bedrockium_ingot"), "bedrockium_ingot"),
    FIRE_BATTERY(FireBatteryConfig.INSTANCE.enableFireBattery, new ItemFireBattery(), "fire_battery"),
    GOLDEN_BAG(ItemConfig.enableGoldenBagOfHolding, new ItemGoldenBag(), "golden_bag"),
    NINA(ItemConfig.enableNina, new ItemNina(), "nina"),
    ENDER_LOTUS_SEED(EnderLotusConfig.INSTANCE.enableEnderLotus, new ItemEnderLotusSeed(ModBlocks.ENDER_LOTUS.get()), "ender_lotus_seed"),
    XRAY_GLASSES(ItemConfig.enableXRayGlasses, new ItemXRayGlasses(ItemArmor.ArmorMaterial.IRON, 0, 0), "xray_glasses"),
    BLOCK_ANALYZER(ItemConfig.enableBlockAnalyzer, new ItemAnalyzer(), "block_analyzer"),
    GLOVE(ItemConfig.enableGlove, new ItemGlove(), "glove"),
    // todo config
    TRANSFER_UPGRADE(TransferConfig.INSTANCE.EnableTransferSystem, new ItemTransferUpgrade(), "transfer_upgrade"),
    CHUNCHUNMARU(ChunchunmaruConfig.INSTANCE.enable, new ItemChunchunmaru(), "chunchunmaru"),
    CAPACITY_UPGRADE(BlockConfig.filingCabinets.enableFilingCabinets, new ItemCapacityUpgrade(), "capacity_upgrade"),
    PAINT_ROLLER(ColoredBlocksConfig.INSTANCE.enablePaintRoller, new ItemPaintRoller(), "paint_roller"),
    ; // leave trailing semicolon
    // spotless:on

    public static final ModItems[] VALUES = values();

    public static void init() {
        for (ModItems item : VALUES) {
            if (item.isEnabled()) {
                item.theItem.setCreativeTab(UtilitiesInExcess.uieTab);
                GameRegistry.registerItem(item.get(), item.name);

                if (item.theItem instanceof IUIERegistered iUIERegistered) {
                    iUIERegistered.setWasRegistered(true);
                }
            }
        }
    }

    private final boolean isEnabled;
    private final Item theItem;
    private final String name;
    private final String[] oreDictNames;

    ModItems(boolean enabled, Item item, String name, String... oreDictNames) {
        this.isEnabled = enabled;
        theItem = item;
        this.name = name;
        this.oreDictNames = oreDictNames;

        if (theItem instanceof IUIERegistered iUIERegistered) {
            iUIERegistered.setRegistryName(name);
        }
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public Item get() {
        return theItem;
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

    public static void registerOreDict() {
        for (ModItems item : VALUES) {
            if (!item.isEnabled()) continue;
            if (item.oreDictNames == null) continue;

            for (String oreName : item.oreDictNames) {
                OreDictionary.registerOre(oreName, item.newItemStack());
            }
        }
    }
}

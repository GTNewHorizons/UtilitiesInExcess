package com.fouristhenumber.utilitiesinexcess.transfer.upgrade;

import static net.minecraft.block.BlockDispenser.dispenseBehaviorRegistry;

import java.util.Locale;

import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.RegistryDefaulted;
import net.minecraft.util.StatCollector;

import com.fouristhenumber.utilitiesinexcess.utils.OreDictionaryUtils;
import com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil;

import cofh.api.energy.IEnergyContainerItem;

public enum AdvancedFilterMode {

    DEFAULT("Default.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return true;
        }
    },
    BLOCKS("Blocks.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack.getItem() instanceof ItemBlock;
        }
    },
    ITEMS("Items.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return !(stack.getItem() instanceof ItemBlock);
        }
    },
    HASSUBTYPES("HasSubTypes.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            Item item = stack.getItem();
            if (item == null) {
                return false;
            }
            return stack.getItem()
                .getHasSubtypes();
        }
    },
    STACKSIZE1("StackSize1.exe", 1) {

        @Override
        public boolean matches(ItemStack stack) {
            return stack.getMaxStackSize() == 1;
        }
    },
    STACKSIZE64("StackSize64.exe", 64) {

        @Override
        public boolean matches(ItemStack stack) {
            return stack.getMaxStackSize() == 64;
        }
    },
    OREDICTORE("OreDictOre.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return OreDictionaryUtils.IsDictUnder(stack, "ore");
        }
    },
    OREDICTINGOT("OreDictIngot.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return OreDictionaryUtils.IsDictUnder(stack, "ingot");
        }
    },
    OREDICTNUGGET("OreDictNugget.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return OreDictionaryUtils.IsDictUnder(stack, "nugget");
        }
    },
    OREDICTBLOCK("OreDictBlock.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return OreDictionaryUtils.IsDictUnder(stack, "block");
        }
    },
    OREDICTGEM("OreDictGem.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return OreDictionaryUtils.IsDictUnder(stack, "gem");
        }
    },
    OREDICTDUST("OreDictDust.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return OreDictionaryUtils.IsDictUnder(stack, "dust");
        }
    },
    ENERGYITEM("EnergyItem.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack.getItem() instanceof IEnergyContainerItem;
        }
    },
    ENERGYITEMEMPTY("EnergyItemEmpty.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            if (stack.getItem() instanceof IEnergyContainerItem energyItem) {
                return energyItem.getEnergyStored(stack) == 0;
            }
            return false;
        }
    },
    ENERGYITEMLESSTHAN50("EnergyItem<50.exe", 50) {

        @Override
        public boolean matches(ItemStack stack) {
            if (stack.getItem() instanceof IEnergyContainerItem energyItem) {
                return energyItem.getEnergyStored(stack) < (energyItem.getMaxEnergyStored(stack) / 2);
            }
            return false;
        }
    },
    ENERGYITEMFULL("EnergyItemFull.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            if (stack.getItem() instanceof IEnergyContainerItem energyItem) {
                return energyItem.getEnergyStored(stack) == energyItem.getMaxEnergyStored(stack);
            }
            return false;
        }
    },
    FOOD("Food.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack != null && stack.getItem() instanceof ItemFood;
        }
    },
    SMELTABLE("Smeltable.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return FurnaceRecipes.smelting()
                .getSmeltingResult(stack) != null;
        }
    },
    ENCHANTED("Enchanted.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack != null && stack.isItemEnchanted();
        }
    },
    ENCHANTABLE("Enchantable.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            if (stack != null && stack.getItem() != null) {
                return stack.getItem()
                    .getItemEnchantability() > 0;
            }
            return false;
        }
    },
    HASCONTAINERITEM("HasContainerItem.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            if (stack != null && stack.getItem() != null) {
                return stack.getItem()
                    .hasContainerItem(stack);
            }
            return false;
        }
    },
    HASDURABILITYBARSHOWN("HasDurabilityBarShow.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack != null && stack.isItemStackDamageable() && stack.getItemDamage() != 0;
        }
    },
    HASDURABILITYBARFULL("HasDurabilityBarFull.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack != null && stack.isItemStackDamageable() && stack.getItemDamage() == 0;
        }
    },
    DURABILITYBARLESSTHAN90("DurabilityBar<90.exe", 90) {

        @Override
        public boolean matches(ItemStack stack) {
            float d = getDurabilityPercent(stack);
            return d >= 0 && d < 0.90f;
        }
    },
    DURABILITYBARLESSTHAN50("DurabilityBar<50.exe", 50) {

        @Override
        public boolean matches(ItemStack stack) {
            float d = getDurabilityPercent(stack);
            return d >= 0 && d < 0.50f;
        }
    },
    DURABILITYBARLESSTHAN10("DurabilityBar<10.exe", 10) {

        @Override
        public boolean matches(ItemStack stack) {
            float d = getDurabilityPercent(stack);
            return d >= 0 && d < 0.10f;
        }
    },
    DURABLITYBAREMPTY("DurabilityBarEmpty.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack != null && stack.isItemStackDamageable() && stack.getItemDamage() >= stack.getMaxDamage();
        }
    },
    HASDISPLAYNAME("HasDisplayName.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return stack.hasDisplayName();
        }
    },
    REPAIRABLE("Repairable.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            if (stack == null || stack.getItem() == null) {
                return false;
            }
            Item item = stack.getItem();
            return item.isRepairable() && item.isDamageable();
        }
    },
    HASDISPENSERBEHAVIOR("HasDispenserBehavior.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return ((RegistryDefaulted) dispenseBehaviorRegistry).containsKey(stack.getItem());
        }
    },
    PLANTABLE("Plantable.exe") {

        @Override
        public boolean matches(ItemStack stack) {
            return false; // God knows how to do this... I don't see how to do this without a registry. It's gonna be
                          // case by case.
        }
    };

    private final String label;

    // I've added a description for these filter modes because personally it took me so long
    // to figure some of them out I can assume most players have no idea. Some I still can't figureout.
    private final String descriptionKey;
    // The threshold a mode's description shows, null for modes without one
    private final Integer descriptionArg;

    AdvancedFilterMode(String label) {
        this(label, null);
    }

    AdvancedFilterMode(String label, Integer descriptionArg) {
        this.label = label;
        this.descriptionKey = "uie.transfer.advanced_filter." + name().toLowerCase(Locale.ROOT) + ".desc";
        this.descriptionArg = descriptionArg;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        if (descriptionArg == null) return StatCollector.translateToLocal(descriptionKey);
        return StatCollector.translateToLocalFormatted(descriptionKey, NumberFormatUtil.formatNumber(descriptionArg));
    }

    public static int getAdvFilterMode(ItemStack stack) {
        if (stack.stackTagCompound != null && stack.stackTagCompound.hasKey("AdvMode")) {
            return stack.stackTagCompound.getInteger("AdvMode");
        }
        return DEFAULT.ordinal();
    }

    public abstract boolean matches(ItemStack stack);

    public boolean invMatches(ItemStack stack) {
        return !matches(stack);
    }

    private static float getDurabilityPercent(ItemStack stack) {
        if (stack == null || !stack.isItemStackDamageable()) {
            return -1f;
        }

        int max = stack.getMaxDamage();
        if (max <= 0) return -1f;

        return (max - stack.getItemDamage()) / (float) max;
    }

}

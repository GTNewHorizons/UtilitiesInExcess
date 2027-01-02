package com.fouristhenumber.utilitiesinexcess.common.items;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.fouristhenumber.utilitiesinexcess.config.items.FireBatteryConfig;

import cofh.api.energy.ItemEnergyContainer;
import cpw.mods.fml.common.IFuelHandler;
import cpw.mods.fml.common.registry.GameRegistry;

public class ItemFireBattery extends ItemEnergyContainer implements IFuelHandler {

    public static IIcon background;
    public static IIcon[] overlays;

    public ItemFireBattery() {
        super(
            FireBatteryConfig.INSTANCE.fireBatteryRFStorage,
            FireBatteryConfig.INSTANCE.fireBatteryRFCharge,
            FireBatteryConfig.INSTANCE.fireBatteryRFUsage);
        setUnlocalizedName("fire_battery");
        setTextureName("utilitiesinexcess:fire_battery");
        setMaxStackSize(1);
        if (FireBatteryConfig.INSTANCE.enableFireBattery) {
            GameRegistry.registerFuelHandler(this);
        }
    }

    @Override
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        background = register.registerIcon("utilitiesinexcess:fire_battery_bg");
        overlays = new IIcon[6];
        for (int i = 0; i < overlays.length; i++) {
            overlays[i] = register.registerIcon("utilitiesinexcess:fire_battery_overlay_" + i);
        }
    }

    @Override
    public ItemStack getContainerItem(ItemStack itemStack) {
        ItemStack drained = itemStack.copy();
        drained.stackSize = 1;
        extractEnergy(drained, FireBatteryConfig.INSTANCE.fireBatteryRFUsage, false);
        return drained;
    }

    @Override
    public boolean hasContainerItem(ItemStack stack) {
        return true;
    }

    @Override
    public int getBurnTime(ItemStack fuel) {
        if (fuel == null || fuel.getItem() != this) return 0;
        return extractEnergy(fuel, FireBatteryConfig.INSTANCE.fireBatteryRFUsage, true)
            / FireBatteryConfig.INSTANCE.fireBatteryBurnTime;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1.0 - (double) getEnergyStored(stack) / (double) getMaxEnergyStored(stack);
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return getEnergyStored(stack) < getMaxEnergyStored(stack);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean b) {
        tooltip.add(
            StatCollector.translateToLocalFormatted(
                "uie.desc.item.fire_battery.1",
                formatNumber(getEnergyStored(stack)),
                formatNumber(getMaxEnergyStored(stack))));
        super.addInformation(stack, player, tooltip, b);
    }
}

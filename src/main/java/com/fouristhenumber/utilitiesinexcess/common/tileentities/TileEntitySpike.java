package com.fouristhenumber.utilitiesinexcess.common.tileentities;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSpike.SpikeType;
import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;

public class TileEntitySpike extends TileEntity {

    private ItemStack fakeWeapon = null;
    private SpikeType spikeType = SpikeType.WOOD;

    public TileEntitySpike() {}

    public TileEntitySpike(SpikeType spikeType) {
        this.spikeType = spikeType;
    }

    public void setFakeWeapon(ItemStack stack) {
        this.fakeWeapon = stack;
        markDirty();
    }

    public ItemStack getFakeWeapon() {
        return fakeWeapon;
    }

    public void damageEntity(Entity entity) {
        if (worldObj.isRemote || entity == null || fakeWeapon == null) return;

        if (entity instanceof EntityLivingBase living && living.hurtResistantTime <= living.maxHurtResistantTime - 5) {
            living.hurtResistantTime = 0;
        }

        FakePlayer fakePlayer = FakePlayerFactory.get(
            (WorldServer) worldObj,
            new GameProfile(UUID.nameUUIDFromBytes("UIE_Spike".getBytes()), "[UIE Spike]"));

        fakePlayer.setLocationAndAngles(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, 0.0F, 0.0F);
        fakePlayer.setCurrentItemOrArmor(0, fakeWeapon.copy());

        Multimap<String, AttributeModifier> modifiers = fakeWeapon.getAttributeModifiers();
        fakePlayer.getAttributeMap()
            .applyAttributeModifiers(modifiers);

        double prevMotionX = entity.motionX;
        double prevMotionY = entity.motionY;
        double prevMotionZ = entity.motionZ;

        fakePlayer.attackTargetEntityWithCurrentItem(entity);

        entity.motionX = prevMotionX;
        entity.motionY = prevMotionY;
        entity.motionZ = prevMotionZ;

        fakePlayer.setCurrentItemOrArmor(0, null);
    }

    public SpikeType getSpikeType() {
        return spikeType;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("FakeWeapon")) {
            fakeWeapon = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("FakeWeapon"));
        }

        spikeType = SpikeType.WOOD;
        if (tag.hasKey("SpikeType")) {
            try {
                spikeType = SpikeType.valueOf(tag.getString("SpikeType"));
            } catch (IllegalArgumentException e) {
                spikeType = SpikeType.WOOD;
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (fakeWeapon != null) {
            NBTTagCompound weaponTag = new NBTTagCompound();
            fakeWeapon.writeToNBT(weaponTag);
            tag.setTag("FakeWeapon", weaponTag);
        }
        tag.setString("SpikeType", spikeType.name());
    }

    // Needed for ExU migration to work properly, and will resolve any weird edge cases, I guess...
    @Override
    public void updateEntity() {
        if (fakeWeapon == null) {
            fakeWeapon = switch (spikeType) {
                case WOOD -> ModBlocks.SPIKE_WOOD.newItemStack();
                case IRON -> ModBlocks.SPIKE_IRON.newItemStack();
                case GOLD -> ModBlocks.SPIKE_GOLD.newItemStack();
                case DIAMOND -> ModBlocks.SPIKE_DIAMOND.newItemStack();
            };
        }
    }
}

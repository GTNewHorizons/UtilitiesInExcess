package com.fouristhenumber.utilitiesinexcess.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockCursedEarth;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerBaseLogic_CursedEarthSpawner {

    @Shadow
    public abstract World getSpawnerWorld();

    @Shadow
    public abstract int getSpawnerX();

    @Shadow
    public abstract int getSpawnerY();

    @Shadow
    public abstract int getSpawnerZ();

    @Shadow
    public int spawnDelay;

    @Unique
    private BlockCursedEarth uie$cursedEarth;

    // If the block below is cursed earth, run the
    // spawner instead of depending on player location.
    @ModifyReturnValue(method = "isActivated", at = @At("RETURN"))
    private boolean uie$onIsActivated(boolean original) {
        Block blockBelow = this.getSpawnerWorld()
            .getBlock(this.getSpawnerX(), this.getSpawnerY() - 1, this.getSpawnerZ());
        uie$cursedEarth = blockBelow instanceof BlockCursedEarth earth ? earth : null;
        return uie$cursedEarth != null || original;
    }

    // Dividing the spawn time by 4 if
    // the block is cursed earth.
    @Inject(
        method = "resetTimer",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;spawnDelay:I",
            opcode = Opcodes.PUTFIELD,
            shift = At.Shift.AFTER))
    private void uie$ChangeTime(CallbackInfo ci) {
        if (uie$cursedEarth != null) {
            this.spawnDelay = this.spawnDelay / 4;
        }
    }

    // If the block is cursed earth, make the creatures persistent and apply its effects.
    @ModifyArg(
        method = "func_98265_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private Entity uie$onEntitySpawned(Entity original) {
        if (uie$cursedEarth == null) return original;
        if (original instanceof EntityLiving living) {
            uie$cursedEarth.onMobSpawned(living);
        }
        return original;
    }
}

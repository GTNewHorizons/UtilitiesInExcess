package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart;

import java.util.Collections;

import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

import codechicken.lib.vec.Vector3;
import codechicken.multipart.IconHitEffects;
import codechicken.multipart.JIconHitEffects;
import codechicken.multipart.TMultiPart;

public abstract class UiEMultipart extends TMultiPart implements JIconHitEffects {

    public void render(Vector3 position, int pass) {

    }

    @Override
    public Iterable<ItemStack> getDrops() {
        ItemStack stack = UiEMultipartMaterialItem.createStack(this);
        return stack == null ? Collections.emptyList() : Collections.singletonList(stack);
    }

    @Override
    public void addDestroyEffects(MovingObjectPosition hit, EffectRenderer renderer) {
        IconHitEffects.addDestroyEffects(this, renderer);
    }

    @Override
    public void addHitEffects(MovingObjectPosition movingObjectPosition, EffectRenderer renderer) {
        IconHitEffects.addHitEffects(this, movingObjectPosition, renderer);
    }
}

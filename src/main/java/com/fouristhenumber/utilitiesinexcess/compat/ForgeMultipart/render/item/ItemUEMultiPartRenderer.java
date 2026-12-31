package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.render.item;

import static com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.UiEPartFactory.materialBasedPartNames;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.UiEMultipart;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.UiEPartFactory;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.TextureUtils;
import codechicken.lib.vec.Vector3;
import codechicken.microblock.MicroMaterialRegistry;
import codechicken.multipart.TMultiPart;

public class ItemUEMultiPartRenderer implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (!item.hasTagCompound()) {
            return;
        }

        GL11.glPushMatrix();
        if (type == ItemRenderType.ENTITY) {
            GL11.glScaled(0.5, 0.5, 0.5);
        }

        if (type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY) {
            GL11.glTranslatef(-0.5f, -0.5f, -0.5f);
        }

        TextureUtils.bindAtlas(0);
        CCRenderState state = CCRenderState.instance();
        state.resetInstance();
        state.useNormals = true;
        state.pullLightmapInstance();
        state.startDrawingInstance();

        int materialId = MicroMaterialRegistry.materialID(
            item.getTagCompound()
                .getString("mat"));

        int damage = item.getItemDamage();
        if (damage >= 0 && damage < materialBasedPartNames.length) {
            TMultiPart part = UiEPartFactory.createUEMultiPart(0, materialId, materialBasedPartNames[damage]);
            if (part instanceof UiEMultipart uiePart) uiePart.render(new Vector3(0, 0, 0), -1);
        }

        state.drawInstance();
        GL11.glPopMatrix();
    }
}

package com.fouristhenumber.utilitiesinexcess.render;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;

/** N.I.N.A. as a frame cube with the selected block inside. */
public class RenderNinaItem implements IItemRenderer {

    /** Size in hand and on the ground per Mark. */
    private static final float[] SIZE = { 0.75F, 0.875F, 1F };
    /** The block inside, just smaller than the frame. */
    private static final float INNER = 14F / 16F;
    /** Flat icons, half a pixel behind the frame. */
    private static final float ICON = 31F / 32F;

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY
            || type == ItemRenderType.EQUIPPED
            || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        // Handled like a block everywhere (held like a tool, the cube is huge and off screen)
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack nina, Object... data) {
        RenderBlocks renderBlocks = data.length > 0 && data[0] instanceof RenderBlocks ? (RenderBlocks) data[0]
            : RenderBlocks.getInstance();
        GL11.glPushMatrix();
        // The slot before can leave alpha test off, which fills in the windows
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        if (type == ItemRenderType.ENTITY) {
            GL11.glScalef(0.5F, 0.5F, 0.5F); // dropped block size
        } else if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F); // Forge expects a block from 0 to 1
        }
        if (type != ItemRenderType.INVENTORY) {
            float size = SIZE[NinaStorage.mark(nina)];
            GL11.glScalef(size, size, size);
        }

        ItemNina item = (ItemNina) nina.getItem();
        ItemStack selected = selectedBlock(nina);
        Block block = selected == null ? null : Block.getBlockFromItem(selected.getItem());
        boolean cube = block != null && RenderBlocks.renderItemIn3d(block.getRenderType());

        // Frame first, both sides, so glass and ice inside blend over its far side
        GL11.glDisable(GL11.GL_CULL_FACE);
        drawCube(item.getFaceIcon(nina), TextureMap.locationItemsTexture, 0xFFFFFF);
        GL11.glEnable(GL11.GL_CULL_FACE);

        GL11.glPushMatrix();
        GL11.glScalef(INNER, INNER, INNER);
        if (cube) {
            boolean seeThrough = block.getRenderBlockPass() != 0;
            if (seeThrough) enableBlend();
            GL11.glColor4f(1F, 1F, 1F, 1F);
            Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.locationBlocksTexture);
            renderBlocks.renderBlockAsItem(block, selected.getItemDamage(), 1F);
            if (seeThrough) GL11.glDisable(GL11.GL_BLEND);
        } else {
            drawCube(item.getCoreIcon(), TextureMap.locationItemsTexture, 0xFFFFFF);
        }
        GL11.glPopMatrix();

        // Torches, flowers, rails: icon on every side, in front of the socket
        if (selected != null && !cube) drawIcon(selected);
        GL11.glPopMatrix();
    }

    private static void enableBlend() {
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
    }

    private static ItemStack selectedBlock(ItemStack nina) {
        int slot = NinaStorage.getSelected(nina);
        ItemStack type = slot < 0 ? null : NinaStorage.getType(nina, slot);
        return type != null && type.getItem() instanceof ItemBlock ? type : null;
    }

    private static void drawIcon(ItemStack stack) {
        IIcon icon = stack.getIconIndex();
        if (icon == null) return;
        ResourceLocation atlas = stack.getItemSpriteNumber() == 0 ? TextureMap.locationBlocksTexture
            : TextureMap.locationItemsTexture;
        GL11.glPushMatrix();
        GL11.glScalef(ICON, ICON, ICON);
        GL11.glDisable(GL11.GL_CULL_FACE);
        enableBlend(); // stained glass panes
        // tint for vines, tall grass, lily pads
        drawCube(
            icon,
            atlas,
            stack.getItem()
                .getColorFromItemStack(stack, 0));
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    /** Cube from -0.5 to 0.5, same texture on every side. */
    private static void drawCube(IIcon icon, ResourceLocation atlas, int rgb) {
        if (icon == null) return;
        Minecraft.getMinecraft().renderEngine.bindTexture(atlas);
        GL11.glColor4f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1F);
        float u0 = icon.getMinU(), v0 = icon.getMinV(), u1 = icon.getMaxU(), v1 = icon.getMaxV();
        float lo = -0.5F, hi = 0.5F;

        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setNormal(0F, -1F, 0F); // bottom
        t.addVertexWithUV(lo, lo, hi, u0, v1);
        t.addVertexWithUV(lo, lo, lo, u0, v0);
        t.addVertexWithUV(hi, lo, lo, u1, v0);
        t.addVertexWithUV(hi, lo, hi, u1, v1);
        t.setNormal(0F, 1F, 0F); // top
        t.addVertexWithUV(lo, hi, lo, u0, v0);
        t.addVertexWithUV(lo, hi, hi, u0, v1);
        t.addVertexWithUV(hi, hi, hi, u1, v1);
        t.addVertexWithUV(hi, hi, lo, u1, v0);
        t.setNormal(0F, 0F, -1F); // north
        t.addVertexWithUV(hi, hi, lo, u0, v0);
        t.addVertexWithUV(hi, lo, lo, u0, v1);
        t.addVertexWithUV(lo, lo, lo, u1, v1);
        t.addVertexWithUV(lo, hi, lo, u1, v0);
        t.setNormal(0F, 0F, 1F); // south
        t.addVertexWithUV(lo, hi, hi, u0, v0);
        t.addVertexWithUV(lo, lo, hi, u0, v1);
        t.addVertexWithUV(hi, lo, hi, u1, v1);
        t.addVertexWithUV(hi, hi, hi, u1, v0);
        t.setNormal(-1F, 0F, 0F); // west
        t.addVertexWithUV(lo, hi, lo, u0, v0);
        t.addVertexWithUV(lo, lo, lo, u0, v1);
        t.addVertexWithUV(lo, lo, hi, u1, v1);
        t.addVertexWithUV(lo, hi, hi, u1, v0);
        t.setNormal(1F, 0F, 0F); // east
        t.addVertexWithUV(hi, hi, hi, u0, v0);
        t.addVertexWithUV(hi, lo, hi, u0, v1);
        t.addVertexWithUV(hi, lo, lo, u1, v1);
        t.addVertexWithUV(hi, hi, lo, u1, v0);
        t.draw();
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }
}

package com.fouristhenumber.utilitiesinexcess.render;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityCollector;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class CollectorRangeBox {

    private static class ItemLine {

        private Vec3 position;
        private long expiresAt;

        private ItemLine(Vec3 position, long expiresAt) {
            this.position = position;
            this.expiresAt = expiresAt;
        }
    }

    private final Map<TileEntity, Map<Integer, ItemLine>> linesByCollector = new WeakHashMap<>();

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (Minecraft.getMinecraft().theWorld == null) return;
        for (Object tile : Minecraft.getMinecraft().theWorld.loadedTileEntityList) {
            if (tile instanceof TileEntityCollector collector) renderCollector(collector);
        }
    }

    private void renderCollector(TileEntityCollector collector) {
        TileEntity te = collector;

        Map<Integer, ItemLine> lines = linesByCollector.computeIfAbsent(te, k -> new LinkedHashMap<>());
        long worldTick = collector.getWorldObj()
            .getTotalWorldTime();
        if (collector.itemPositions != null) {
            for (Map.Entry<Integer, Vec3> position : collector.itemPositions.entrySet()) {
                ItemLine line = lines.get(position.getKey());
                if (line == null) {
                    lines.put(position.getKey(), new ItemLine(position.getValue(), worldTick + 20));
                } else {
                    line.position = position.getValue();
                    line.expiresAt = worldTick + 20;
                }
            }
        }

        // WHATEVER GO MY OPENGL STATE FLAGS
        // how to write open gl a fundamental guide \/
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_LINE_SMOOTH);
            GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
            GL11.glLineWidth(6.0f);
            GL11.glTranslated(
                te.xCoord - RenderManager.renderPosX,
                te.yCoord - RenderManager.renderPosY,
                te.zCoord - RenderManager.renderPosZ);

            // force fullbright (fun fact this is what night vision does so i didn't realize that this needed to be set
            // UNTIL AFTER IT WORE OFF)
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240f, 240f);

            GL11.glBegin(GL11.GL_LINES);
            Iterator<Map.Entry<Integer, ItemLine>> it = lines.entrySet()
                .iterator();
            while (it.hasNext()) {
                ItemLine line = it.next()
                    .getValue();
                Vec3 target = line.position;
                long ticksRemaining = line.expiresAt - worldTick;
                if (ticksRemaining <= 0) {
                    it.remove();
                    continue;
                }

                float alpha = Math.min(1.0f, ticksRemaining / 20.0f);
                GL11.glColor4f(0.65f, 0.2f, 1.0f, alpha);

                double dx = target.xCoord - (te.xCoord);
                double dy = target.yCoord - (te.yCoord);
                double dz = target.zCoord - (te.zCoord);

                GL11.glVertex3d(.5, .5, .5);
                GL11.glVertex3d(dx, dy, dz);

            }
            GL11.glEnd();

            if (collector.showBorder()) {
                float r = collector.getRange();
                GL11.glLineWidth(3.0f);
                GL11.glBegin(GL11.GL_LINES);

                double[][] edges = { { -r, -r, -r }, { r + 1, -r, -r }, { -r, -r, -r }, { -r, r + 1, -r },
                    { -r, -r, -r }, { -r, -r, r + 1 }, { r + 1, r + 1, r + 1 }, { -r, r + 1, r + 1 },
                    { r + 1, r + 1, r + 1 }, { r + 1, -r, r + 1 }, { r + 1, r + 1, r + 1 }, { r + 1, r + 1, -r },
                    { r + 1, -r, -r }, { r + 1, r + 1, -r }, { r + 1, -r, -r }, { r + 1, -r, r + 1 }, { -r, r + 1, -r },
                    { -r, r + 1, r + 1 }, { -r, r + 1, -r }, { r + 1, r + 1, -r }, { -r, -r, r + 1 },
                    { r + 1, -r, r + 1 }, { -r, -r, r + 1 }, { -r, r + 1, r + 1 } };

                long time = System.currentTimeMillis();
                for (int i = 0; i < edges.length; i += 2) {
                    // wainbow :3
                    float hue = (float) ((time * 0.001 + i * 0.1) % 1.0);
                    float[] rgb = java.awt.Color.getHSBColor(hue, 1.0f, 1.0f)
                        .getRGBColorComponents(null);
                    GL11.glColor4f(rgb[0], rgb[1], rgb[2], 0.8f);

                    GL11.glVertex3d(edges[i][0], edges[i][1], edges[i][2]);
                    GL11.glVertex3d(edges[i + 1][0], edges[i + 1][1], edges[i + 1][2]);
                }

                GL11.glEnd();
            }

        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }

        if (lines.isEmpty()) linesByCollector.remove(te);

        // clear only new item positions
        if (collector.itemPositions != null) collector.itemPositions.clear();
    }
}

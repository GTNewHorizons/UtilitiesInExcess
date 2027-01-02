package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.FakePlayer;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.factory.AbstractUIFactory;
import com.cleanroommc.modularui.factory.GuiManager;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;

import codechicken.multipart.TMultiPart;
import codechicken.multipart.TileMultipart;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class PartGuiHandler extends AbstractUIFactory<PartGuiData> {

    public static final PartGuiHandler INSTANCE = new PartGuiHandler("uie:part");

    protected PartGuiHandler(String name) {
        super(name);
    }

    public static void open(EntityPlayer player, TMultiPart part, int index) {
        if (part.tile() == null) {
            throw new IllegalArgumentException("Can't open invalid part GUI!");
        }
        if (player.worldObj != part.world()) {
            throw new IllegalArgumentException("Part must be in same dimension as the player!");
        }
        if (!(player instanceof EntityPlayerMP playerMP)) {
            throw new IllegalArgumentException("Part GUI must be opened on server side!");
        }
        if (player instanceof FakePlayer) {
            return;
        }
        PartGuiData data = new PartGuiData(player, part.x(), part.y(), part.z(), index);
        GuiManager.open(INSTANCE, data, playerMP);
    }

    @Override
    public @NotNull IGuiHolder<PartGuiData> getGuiHolder(PartGuiData data) {
        IGuiHolder<PartGuiData> guiHolder = castGuiHolder(getPart(data));
        if (guiHolder != null) {
            return guiHolder;
        }
        throw new IllegalStateException(
            String.format(
                "TileEntity at (%s, %s, %s) doesn't have referenced Part!",
                data.getX(),
                data.getY(),
                data.getZ()));
    }

    @Override
    public ModularPanel createPanel(PartGuiData data, PanelSyncManager syncManager, UISettings settings) {
        TMultiPart openedPart = getPart(data);
        IGuiHolder<PartGuiData> guiHolder = castGuiHolder(openedPart);
        if (guiHolder == null) {
            return new ModularPanel("invalid_part");
        }
        double maxDistanceSquared = UISettings.DEFAULT_INTERACT_RANGE * UISettings.DEFAULT_INTERACT_RANGE;
        settings.canInteractWith(player -> {
            if (player != data.getPlayer() || data.getSquaredDistance(player) > maxDistanceSquared) {
                return false;
            }

            if (!player.worldObj.blockExists(data.getX(), data.getY(), data.getZ())) {
                return false;
            }

            TileEntity te = player.worldObj.getTileEntity(data.getX(), data.getY(), data.getZ());
            if (!(te instanceof TileMultipart multipartTE) || openedPart == null) {
                return false;
            }

            return data.partIndex >= 0 && data.partIndex < multipartTE.jPartList()
                .size()
                && multipartTE.jPartList()
                    .get(data.partIndex) == openedPart;
        });
        return guiHolder.buildUI(data, syncManager, settings);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModularScreen createScreen(PartGuiData data, ModularPanel mainPanel) {
        IGuiHolder<PartGuiData> guiHolder = castGuiHolder(getPart(data));
        if (guiHolder == null) {
            return new ModularScreen(UtilitiesInExcess.MODID, mainPanel);
        }
        return guiHolder.createScreen(data, mainPanel);
    }

    private TMultiPart getPart(PartGuiData data) {
        EntityPlayer player = data.getPlayer();
        double maxDistanceSquared = UISettings.DEFAULT_INTERACT_RANGE * UISettings.DEFAULT_INTERACT_RANGE;
        if (data.partIndex < 0 || !player.worldObj.blockExists(data.getX(), data.getY(), data.getZ())
            || data.getSquaredDistance(player) > maxDistanceSquared) {
            return null;
        }
        TileEntity te = data.getTileEntity();
        if (te instanceof TileMultipart multipartTE && data.partIndex < multipartTE.jPartList()
            .size()) {
            return multipartTE.jPartList()
                .get(data.partIndex);
        }
        return null;
    }

    @Override
    public void writeGuiData(PartGuiData guiData, PacketBuffer buffer) {
        buffer.writeVarIntToBuffer(guiData.getX());
        buffer.writeVarIntToBuffer(guiData.getY());
        buffer.writeVarIntToBuffer(guiData.getZ());
        buffer.writeVarIntToBuffer(guiData.partIndex);
    }

    @Override
    public @NotNull PartGuiData readGuiData(EntityPlayer player, PacketBuffer buffer) {
        return new PartGuiData(
            player,
            buffer.readVarIntFromBuffer(),
            buffer.readVarIntFromBuffer(),
            buffer.readVarIntFromBuffer(),
            buffer.readVarIntFromBuffer());
    }

    public static void init() {
        GuiManager.registerFactory(INSTANCE);
    }
}

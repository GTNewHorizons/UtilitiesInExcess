package com.fouristhenumber.utilitiesinexcess.network;

import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.network.client.FloatingBlockParticlePacket;
import com.fouristhenumber.utilitiesinexcess.network.client.GammaRayParticlePacket;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketAggressiveMobSpawn;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketFMPPlaceBlock;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketNinaSelect;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketRainMuffledSync;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketSetFrequency;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketUnderworldAttack;
import com.fouristhenumber.utilitiesinexcess.network.client.PaintRollerColorSelect;
import com.fouristhenumber.utilitiesinexcess.network.client.ParticlePacket;

import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class PacketHandler {

    public static final SimpleNetworkWrapper INSTANCE = new SimpleNetworkWrapper(UtilitiesInExcess.MODID);

    public static void init() {
        int packetId = 0;
        INSTANCE.registerMessage(ParticlePacket.Handler.class, ParticlePacket.class, packetId++, Side.CLIENT);
        INSTANCE
            .registerMessage(PacketRainMuffledSync.Handler.class, PacketRainMuffledSync.class, packetId++, Side.CLIENT);
        INSTANCE.registerMessage(
            PacketAggressiveMobSpawn.Handler.class,
            PacketAggressiveMobSpawn.class,
            packetId++,
            Side.CLIENT);
        INSTANCE.registerMessage(
            PacketUnderworldAttack.Handler.class,
            PacketUnderworldAttack.class,
            packetId++,
            Side.CLIENT);
        INSTANCE.registerMessage(
            GammaRayParticlePacket.Handler.class,
            GammaRayParticlePacket.class,
            packetId++,
            Side.CLIENT);
        INSTANCE.registerMessage(
            FloatingBlockParticlePacket.Handler.class,
            FloatingBlockParticlePacket.class,
            packetId++,
            Side.CLIENT);
        INSTANCE.registerMessage(
            PaintRollerColorSelect.Handler.class,
            PaintRollerColorSelect.class,
            packetId++,
            Side.SERVER);
        INSTANCE.registerMessage(PacketFMPPlaceBlock.Handler.class, PacketFMPPlaceBlock.class, packetId++, Side.SERVER);
        INSTANCE.registerMessage(PacketSetFrequency.Handler.class, PacketSetFrequency.class, packetId++, Side.SERVER);
        INSTANCE.registerMessage(PacketNinaSelect.Handler.class, PacketNinaSelect.class, packetId++, Side.SERVER);

    }
}

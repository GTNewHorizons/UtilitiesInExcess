package com.fouristhenumber.utilitiesinexcess.network.client;

import net.minecraft.item.ItemStack;

import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

/** Client to server: CYCLE to the next (1) or previous (-1) block, or SELECT a slot. */
public class PacketNinaSelect implements IMessage {

    public static final int CYCLE = 0, SELECT = 1;

    private int action;
    private int value;

    public PacketNinaSelect() {}

    public PacketNinaSelect(int action, int value) {
        this.action = action;
        this.value = value;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        action = buf.readByte();
        value = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(action);
        buf.writeByte(value);
    }

    public static class Handler implements IMessageHandler<PacketNinaSelect, IMessage> {

        @Override
        public IMessage onMessage(PacketNinaSelect message, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) return null;
            ItemStack held = ctx.getServerHandler().playerEntity.getCurrentEquippedItem();
            if (!ItemNina.isNina(held)) return null;

            if (message.action == CYCLE) {
                NinaStorage.cycleSelected(held, message.value > 0 ? 1 : -1);
            } else if (message.action == SELECT && message.value >= 0
                && message.value < NinaStorage.getSlotCount(held)
                && NinaStorage.getCount(held, message.value) > 0) {
                    NinaStorage.setSelected(held, message.value);
                }
            return null;
        }
    }
}

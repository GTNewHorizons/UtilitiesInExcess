package com.fouristhenumber.utilitiesinexcess.network.client;

import net.minecraft.item.ItemStack;

import com.fouristhenumber.utilitiesinexcess.common.items.ItemPaintRoller;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

public class PaintRollerColorSelect implements IMessage {

    private int slot;

    private int color;

    private boolean paintStripper;

    public PaintRollerColorSelect() {}

    public PaintRollerColorSelect(int slot, int color) {
        this(slot, color, false);
    }

    public PaintRollerColorSelect(int slot, int color, boolean paintStripper) {
        this.slot = slot;
        this.color = color;
        this.paintStripper = paintStripper;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        slot = buf.readInt();
        color = buf.readInt();
        paintStripper = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(slot);
        buf.writeInt(color);
        buf.writeBoolean(paintStripper);
    }

    public int getColor() {
        return color;
    }

    public boolean getPaintStripper() {
        return paintStripper;
    }

    public static class Handler implements IMessageHandler<PaintRollerColorSelect, IMessage> {

        @Override
        public IMessage onMessage(PaintRollerColorSelect message, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) return null;

            var inventory = ctx.getServerHandler().playerEntity.inventory;
            if (message.slot < 0 || message.slot >= inventory.getSizeInventory()) return null;
            ItemStack stack = inventory.getStackInSlot(message.slot);
            if (stack == null || !(stack.getItem() instanceof ItemPaintRoller)) return null;

            ItemPaintRoller.setStackColor(stack, message.getColor(), message.getPaintStripper());

            return null;
        }
    }
}

package com.fouristhenumber.utilitiesinexcess.network.client;

import static com.fouristhenumber.utilitiesinexcess.transfer.upgrade.TransferUpgrade.isWirelessUpgrade;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSetFrequency implements IMessage {

    String frequency;
    int slotIndex;

    public PacketSetFrequency() {}

    public PacketSetFrequency(String frequency, int slotIndex) {
        this.frequency = frequency;
        this.slotIndex = slotIndex;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        frequency = ByteBufUtils.readUTF8String(buf);
        slotIndex = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, frequency);
        buf.writeInt(slotIndex);
    }

    public static class Handler implements IMessageHandler<PacketSetFrequency, IMessage> {

        @Override
        public IMessage onMessage(PacketSetFrequency message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;

            if (message.slotIndex < 0 || message.slotIndex >= player.inventory.getSizeInventory()) return null;

            ItemStack held = player.inventory.getStackInSlot(message.slotIndex);

            if (held != null && isWirelessUpgrade(held)) {
                NBTTagCompound tag = held.getTagCompound();

                if (tag == null) {
                    tag = new NBTTagCompound();
                    held.setTagCompound(tag);
                }

                tag.setString("Frequency", message.frequency);
                player.inventory.markDirty();
            }

            return null;
        }
    }
}

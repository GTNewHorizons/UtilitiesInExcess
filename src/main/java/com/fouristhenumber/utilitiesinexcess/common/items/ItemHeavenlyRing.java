package com.fouristhenumber.utilitiesinexcess.common.items;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.util.FakePlayer;
import net.xonich.mc.nohotbarneeded.api.ActivatableFromInventoryServerSide;
import net.xonich.mc.nohotbarneeded.handlers.KeyboardEventHandler;

import com.fouristhenumber.utilitiesinexcess.compat.Mods;
import com.fouristhenumber.utilitiesinexcess.config.items.ItemConfig;
import com.fouristhenumber.utilitiesinexcess.utils.KeybindUtils;
import com.gtnewhorizon.gtnhlib.api.ITranslucentItem;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@Optional.InterfaceList({ @Optional.Interface(iface = "baubles.api.IBauble", modid = "Baubles"),
    @Optional.Interface(
        iface = "net.xonich.mc.nohotbarneeded.api.ActivatableFromInventoryServerSide",
        modid = "nohotbarneeded") })
public class ItemHeavenlyRing extends Item implements IBauble, ITranslucentItem, ActivatableFromInventoryServerSide {

    private final int RING_COUNT;
    private final String SUFFIX;

    public final IIcon[] wingIcons;

    public ItemHeavenlyRing(String suffix, int variants) {
        RING_COUNT = variants;
        SUFFIX = suffix;

        wingIcons = new IIcon[RING_COUNT];

        setTextureName("utilitiesinexcess:heavenly_ring_" + suffix);
        setUnlocalizedName("heavenly_ring_" + suffix);
        setMaxDamage(0);
        setHasSubtypes(true);
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        cycleWings(stack, world, player);
        return super.onItemRightClick(stack, world, player);
    }

    private void cycleWings(ItemStack stack, World world, EntityPlayer player) {
        int meta = stack.getItemDamage();
        if (meta == RING_COUNT - 1) {
            stack.setItemDamage(0);
        } else {
            stack.setItemDamage(meta + 1);
        }
        if (world.isRemote) {
            player.addChatMessage(
                new ChatComponentTranslation(
                    "uie.chat.heavenly_ring_modify",
                    StatCollector.translateToLocal("item.heavenly_ring_" + SUFFIX + ".type." + stack.getItemDamage())));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        for (int i = 0; i < RING_COUNT; ++i) {
            wingIcons[i] = register.registerIcon(this.getIconString() + ".wing." + i);
        }
        super.registerIcons(register);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean p_77624_4_) {
        tooltip.add(
            EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                "uie.desc.item.heavenly_ring.1",
                EnumChatFormatting.WHITE + StatCollector
                    .translateToLocal("item.heavenly_ring_" + SUFFIX + ".type." + stack.getItemDamage())));
        String keyName = KeybindUtils.getKeyDisplayNameWithMouse(Minecraft.getMinecraft().gameSettings.keyBindUseItem);
        tooltip.add(
            EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                "uie.desc.item.heavenly_ring.2",
                EnumChatFormatting.GREEN + keyName + EnumChatFormatting.GRAY,
                EnumChatFormatting.AQUA.toString() + (stack.getItemDamage() + 1) + EnumChatFormatting.GRAY,
                EnumChatFormatting.AQUA.toString() + RING_COUNT + EnumChatFormatting.GRAY));
        if (Mods.NoHotbarNeeded.isLoaded()) {
            String nohotbarneededKeybind = KeybindUtils
                .getKeyDisplayNameWithMouse(KeyboardEventHandler.INSTANCE.keyBinding);
            tooltip.add(
                StatCollector
                    .translateToLocalFormatted("uie.desc.item.heavenly_ring.nohotbarneeded", nohotbarneededKeybind));
        }
        super.addInformation(stack, player, tooltip, p_77624_4_);
    }

    @Optional.Method(modid = "Baubles")
    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return BaubleType.RING;
    }

    @Optional.Method(modid = "Baubles")
    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (entity.worldObj.isRemote || !(entity instanceof EntityPlayer player)) return;
        if (player instanceof FakePlayer || player.capabilities.allowFlying) return;

        player.capabilities.allowFlying = true;
        player.sendPlayerAbilities();
    }

    @Optional.Method(modid = "Baubles")
    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase entity) {}

    @Optional.Method(modid = "Baubles")
    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer player)) return;
        if (player instanceof FakePlayer) return;

        if (!player.capabilities.isCreativeMode) {
            player.capabilities.allowFlying = false;
            player.capabilities.isFlying = false;
            player.sendPlayerAbilities();
        }
    }

    @Optional.Method(modid = "Baubles")
    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
        return true;
    }

    @Optional.Method(modid = "Baubles")
    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
        return true;
    }

    @Optional.Method(modid = "nohotbarneeded")
    @Override
    public void activateFromInventory(EntityPlayerMP playerMP, int slotIdx) {
        cycleWings(playerMP.inventory.getStackInSlot(slotIdx), playerMP.worldObj, playerMP);
    }

    public static Map<EntityPlayer, ItemStack> wingedPlayers = new HashMap<>();

    // This is just a number that ticks up every frame.
    public static int frameCount = 0;

    @SuppressWarnings("unused")
    @EventBusSubscriber(side = Side.CLIENT)
    public static class EventsClient {

        @EventBusSubscriber.Condition
        public static boolean shouldSubscribe() {
            return ItemConfig.heavenlyRing.enable
                && (!Mods.Baubles.isLoaded() || ItemConfig.heavenlyRing.enableInInventoryWithBaubles);
        }

        @SubscribeEvent
        public static void tickRender(TickEvent.RenderTickEvent event) {
            frameCount++;
        }

        @SubscribeEvent
        public static void onPlayerRender(RenderPlayerEvent.Pre event) {
            if (frameCount % 40 > 1) return;

            EntityPlayer player = event.entityPlayer;

            boolean hasRing = false;
            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                ItemStack stack = player.inventory.getStackInSlot(i);
                if (stack != null && stack.getItem() != null && stack.getItem() instanceof ItemHeavenlyRing) {
                    hasRing = true;
                    wingedPlayers.put(player, stack);
                    break;
                }
            }

            if (!hasRing) {
                wingedPlayers.remove(player);
            }
        }
    }

    @SuppressWarnings("unused")
    @EventBusSubscriber
    public static class EventsServer {

        @EventBusSubscriber.Condition
        public static boolean shouldSubscribe() {
            return ItemConfig.heavenlyRing.enable
                && (!Mods.Baubles.isLoaded() || ItemConfig.heavenlyRing.enableInInventoryWithBaubles);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END) return;

            EntityPlayer player = event.player;

            boolean hasRing = false;
            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                ItemStack stack = player.inventory.getStackInSlot(i);
                if (stack != null && stack.getItem() != null && stack.getItem() instanceof ItemHeavenlyRing) {
                    hasRing = true;
                    break;
                }
            }

            NBTTagCompound tag = player.getEntityData()
                .getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
            if (hasRing) {
                player.capabilities.allowFlying = true;
                tag.setBoolean("HasRingUIE", true);
                player.getEntityData()
                    .setTag(EntityPlayer.PERSISTED_NBT_TAG, tag);

                player.sendPlayerAbilities();
            } else if (!player.capabilities.isCreativeMode && tag.hasKey("HasRingUIE")) {
                player.capabilities.allowFlying = false;
                player.capabilities.isFlying = false;
                tag.removeTag("HasRingUIE");
                player.getEntityData()
                    .setTag(EntityPlayer.PERSISTED_NBT_TAG, tag);

                player.sendPlayerAbilities();
            }
        }
    }

    @EventBusSubscriber
    public static class EventsBothModes {

        @EventBusSubscriber.Condition
        public static boolean shouldSubscribe() {
            return ItemConfig.heavenlyRing.enable;
        }

        @SubscribeEvent
        public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
            event.player.sendPlayerAbilities();
        }
    }
}

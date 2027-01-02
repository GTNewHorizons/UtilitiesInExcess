package com.fouristhenumber.utilitiesinexcess.common.items;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.xonich.mc.nohotbarneeded.api.ActivatableFromInventoryServerSide;
import net.xonich.mc.nohotbarneeded.handlers.KeyboardEventHandler;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.factory.GuiFactories;
import com.cleanroommc.modularui.factory.PlayerInventoryGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.item.InvWrapper;
import com.cleanroommc.modularui.utils.item.ItemStackHandler;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.SlotGroupWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.slot.ItemSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.utils.KeybindUtils;

import cpw.mods.fml.common.Optional;

@Optional.Interface(
    iface = "net.xonich.mc.nohotbarneeded.api.ActivatableFromInventoryServerSide",
    modid = "nohotbarneeded")
public class ItemGoldenBag extends Item
    implements IGuiHolder<PlayerInventoryGuiData>, ActivatableFromInventoryServerSide {

    public ItemGoldenBag() {
        setUnlocalizedName("golden_bag");
        setTextureName("utilitiesinexcess:golden_bag");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (stack.stackSize > 1) {
            return stack;
        }

        if (!world.isRemote) {
            GuiFactories.playerInventory()
                .openFromMainHand(player);
        }

        return super.onItemRightClick(stack, world, player);
    }

    @Optional.Method(modid = "nohotbarneeded")
    @Override
    public void activateFromInventory(EntityPlayerMP playerMP, int slotIdx) {
        ItemStack stack = playerMP.inventory.getStackInSlot(slotIdx);
        if (stack == null || stack.stackSize > 1) {
            return;
        }

        GuiFactories.playerInventory()
            .openFromPlayerInventory(playerMP, slotIdx);
    }

    @Optional.Method(modid = "nohotbarneeded")
    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean p_77624_4_) {
        String nohotbarneededKeybind = KeybindUtils
            .getKeyDisplayNameWithMouse(KeyboardEventHandler.INSTANCE.keyBinding);
        tooltip.add(
            StatCollector.translateToLocalFormatted("uie.desc.item.golden_bag.nohotbarneeded", nohotbarneededKeybind));
    }

    @Override
    public ModularPanel buildUI(PlayerInventoryGuiData data, PanelSyncManager syncManager, UISettings settings) {
        final int panelHeight = 220;
        final ModularPanel panel = ModularPanel.defaultPanel("golden_bag", 176, panelHeight);
        final ItemStack usedItem = data.getUsedItemStack();
        final EntityPlayer player = data.getPlayer();
        settings.canInteractWith(
            currentPlayer -> currentPlayer == player && usedItem != null
                && usedItem.getItem() == this
                && ItemStack.areItemStacksEqual(data.getUsedItemStack(), usedItem));

        int inventorySize = 54;
        ItemStackHandler inventoryHandler = new ItemStackHandler(inventorySize) {

            @Override
            protected void onContentsChanged(int slot) {
                saveBagContents(this, usedItem, data, player);
            }
        };

        InvWrapper playerInventory = new InvWrapper(player.inventory) {

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (slot == data.getSlotIndex()) {
                    return null;
                }

                return super.extractItem(slot, amount, simulate);
            }
        };

        if (!player.worldObj.isRemote) {
            if (usedItem.hasTagCompound()) {
                inventoryHandler.deserializeNBT(usedItem.getTagCompound());
            }
        }

        syncManager.addCloseListener(closingPlayer -> saveBagContents(inventoryHandler, usedItem, data, closingPlayer));

        syncManager.registerSlotGroup("golden_bag_items", inventorySize);

        panel.child(
            Flow.column()
                .marginLeft(7)
                .marginTop(5)
                .coverChildren()
                .child(
                    IKey.lang("item.golden_bag.name")
                        .asWidget()
                        .left(0))
                .child(buildBagSlotGroup(inventoryHandler, usedItem, data, player).marginTop(3))
                .child(buildPlayerInventorySlotGroup(playerInventory).marginTop(12))
                .child(buildPlayerHotbarSlotGroup(playerInventory).marginTop(4)));
        return panel;
    }

    private static void saveBagContents(ItemStackHandler inventoryHandler, ItemStack usedItem,
        PlayerInventoryGuiData data, EntityPlayer player) {
        ItemStack currentItem = data.getUsedItemStack();
        if (player.worldObj.isRemote || usedItem == null || !ItemStack.areItemStacksEqual(currentItem, usedItem)) {
            return;
        }

        NBTTagCompound bagData = inventoryHandler.serializeNBT();
        preserveDisplayTag(bagData, currentItem);
        currentItem.setTagCompound(bagData);
        if (currentItem != usedItem) {
            NBTTagCompound usedItemData = (NBTTagCompound) bagData.copy();
            preserveDisplayTag(usedItemData, usedItem);
            usedItem.setTagCompound(usedItemData);
        }
    }

    private static void preserveDisplayTag(NBTTagCompound bagData, ItemStack stack) {
        NBTTagCompound oldTag = stack.getTagCompound();
        if (oldTag != null && oldTag.hasKey("display")) {
            bagData.setTag("display", oldTag.getTag("display"));
        }
    }

    @Override
    public ModularScreen createScreen(PlayerInventoryGuiData data, ModularPanel mainPanel) {
        return new ModularScreen(UtilitiesInExcess.MODID, mainPanel);
    }

    private static SlotGroupWidget buildBagSlotGroup(ItemStackHandler inventoryHandler, ItemStack usedItem,
        PlayerInventoryGuiData data, EntityPlayer player) {
        return SlotGroupWidget.builder()
            .row("IIIIIIIII")
            .row("IIIIIIIII")
            .row("IIIIIIIII")
            .row("IIIIIIIII")
            .row("IIIIIIIII")
            .row("IIIIIIIII")
            .key(
                'I',
                index -> new ItemSlot().slot(
                    new ModularSlot(inventoryHandler, index).slotGroup("golden_bag_items")
                        .changeListener((w, x, y, z) -> saveBagContents(inventoryHandler, usedItem, data, player))
                        // Don't allow placing the bag inside itself
                        .filter(stack -> !(stack.getItem() instanceof ItemGoldenBag))))
            .build();
    }

    private static SlotGroupWidget buildPlayerInventorySlotGroup(InvWrapper playerInventory) {
        return SlotGroupWidget.builder()
            .row("PPPPPPPPP")
            .row("PPPPPPPPP")
            .row("PPPPPPPPP")
            .key('P', i -> new ItemSlot().slot(new ModularSlot(playerInventory, 9 + i).slotGroup("player_inventory")))
            .build();
    }

    private static SlotGroupWidget buildPlayerHotbarSlotGroup(InvWrapper playerInventory) {
        return SlotGroupWidget.builder()
            .row("HHHHHHHHH")
            .key('H', i -> new ItemSlot().slot(new ModularSlot(playerInventory, i).slotGroup("player_inventory")))
            .build();
    }
}

package com.fouristhenumber.utilitiesinexcess.common.items;

import java.util.List;
import java.util.Objects;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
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

    private static final int BAG_SIZE = 54;

    public ItemGoldenBag() {
        setUnlocalizedName("golden_bag");
        setTextureName("utilitiesinexcess:golden_bag");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            GuiFactories.playerInventory()
                .openFromMainHand(player);
        }

        return super.onItemRightClick(stack, world, player);
    }

    @Optional.Method(modid = "nohotbarneeded")
    @Override
    public void activateFromInventory(EntityPlayerMP playerMP, int slotIdx) {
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
        final EntityPlayer player = data.getPlayer();
        final BagInventory inventoryHandler = new BagInventory(data);

        settings.canInteractWith(p -> p == player && inventoryHandler.bagInPlace());

        InvWrapper playerInventory = new InvWrapper(player.inventory) {

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (slot == data.getSlotIndex()) {
                    return null;
                }

                return super.extractItem(slot, amount, simulate);
            }
        };

        syncManager.registerSlotGroup("golden_bag_items", BAG_SIZE);

        panel.child(
            Flow.column()
                .marginLeft(7)
                .marginTop(5)
                .coverChildren()
                .child(
                    IKey.lang("item.golden_bag.name")
                        .asWidget()
                        .left(0))
                .child(buildBagSlotGroup(inventoryHandler).marginTop(3))
                .child(buildPlayerInventorySlotGroup(playerInventory).marginTop(12))
                .child(buildPlayerHotbarSlotGroup(playerInventory).marginTop(4)));
        return panel;
    }

    @Override
    public ModularScreen createScreen(PlayerInventoryGuiData data, ModularPanel mainPanel) {
        return new ModularScreen(UtilitiesInExcess.MODID, mainPanel);
    }

    /**
     * The bag's contents while its GUI is open. Every change gets written back to the bag's NBT, as its
     * {@code Items} and {@code Size} tags. The rest of the bag's tag (an anvil name, lore, other mods' data) is
     * left alone.
     * <p>
     * The bag can leave its slot while the GUI is still open (dropped, or the player died), and another bag can
     * end up in that slot. On the server this only moves items while the slot holds a golden bag whose contents
     * are exactly what it last wrote. Otherwise items could be taken out here while the bag on the ground keeps
     * them.
     */
    private static final class BagInventory extends ItemStackHandler {

        private static final String ITEMS = "Items";
        private static final String SIZE = "Size";

        private final PlayerInventoryGuiData data;
        private final boolean server;
        private NBTBase writtenItems;
        private NBTBase writtenSize;

        private BagInventory(PlayerInventoryGuiData data) {
            super(BAG_SIZE);
            this.data = data;
            this.server = !data.getPlayer().worldObj.isRemote;
            ItemStack bag = data.getUsedItemStack();
            NBTTagCompound tag = bag == null ? null : bag.getTagCompound();
            if (tag != null) {
                writtenItems = tag.getTag(ITEMS);
                writtenSize = tag.getTag(SIZE);
                if (server) deserializeNBT(tag);
            }
        }

        private boolean bagInPlace() {
            if (!server) return true;
            ItemStack bag = data.getUsedItemStack();
            if (bag == null || !(bag.getItem() instanceof ItemGoldenBag)
                || !data.getPlayer()
                    .isEntityAlive()) {
                return false;
            }
            NBTTagCompound tag = bag.getTagCompound();
            NBTBase items = tag == null ? null : tag.getTag(ITEMS);
            NBTBase size = tag == null ? null : tag.getTag(SIZE);
            return Objects.equals(items, writtenItems) && Objects.equals(size, writtenSize);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return bagInPlace() ? super.extractItem(slot, amount, simulate) : null;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return bagInPlace() ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return bagInPlace() && super.isItemValid(slot, stack);
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (bagInPlace()) super.setStackInSlot(slot, stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (!bagInPlace()) return;
            ItemStack bag = data.getUsedItemStack();
            if (bag == null) return;
            NBTTagCompound contents = serializeNBT();
            writtenItems = contents.getTag(ITEMS);
            writtenSize = contents.getTag(SIZE);
            if (!bag.hasTagCompound()) bag.setTagCompound(new NBTTagCompound());
            NBTTagCompound tag = bag.getTagCompound();
            tag.setTag(ITEMS, writtenItems);
            tag.setTag(SIZE, writtenSize);
        }
    }

    private static SlotGroupWidget buildBagSlotGroup(ItemStackHandler inventoryHandler) {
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

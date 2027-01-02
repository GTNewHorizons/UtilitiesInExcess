package com.fouristhenumber.utilitiesinexcess.common.items;

import static com.fouristhenumber.utilitiesinexcess.transfer.upgrade.AdvancedFilterMode.getAdvFilterMode;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import org.apache.commons.io.output.CountingOutputStream;
import org.apache.commons.io.output.NullOutputStream;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.GuiTextures;
import com.cleanroommc.modularui.factory.GuiFactories;
import com.cleanroommc.modularui.factory.PlayerInventoryGuiData;
import com.cleanroommc.modularui.factory.inventory.InventoryTypes;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.MouseData;
import com.cleanroommc.modularui.utils.item.IItemHandler;
import com.cleanroommc.modularui.utils.item.InvWrapper;
import com.cleanroommc.modularui.value.StringValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.PhantomItemSlotSH;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.cleanroommc.modularui.widgets.slot.PhantomItemSlot;
import com.cleanroommc.modularui.widgets.slot.SlotGroup;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.network.PacketHandler;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketSetFrequency;
import com.fouristhenumber.utilitiesinexcess.transfer.upgrade.AdvancedFilterMode;
import com.fouristhenumber.utilitiesinexcess.transfer.upgrade.TransferUpgrade;
import com.fouristhenumber.utilitiesinexcess.utils.ItemStackInventory;
import com.fouristhenumber.utilitiesinexcess.utils.ItemStackInventoryContainer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemTransferUpgrade extends Item
    implements IGuiHolder<PlayerInventoryGuiData>, ItemStackInventoryContainer {

    public enum FilterMode {

        INVERTED("Inverted"),
        FUZZYNBT("Fuzzy - Ignores NBT"),
        FUZZYMETA("Fuzzy - Ignores Metadata");

        private final String label;

        FilterMode(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public static boolean isInverted(ItemStack stack) {
            if (stack.stackTagCompound != null && stack.stackTagCompound.hasKey("Mode")) {
                int mode = stack.stackTagCompound.getInteger("Mode");
                return (mode & (1 << INVERTED.ordinal())) != 0;
            }
            return false;
        }

        public static boolean isInverted(int mode) {
            return (mode & (1 << INVERTED.ordinal())) != 0;
        }

        public static boolean isIgnoringMeta(ItemStack stack) {
            if (stack.stackTagCompound != null && stack.stackTagCompound.hasKey("Mode")) {
                int mode = stack.stackTagCompound.getInteger("Mode");
                return (mode & (1 << FUZZYMETA.ordinal())) != 0;
            }
            return false;
        }

        public static boolean isIgnoringMeta(int mode) {
            return (mode & (1 << FUZZYMETA.ordinal())) != 0;
        }

        public static boolean isIgnoringNBT(ItemStack stack) {
            if (stack.stackTagCompound != null && stack.stackTagCompound.hasKey("Mode")) {
                int mode = stack.stackTagCompound.getInteger("Mode");
                return (mode & (1 << FUZZYNBT.ordinal())) != 0;
            }
            return false;
        }

        public static boolean isIgnoringNBT(int mode) {
            return (mode & (1 << FUZZYNBT.ordinal())) != 0;
        }

        public static int getModesFromStack(ItemStack stack) {
            if (stack.stackTagCompound != null && stack.stackTagCompound.hasKey("Mode")) {
                return stack.stackTagCompound.getInteger("Mode");
            }
            return 0;
        }

    }

    public static final int MAX_FILTER_DEPTH = 3;
    private static final int MAX_FILTER_ENTRY_BYTES = 16 * 1024;

    private static final IIcon[] ICONS = new IIcon[TransferUpgrade.VALUES.length];

    public ItemTransferUpgrade() {
        setUnlocalizedName("transfer_upgrade");
        setHasSubtypes(true);
    }

    public String getInventoryName() {
        return "gui.title.filter.name";
    }

    @Override
    public IIcon getIconFromDamage(int meta) {
        return ICONS[Math.max(0, Math.min(meta, ICONS.length - 1))];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName(stack) + "_" + TransferUpgrade.VALUES[stack.getItemDamage()].getName();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister register) {
        for (TransferUpgrade upgrade : TransferUpgrade.VALUES) {
            ICONS[upgrade.ordinal()] = register
                .registerIcon(UtilitiesInExcess.MODID + ":transfer_upgrade_" + upgrade.getName());
        }
    }

    @Override
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> items) {
        for (TransferUpgrade upgrade : TransferUpgrade.VALUES) {
            items.add(new ItemStack(item, 1, upgrade.ordinal()));
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            TransferUpgrade upgrade = TransferUpgrade.getUpgrade(stack);
            if (upgrade == TransferUpgrade.FILTER || upgrade == TransferUpgrade.ENDER_TRANSMITTER
                || upgrade == TransferUpgrade.ENDER_RECEIVER) // SERVER side only
            {
                GuiFactories.playerInventory()
                    .open(player, InventoryTypes.PLAYER, player.inventory.currentItem);
            } else if (upgrade == TransferUpgrade.ADV_FILTER) {
                AdvancedFilterMode mode;
                if (player.isSneaking()) {
                    mode = cycleAdvancedFilter(stack, false);
                } else {
                    mode = cycleAdvancedFilter(stack, true);
                }
                player.addChatMessage(new ChatComponentText("Filter Mode: " + mode.getLabel()));
            }
        }
        return stack;
    }

    private AdvancedFilterMode cycleAdvancedFilter(ItemStack stack, boolean up) {
        if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
        }
        if (!stack.stackTagCompound.hasKey("AdvMode")) {
            stack.stackTagCompound.setByte("AdvMode", (byte) 0);
        }
        int modeCount = AdvancedFilterMode.values().length;
        int current = stack.stackTagCompound.getByte("AdvMode");
        int next = up ? (current + 1) % modeCount : (current + modeCount - 1) % modeCount;
        stack.stackTagCompound.setByte("AdvMode", (byte) next);
        return AdvancedFilterMode.values()[next];
    }

    @Override
    public ModularPanel buildUI(PlayerInventoryGuiData data, PanelSyncManager syncManager, UISettings settings) {
        if (TransferUpgrade.getUpgrade(data.getUsedItemStack()) == TransferUpgrade.FILTER) {
            return buildFilterUI(data, syncManager, settings);
        }
        return buildWirelessUI(data, syncManager, settings);
    }

    private ModularPanel buildFilterUI(PlayerInventoryGuiData data, PanelSyncManager syncManager, UISettings settings) {
        ModularPanel panel = new ModularPanel("panel").height(125);
        panel.bindPlayerInventory();

        int usedSlot = data.getSlotIndex();
        ItemStack heldStack = data.getUsedItemStack();
        EntityPlayer openingPlayer = data.getPlayer();
        settings.canInteractWith(
            player -> player == openingPlayer
                && ItemStack.areItemStacksEqual(player.inventory.getStackInSlot(usedSlot), heldStack));

        if (data.getInventoryType() == InventoryTypes.PLAYER) {
            syncManager.bindPlayerInventory(
                data.getPlayer(),
                (inv, index) -> index == usedSlot ? new ModularSlot(inv, index).accessibility(false, false)
                    : new ModularSlot(inv, index));
        }

        SlotGroup filterGroup = new SlotGroup("filter_slots", 1);
        ItemStackInventory itemInventory = new ItemStackInventory(heldStack, getInventorySize(), 1);

        IItemHandler handler = new InvWrapper(itemInventory);

        panel.child(
            IKey.str(StatCollector.translateToLocal(getInventoryName()))
                .asWidget()
                .marginLeft(5)
                .marginRight(5)
                .marginTop(5)
                .marginBottom(-15));

        Flow flow = Flow.row()
            .size(18 * 9, 18)
            .horizontalCenter()
            .marginTop(16);

        for (int i = 0; i < this.getInventorySize(); i++) {
            flow.child(
                new FilterPhantomItemSlot(itemInventory).slot(
                    new ModularSlot(handler, i).slotGroup(filterGroup)
                        .filter(stack -> fitsFilterDepth(stack, MAX_FILTER_DEPTH - 1) && fitsEntrySize(stack))));
        }

        panel.child(flow);
        syncManager.addCloseListener(player -> itemInventory.writeInventoryToStack(player, usedSlot, heldStack));

        return panel;
    }

    private static class FilterPhantomItemSlot extends PhantomItemSlot {

        private final ItemStackInventory inventory;

        private FilterPhantomItemSlot(ItemStackInventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public PhantomItemSlot slot(ModularSlot slot) {
            return syncHandler(new PhantomItemSlotSH(slot) {

                @Override
                protected void phantomClick(MouseData mouseData, ItemStack cursorStack) {
                    inventory.setAllowReplacingFilledSlots(!mouseData.shift);
                    try {
                        super.phantomClick(mouseData, cursorStack);
                    } finally {
                        inventory.setAllowReplacingFilledSlots(false);
                    }
                }
            });
        }
    }

    private static boolean fitsFilterDepth(ItemStack stack, int levels) {
        if (!(stack.getItem() instanceof ItemTransferUpgrade)
            || TransferUpgrade.getUpgrade(stack) != TransferUpgrade.FILTER) {
            return true;
        }
        if (levels <= 0) return false;

        List<ItemStack> contents = ItemStackInventory.getInventoryContentsFromStack(stack);
        if (contents == null) return true;
        for (ItemStack child : contents) {
            if (!fitsFilterDepth(child, levels - 1)) return false;
        }
        return true;
    }

    private static boolean fitsEntrySize(ItemStack stack) {
        if (!stack.hasTagCompound()) return true;
        CountingOutputStream counter = new CountingOutputStream(NullOutputStream.NULL_OUTPUT_STREAM);
        try {
            CompressedStreamTools.write(stack.getTagCompound(), new DataOutputStream(counter));
        } catch (IOException e) {
            return false;
        }
        return counter.getByteCount() <= MAX_FILTER_ENTRY_BYTES;
    }

    private ModularPanel buildWirelessUI(PlayerInventoryGuiData data, PanelSyncManager syncManager,
        UISettings settings) {
        ModularPanel panel = new ModularPanel("panel").height(125);
        panel.size(175, 50);
        Flow flow = Flow.row()
            .width(160)
            .height(18)
            .center();
        flow.child(
            IKey.str("Frequency:")
                .asWidget());

        int usedSlot = data.getSlotIndex();
        ItemStack heldItem = data.getUsedItemStack();

        String initValue = "";
        if (heldItem != null && heldItem.hasTagCompound()) {
            if (heldItem.getTagCompound()
                .hasKey("Frequency")) {
                initValue = heldItem.getTagCompound()
                    .getString("Frequency");
            }
        }

        StringValue stringValue = new StringValue(initValue);

        TextFieldWidget frequencyBox = new TextFieldWidget().width(80)
            .value(stringValue);

        flow.child(frequencyBox);
        ButtonWidget<?> buttonWidget = new ButtonWidget<>();
        flow.child(
            buttonWidget.overlay(GuiTextures.CHECKMARK)
                .onMousePressed(mouseButton -> {
                    if (mouseButton != 0 && mouseButton != 1) {
                        return false;
                    }

                    buttonWidget.playClickSound();
                    PacketHandler.INSTANCE.sendToServer(new PacketSetFrequency(frequencyBox.getText(), usedSlot));
                    return true;
                }));
        flow.childPadding(2);
        panel.child(flow);
        return panel;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModularScreen createScreen(PlayerInventoryGuiData data, ModularPanel mainPanel) {
        return new ModularScreen(UtilitiesInExcess.MODID, mainPanel);
    }

    @Override
    public int getInventorySize() {
        return ItemStackInventory.MAX_STORED_ENTRIES;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        addInformationHelper(stack, list, "", true, 0);
    }

    public void addInformationHelper(ItemStack stack, List list, String indent, boolean root) {
        addInformationHelper(stack, list, indent, root, 0);
    }

    @SuppressWarnings("unchecked")
    private void addInformationHelper(ItemStack stack, List list, String indent, boolean root, int depth) {
        if (stack == null || stack.getItem() == null || depth >= MAX_FILTER_DEPTH) return;
        if (TransferUpgrade.getUpgrade(stack) == TransferUpgrade.FILTER) {
            if (stack.hasTagCompound()) {
                int filterMode = FilterMode.getModesFromStack(stack);
                if (filterMode != 0) {
                    for (int i = 0; i < 3; i++) {
                        if ((filterMode & (1 << i)) != 0) {
                            if (root) {
                                list.add(indent + FilterMode.values()[i].getLabel());
                            } else {
                                list.add(indent + "  " + FilterMode.values()[i].getLabel());
                            }
                        }
                    }
                    if (!root) {
                        indent += "  ";
                    }
                }

                if (stack.stackTagCompound.hasKey("Items")) {
                    NBTTagList tagList = stack.stackTagCompound.getTagList("Items", 10);
                    int count = Math.min(tagList.tagCount(), getInventorySize());
                    for (int i = 0; i < count; i++) {
                        NBTTagCompound itemTag = tagList.getCompoundTagAt(i);
                        ItemStack filteredStack = ItemStack.loadItemStackFromNBT(itemTag);
                        if (filteredStack == null || filteredStack.getItem() == null) continue;
                        if (filteredStack.getItem() instanceof ItemTransferUpgrade) {
                            if (filteredStack.getItemDamage() == TransferUpgrade.FILTER.ordinal()) {
                                list.add(indent + "  Item Filter");
                                addInformationHelper(filteredStack, list, indent + "  ", false, depth + 1);
                            } else if (filteredStack.getItemDamage() == TransferUpgrade.ADV_FILTER.ordinal()) {
                                int advMode = getAdvFilterMode(filteredStack);
                                if (advMode >= 0 && advMode < AdvancedFilterMode.values().length) {
                                    list.add(
                                        indent + "  AdvancedFilter: "
                                            + AdvancedFilterMode.values()[advMode].getLabel());
                                }
                            }
                        } else {
                            list.add(indent + "  " + filteredStack.getDisplayName());
                        }
                    }
                }
            }
        } else if (TransferUpgrade.getUpgrade(stack) == TransferUpgrade.ADV_FILTER) {
            if (stack.hasTagCompound()) {
                if (stack.stackTagCompound.hasKey("AdvMode")) {
                    byte advFilterMode = stack.stackTagCompound.getByte("AdvMode");
                    if (advFilterMode >= 0 && advFilterMode < AdvancedFilterMode.values().length) {
                        list.add(AdvancedFilterMode.values()[advFilterMode].getLabel());
                        list.add(AdvancedFilterMode.values()[advFilterMode].getDescription());
                    }
                }
            }
        } else if (TransferUpgrade.getUpgrade(stack) == TransferUpgrade.ENDER_RECEIVER
            || TransferUpgrade.getUpgrade(stack) == TransferUpgrade.ENDER_TRANSMITTER) {
                if (stack.hasTagCompound()) {
                    if (stack.stackTagCompound.hasKey("Frequency")) {
                        list.add(stack.stackTagCompound.getString("Frequency"));
                    }
                }
            }
    }
}

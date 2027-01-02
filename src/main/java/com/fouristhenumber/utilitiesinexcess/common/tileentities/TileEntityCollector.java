package com.fouristhenumber.utilitiesinexcess.common.tileentities;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.item.IItemHandler;
import com.cleanroommc.modularui.utils.item.InvWrapper;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.slot.ItemSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import com.cleanroommc.modularui.widgets.slot.SlotGroup;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemTransferUpgrade;
import com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic.FilterPipeLogic;
import com.fouristhenumber.utilitiesinexcess.transfer.upgrade.AdvancedFilterMode;
import com.fouristhenumber.utilitiesinexcess.transfer.upgrade.TransferUpgrade;
import com.fouristhenumber.utilitiesinexcess.utils.filter.ItemFilter;
import com.gtnewhorizon.gtnhlib.capability.item.ItemSink;
import com.gtnewhorizon.gtnhlib.item.InsertionItemStack;
import com.gtnewhorizon.gtnhlib.util.ItemUtil;

public class TileEntityCollector extends TileEntity implements IGuiHolder<PosGuiData>, ISidedInventory {

    private static final Set<TileEntityCollector> LOADED_COLLECTORS = Collections
        .newSetFromMap(new IdentityHashMap<>());
    private ItemStack filter;
    private ItemFilter parsedFilter;
    private boolean filterParsed;
    private int itemScanTimer;

    private boolean showBorder = false;
    public int borderTimer = 0;
    public Map<Integer, Vec3> itemPositions = new HashMap<>();
    private float range = 4f;

    public float getRange() {
        return range;
    }

    public static Iterable<TileEntityCollector> getLoadedCollectors() {
        return LOADED_COLLECTORS;
    }

    public void stopCollecting() {
        LOADED_COLLECTORS.remove(this);
    }

    @Override
    public void validate() {
        super.validate();
        if (!worldObj.isRemote) LOADED_COLLECTORS.add(this);
    }

    @Override
    public void invalidate() {
        stopCollecting();
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        stopCollecting();
        super.onChunkUnload();
    }

    public void incrementSize(EntityPlayer player) {
        if (player.isSneaking()) {

            range -= 0.5f;
            if (range == 0f) range = 4f;
        } else {
            range += 0.5f;
            if (range > 4f) range = 0.5f;
        }
    }

    public void showBorderFor(int ticks) {
        this.showBorder = true;
        this.borderTimer = ticks;
    }

    @Override
    public void updateEntity() {
        AxisAlignedBB area = getRadiusAABB();
        if (worldObj.isRemote) {
            updateClientEffects(area);
        } else if (++itemScanTimer >= 10) {
            itemScanTimer = 0;
            for (EntityItem item : worldObj.getEntitiesWithinAABB(EntityItem.class, area)) {
                tryCollect(item);
            }
        }
    }

    private void updateClientEffects(AxisAlignedBB area) {
        if (borderTimer > 0 && --borderTimer <= 0) {
            showBorder = false;
        }

        itemPositions.clear();

        for (EntityItem item : worldObj.getEntitiesWithinAABB(EntityItem.class, area)) {

            if (item.isDead) {
                continue;
            }

            if (!matchesFilter(item.getEntityItem())) {
                continue;
            }

            itemPositions.put(item.getEntityId(), Vec3.createVectorHelper(item.posX, item.posY + 0.25, item.posZ));
        }
    }

    public boolean isInRange(EntityItem item) {
        return !isInvalid() && worldObj == item.worldObj
            && getRadiusAABB().isVecInside(Vec3.createVectorHelper(item.posX, item.posY, item.posZ));
    }

    public boolean tryCollect(EntityItem item) {
        if (worldObj.isRemote || item.isDead || !isInRange(item)) return false;

        ItemStack stack = item.getEntityItem();
        if (!matchesFilter(stack)) return false;

        ForgeDirection facing = switch (worldObj.getBlockMetadata(xCoord, yCoord, zCoord)) {
            case 0 -> ForgeDirection.UP;
            case 1 -> ForgeDirection.DOWN;
            default -> ForgeDirection.getOrientation(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
        };
        ForgeDirection outputDirection = facing.getOpposite();
        int outputX = xCoord + outputDirection.offsetX;
        int outputY = yCoord + outputDirection.offsetY;
        int outputZ = zCoord + outputDirection.offsetZ;
        if (!worldObj.blockExists(outputX, outputY, outputZ)) return false;
        TileEntity te = worldObj.getTileEntity(outputX, outputY, outputZ);
        if (!(te instanceof IInventory chest)) {
            return false;
        }

        ItemSink sink = ItemUtil.getItemSink(chest, facing);
        if (sink == null) {
            return false;
        }

        int leftover = sink.store(new InsertionItemStack(stack));
        if (leftover <= 0) {
            stack.stackSize = 0;
            item.setDead();
            return true;
        }
        stack.stackSize = leftover;
        return false;
    }

    private boolean matchesFilter(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        if (filter == null) return true;

        if (TransferUpgrade.getUpgrade(filter) == TransferUpgrade.ADV_FILTER) {
            int mode = AdvancedFilterMode.getAdvFilterMode(filter);
            if (mode < 0 || mode >= AdvancedFilterMode.values().length) return false;
            boolean matches = AdvancedFilterMode.values()[mode].matches(stack);
            return ItemTransferUpgrade.FilterMode.isInverted(filter) != matches;
        }

        if (!filterParsed) {
            parsedFilter = new ItemFilter();
            FilterPipeLogic.parseFilterItem(parsedFilter, filter, 0);
            filterParsed = true;
        }
        return parsedFilter.matches(stack);
    }

    private AxisAlignedBB getRadiusAABB() {
        return AxisAlignedBB.getBoundingBox(
            xCoord - range,
            yCoord - range,
            zCoord - range,
            xCoord + range + 1,
            yCoord + range + 1,
            zCoord + range + 1);
    }

    public boolean showBorder() {
        return showBorder;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        range = compound.getFloat("range");
        String filterKey = compound.hasKey("filter") ? "filter" : "Filter";
        filter = compound.hasKey(filterKey) ? ItemStack.loadItemStackFromNBT(compound.getCompoundTag(filterKey)) : null;
        filterParsed = false;
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setFloat("range", range);
        if (filter != null) compound.setTag("filter", filter.writeToNBT(new NBTTagCompound()));
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setFloat("range", range);
        if (filter != null) tag.setTag("filter", filter.writeToNBT(new NBTTagCompound()));
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        range = pkt.func_148857_g()
            .getFloat("range");
        NBTTagCompound tag = pkt.func_148857_g();
        filter = tag.hasKey("filter") ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("filter")) : null;
        filterParsed = false;
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        SlotGroup slots = new SlotGroup("collector", 1);
        ModularPanel panel = new ModularPanel("collector");
        panel.bindPlayerInventory();
        panel.child(
            IKey.lang("uie.gui.title.collector")
                .asWidget()
                .marginLeft(5)
                .marginTop(5));

        IItemHandler handler = new InvWrapper(this);
        panel.child(
            new ItemSlot().slot(new ModularSlot(handler, 0).slotGroup(slots))
                .horizontalCenter()
                .top(30));
        return panel;
    }

    @Override
    public ModularScreen createScreen(PosGuiData data, ModularPanel mainPanel) {
        return new ModularScreen(UtilitiesInExcess.MODID, mainPanel);
    }

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot == 0 ? filter : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (slot != 0 || filter == null) return null;
        if (filter.stackSize <= amount) {
            ItemStack result = filter;
            filter = null;
            markDirty();
            return result;
        }
        ItemStack result = filter.splitStack(amount);
        if (filter.stackSize == 0) filter = null;
        markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (slot != 0) return null;
        ItemStack result = filter;
        filter = null;
        return result;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot != 0) return;
        filter = stack;
        if (filter != null && filter.stackSize > 1) filter.stackSize = 1;
        filterParsed = false;
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "uie.gui.title.collector";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return true;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= 64;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == 0 && stack != null
            && stack.getItem() instanceof ItemTransferUpgrade
            && (TransferUpgrade.getUpgrade(stack) == TransferUpgrade.FILTER
                || TransferUpgrade.getUpgrade(stack) == TransferUpgrade.ADV_FILTER);
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return new int[] { 0 };
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return false;
    }
}

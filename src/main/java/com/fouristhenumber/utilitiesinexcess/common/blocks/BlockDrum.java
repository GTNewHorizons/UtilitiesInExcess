package com.fouristhenumber.utilitiesinexcess.common.blocks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

import org.jetbrains.annotations.Nullable;

import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntityDrum;
import com.fouristhenumber.utilitiesinexcess.utils.FluidColorCache;
import com.gtnewhorizon.gtnhlib.chat.customcomponents.ChatComponentFluid;
import com.gtnewhorizon.gtnhlib.chat.customcomponents.ChatComponentFluidName;
import com.gtnewhorizon.gtnhlib.client.model.ModelISBRH;
import com.gtnewhorizon.gtnhlib.client.model.color.IBlockColor;
import com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockDrum extends BlockContainer implements IBlockColor {

    final int capacity;

    public BlockDrum(int capacity, String blockname) {
        super(Material.iron);
        this.capacity = capacity;
        setBlockName(blockname);
        this.setHardness(1.5F);
        this.setHarvestLevel("pickaxe", 1);
        setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 1F, 0.875F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityDrum(capacity);
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityDrum drum)) {
            return false;
        }

        ItemStack heldItem = player.getCurrentEquippedItem();

        if (heldItem != null) {
            // weird modded containers like universal cells
            if (heldItem.getItem() instanceof IFluidContainerItem item) {
                return handleIFluidContainerItem(drum, player, item, heldItem);
            }
            // fixed size containers
            if (FluidContainerRegistry.isFilledContainer(heldItem)) {
                return handleFilledRegistryContainer(drum, player, heldItem);
            }
            // empty containers
            if (FluidContainerRegistry.isEmptyContainer(heldItem)) {
                return handleEmptyRegistryContainer(drum, player, heldItem);
            }
        }

        FluidStack fluid = drum.tank.getFluid();
        player.addChatMessage(
            new ChatComponentTranslation(
                "uie.desc.tile.drum.value",
                fluid == null ? new ChatComponentTranslation("uie.desc.tile.drum.empty")
                    : new ChatComponentFluidName(fluid),
                new ChatComponentFluid(fluid == null ? 0 : fluid.amount),
                new ChatComponentFluid(capacity)));

        return false;
    }

    private boolean handleIFluidContainerItem(TileEntityDrum drum, EntityPlayer player, IFluidContainerItem heldItem,
        ItemStack heldItemStack) {
        // Cells don't allow draining while stacked, so needs some jank
        ItemStack stack = heldItemStack;
        if (heldItemStack.stackSize > 1) {
            stack = heldItemStack.copy();
            stack.stackSize = 1;
        }

        FluidStack containerFluid = heldItem.getFluid(stack);

        if (containerFluid != null && containerFluid.amount > 0) {
            int accepted = drum.fill(ForgeDirection.UP, containerFluid, false);
            if (accepted <= 0) return false;

            FluidStack toTransfer = containerFluid.copy();
            toTransfer.amount = accepted;

            FluidStack drained = heldItem.drain(stack, accepted, false);
            if (drained == null || drained.amount != accepted) return false;

            if (!player.capabilities.isCreativeMode) {
                heldItem.drain(stack, accepted, true);
            }
            if (heldItemStack.stackSize > 1) {
                giveResultStack(player, heldItemStack, stack);
            }
            drum.fill(ForgeDirection.UP, toTransfer, true);

        } else {
            FluidStack inTank = drum.tank.getFluid();
            if (inTank == null || inTank.amount <= 0) return false;

            FluidStack simDrain = drum.drain(ForgeDirection.UP, heldItem.getCapacity(heldItemStack), false);
            if (simDrain == null || simDrain.amount <= 0) return false;

            int accepted = heldItem.fill(heldItemStack, simDrain, false);
            if (accepted <= 0) return false;

            FluidStack toTransfer = simDrain.copy();
            toTransfer.amount = accepted;

            drum.drain(ForgeDirection.UP, accepted, true);
            if (!player.capabilities.isCreativeMode) {
                heldItem.fill(stack, toTransfer, true);
                if (heldItemStack.stackSize > 1) {
                    giveResultStack(player, heldItemStack, stack);
                }
            }
        }
        return true;
    }

    private boolean handleFilledRegistryContainer(TileEntityDrum drum, EntityPlayer player, ItemStack heldItem) {
        FluidStack containerFluid = FluidContainerRegistry.getFluidForFilledItem(heldItem);
        if (containerFluid == null) return false;

        int accepted = drum.fill(ForgeDirection.UP, containerFluid, false);
        if (accepted != containerFluid.amount) return false;

        if (!player.capabilities.isCreativeMode) {
            ItemStack emptyContainer = FluidContainerRegistry.drainFluidContainer(heldItem);
            if (emptyContainer == null) return false;

            giveResultStack(player, heldItem, emptyContainer);
        }

        drum.fill(ForgeDirection.UP, containerFluid, true);

        return true;
    }

    private boolean handleEmptyRegistryContainer(TileEntityDrum drum, EntityPlayer player, ItemStack heldItem) {
        FluidStack inTank = drum.tank.getFluid();
        if (inTank == null || inTank.amount <= 0) return false;

        int containerCapacity = FluidContainerRegistry.getContainerCapacity(inTank, heldItem);
        if (containerCapacity <= 0) return false;

        FluidStack simDrain = drum.drain(ForgeDirection.UP, containerCapacity, false);
        if (simDrain == null || simDrain.amount < containerCapacity) return false;

        ItemStack filledContainer = FluidContainerRegistry.fillFluidContainer(simDrain, heldItem);
        if (filledContainer == null) return false;

        drum.drain(ForgeDirection.UP, simDrain.amount, true);

        if (!player.capabilities.isCreativeMode) {
            giveResultStack(player, heldItem, filledContainer);
        }

        return true;
    }

    private void giveResultStack(EntityPlayer player, ItemStack sourceStack, ItemStack result) {
        int heldSlot = player.inventory.currentItem;

        if (sourceStack.stackSize == 1) {
            player.inventory.setInventorySlotContents(heldSlot, result);
        } else {
            player.inventory.decrStackSize(heldSlot, 1);
            if (!player.inventory.addItemStackToInventory(result)) {
                player.worldObj
                    .spawnEntityInWorld(new EntityItem(player.worldObj, player.posX, player.posY, player.posZ, result));
            }
        }
        // fix desyncs
        if (player instanceof EntityPlayerMP playerMP) {
            playerMP.mcServer.getConfigurationManager()
                .syncPlayerInventory(playerMP);
        }
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityDrum drum) {
            FluidStack fluid = ItemBlockDrum.getFluidFromStack(stack);
            drum.setFluid(fluid);
        }
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (willHarvest) {
            return true;
        }
        return super.removedByPlayer(world, player, x, y, z, willHarvest);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        super.harvestBlock(world, player, x, y, z, meta);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        ItemStack drop = new ItemStack(this, 1, metadata);

        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityDrum drum) {
            FluidStack fluid = drum.tank.getFluid();
            if (fluid != null) {
                ItemBlockDrum.setFluid(drop, fluid.copy());
            } else {
                ItemBlockDrum.clearFluid(drop);
            }
        }

        drops.add(drop);
        return drops;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return ModelISBRH.JSON_ISBRH_ID;
    }

    @Override
    public int colorMultiplier(@Nullable IBlockAccess world, int x, int y, int z, int tintIndex) {
        if (world != null && world.getTileEntity(x, y, z) instanceof TileEntityDrum drum) {
            FluidStack fluid = drum.tank.getFluid();
            if (fluid != null) return FluidColorCache.getColor(fluid.getFluid());
        }
        return 0xFFFFFF;
    }

    @Override
    public int colorMultiplier(@Nullable ItemStack stack, int tintIndex) {
        if (stack != null) {
            FluidStack fluid = ItemBlockDrum.getFluidFromStack(stack);
            if (fluid != null) return FluidColorCache.getColor(fluid.getFluid());
        }
        return 0xFFFFFF;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    public static class ItemBlockDrum extends ItemBlock implements IFluidContainerItem {

        public final int capacity;

        public ItemBlockDrum(Block block) {
            super(block);
            this.capacity = ((BlockDrum) block).capacity;
        }

        @Override
        public FluidStack getFluid(ItemStack stack) {
            return getFluidFromStack(stack);
        }

        @Override
        public int getCapacity(ItemStack stack) {
            return capacity;
        }

        @Override
        public int fill(ItemStack stack, FluidStack resource, boolean doFill) {
            if (resource == null || resource.amount <= 0) return 0;

            FluidStack currentFluid = getFluid(stack);

            if (currentFluid == null) {
                int fillAmount = Math.min(capacity, resource.amount);
                if (doFill && fillAmount > 0) {
                    FluidStack newFluid = resource.copy();
                    newFluid.amount = fillAmount;
                    setFluid(stack, newFluid);
                }
                return fillAmount;
            }

            if (!currentFluid.isFluidEqual(resource)) return 0;

            int space = capacity - currentFluid.amount;
            if (space <= 0) return 0;

            int fillAmount = Math.min(space, resource.amount);
            if (doFill && fillAmount > 0) {
                currentFluid.amount += fillAmount;
                setFluid(stack, currentFluid);
            }
            return fillAmount;
        }

        @Override
        public FluidStack drain(ItemStack stack, int maxDrain, boolean doDrain) {
            FluidStack currentFluid = getFluid(stack);
            if (currentFluid == null || currentFluid.amount <= 0) return null;

            int drained = Math.min(maxDrain, currentFluid.amount);
            if (drained <= 0) return null;

            FluidStack drainedFluid = currentFluid.copy();
            drainedFluid.amount = drained;

            if (doDrain) {
                currentFluid.amount -= drained;
                if (currentFluid.amount <= 0) {
                    clearFluid(stack);
                } else {
                    setFluid(stack, currentFluid);
                }
            }
            return drainedFluid;
        }

        public static void setFluid(ItemStack stack, FluidStack fluid) {
            NBTTagCompound tag = stack.getTagCompound();
            if (tag == null) tag = new NBTTagCompound();
            NBTTagCompound fluidTag = new NBTTagCompound();
            fluid.writeToNBT(fluidTag);
            tag.setTag("Fluid", fluidTag);
            stack.setTagCompound(tag);
        }

        public static void clearFluid(ItemStack stack) {
            stack.setTagCompound(null);
        }

        public static FluidStack getFluidFromStack(ItemStack stack) {
            if (stack.hasTagCompound() && stack.getTagCompound()
                .hasKey("Fluid")) {
                return FluidStack.loadFluidStackFromNBT(
                    stack.getTagCompound()
                        .getCompoundTag("Fluid"));
            }
            return null;
        }

        @Override
        public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean bool) {
            FluidStack fluid = getFluid(stack);
            String fluidName = fluid == null ? StatCollector.translateToLocalFormatted("uie.desc.tile.drum.empty")
                : fluid.getLocalizedName();
            tooltip.add(
                StatCollector.translateToLocalFormatted(
                    "uie.desc.tile.drum.value",
                    fluidName,
                    NumberFormatUtil.formatFluid(fluid == null ? 0 : fluid.amount),
                    NumberFormatUtil.formatFluid(capacity)));
        }
    }
}

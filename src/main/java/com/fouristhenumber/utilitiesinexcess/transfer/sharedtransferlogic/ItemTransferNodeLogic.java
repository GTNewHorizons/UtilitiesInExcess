package com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic;

import static com.fouristhenumber.utilitiesinexcess.transfer.sharedtransferlogic.FilterPipeLogic.parseFilterItem;
import static com.fouristhenumber.utilitiesinexcess.transfer.upgrade.AdvancedFilterMode.getAdvFilterMode;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.fouristhenumber.utilitiesinexcess.common.items.ItemTransferUpgrade;
import com.fouristhenumber.utilitiesinexcess.config.transfer.TransferConfig;
import com.fouristhenumber.utilitiesinexcess.transfer.upgrade.AdvancedFilterMode;
import com.fouristhenumber.utilitiesinexcess.transfer.walk.ItemWalker;
import com.fouristhenumber.utilitiesinexcess.transfer.walk.insertion.BaseInserter;
import com.fouristhenumber.utilitiesinexcess.transfer.walk.stepper.BFSStepper;
import com.fouristhenumber.utilitiesinexcess.transfer.walk.stepper.DFSStepper;
import com.fouristhenumber.utilitiesinexcess.transfer.walk.stepper.RandomStepper;
import com.fouristhenumber.utilitiesinexcess.transfer.walk.targeting.TargetResolver;
import com.fouristhenumber.utilitiesinexcess.utils.ItemStackInventory;
import com.fouristhenumber.utilitiesinexcess.utils.filter.ItemFilter;
import com.gtnewhorizon.gtnhlib.item.ImmutableItemStack;
import com.gtnewhorizon.gtnhlib.item.InsertionItemStack;
import com.gtnewhorizon.gtnhlib.item.InventoryItemSink;
import com.gtnewhorizon.gtnhlib.item.InventoryItemSource;
import com.gtnewhorizon.gtnhlib.item.InventoryIterator;
import com.gtnewhorizon.gtnhlib.util.ItemUtil;

public class ItemTransferNodeLogic extends BaseItemTransferNodeLogic {

    /** Vacuum range each further World Interaction Upgrade adds, in blocks, and how many upgrades count. */
    public static final double VACUUM_RANGE_PER_UPGRADE = 0.5D;
    public static final int VACUUM_MAX_UPGRADES = 13;

    // Upgrades
    private boolean isCreative = false;
    private ItemFilter logicalFilter;
    private boolean isRoundRobin = false;
    private int worldInteraction = 0;

    public ItemTransferNodeLogic(IWalkingComponent host) {
        super(host);
        this.walker = new ItemWalker(host);
    }

    public void updateEntity() {
        if (host.getWorld().isRemote) {
            return;
        }

        if (!init) {
            walker.init();
            upgrades.init();
            init = true;
        }

        int actionsThisTick = actionsThisTick();
        for (int i = 0; i < actionsThisTick; i++) {
            updateSourceInventory();

            // None of the world interaction blocks are inventories, so we don't need to check for them if there is a
            // connected inventory
            if (connectedInventory != null) {
                importItems();
            } else if (worldInteraction != 0) {
                handleWorldInteraction();
            }

            if (buffer != null) {
                List<TargetResolver.Target<IInventory>> targets = walker.getValidTargets(host.getWorld());
                if (!targets.isEmpty()) {
                    BaseInserter inserter = walker.getInserter(host.getWorld());
                    for (TargetResolver.Target<IInventory> target : targets) // Need to loop through because sometimes
                                                                             // the full stack cannot fit in one
                                                                             // inventory
                    {
                        if (this.isCreative) {
                            ItemStack creativeStack = buffer.copy();
                            inserter.insert(target, buffer);
                            buffer = creativeStack;
                        } else {
                            buffer = inserter.insert(target, buffer);
                            host.markHostDirty();
                        }
                    }
                }
            }

            if (buffer == null) {
                if (!this.isRoundRobin) {
                    walker.reset();
                }

                return;
            }

            walker.step(host.getWorld());
        }
    }

    public void importItems() {
        ForgeDirection connectedSide = ((IWalkingComponent) host).getFacing()
            .getOpposite();
        int[] slots;

        if (connectedInventory instanceof ISidedInventory sided) {
            slots = sided.getAccessibleSlotsFromSide(connectedSide.ordinal());
        } else {
            slots = new int[connectedInventory.getSizeInventory()];
            for (int i = 0; i < slots.length; i++) {
                slots[i] = i;
            }
        }

        for (int slot : slots) {
            ItemStack stackInSlot = connectedInventory.getStackInSlot(slot);
            if (stackInSlot == null || stackInSlot.stackSize <= 0) {
                continue;
            }

            if (logicalFilter != null && !logicalFilter.matches(stackInSlot)) {
                continue;
            }

            if (connectedInventory instanceof ISidedInventory sided) {
                if (!sided.canExtractItem(slot, stackInSlot, connectedSide.ordinal())) {
                    continue;
                }
            }

            int amountMoved = addToOwnInventory(stackInSlot);
            if (amountMoved == 0) {
                continue;
            }

            connectedInventory.setInventorySlotContents(slot, stackInSlot.stackSize <= 0 ? null : stackInSlot);
            break;
        }
    }

    private void handleWorldInteraction() {
        ForgeDirection fromDir = ((IWalkingComponent) host).getFacing();

        int x = host.getX() + fromDir.offsetX;
        int y = host.getY() + fromDir.offsetY;
        int z = host.getZ() + fromDir.offsetZ;

        World world = host.getWorld();
        Block block = world.getBlock(x, y, z);

        // Item vacuum
        if (TransferConfig.INSTANCE.WorldInteractionVacuumItems && block == Blocks.air) {
            if (buffer != null && buffer.stackSize >= buffer.getMaxStackSize()) {
                return;
            }

            int interaction = Math.clamp(worldInteraction, 1, VACUUM_MAX_UPGRADES);
            AxisAlignedBB aabb = getAxisAlignedBB(interaction, fromDir);

            for (EntityItem item : world.getEntitiesWithinAABB(EntityItem.class, aabb)) {
                if (item.isDead || !item.onGround || item.delayBeforeCanPickup > 0) {
                    continue;
                }

                ItemStack stack = item.getEntityItem();
                if (stack == null) {
                    continue;
                }

                if (buffer == null) {
                    if (isStackUpgrade) {
                        buffer = stack.copy();
                        stack.stackSize = 0;
                    } else buffer = stack.splitStack(1);
                } else {
                    if (ItemUtil.areStacksEqual(buffer, stack)) {
                        int canTake = isStackUpgrade
                            ? Math.min(stack.stackSize, buffer.getMaxStackSize() - buffer.stackSize)
                            : 1;
                        stack.stackSize -= canTake;
                        buffer.stackSize += canTake;
                    }
                }
                if (stack.stackSize <= 0) item.setDead();
            }
        }
        // Cobblestone generator
        if (TransferConfig.INSTANCE.WorldInteractionCobblegen && block == Blocks.cobblestone) {
            boolean hasWater = false;
            boolean hasLava = false;
            for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
                int nx = x + direction.offsetX;
                int ny = y + direction.offsetY;
                int nz = z + direction.offsetZ;

                Block neighbor = world.getBlock(nx, ny, nz);
                if (neighbor == Blocks.water || neighbor == Blocks.flowing_water) {
                    hasWater = true;
                }
                if (neighbor == Blocks.lava || neighbor == Blocks.flowing_lava) {
                    hasLava = true;
                }
                if (hasLava && hasWater) break;
            }
            if (hasLava && hasWater) {
                if (buffer == null) buffer = new ItemStack(Blocks.cobblestone, Math.min(worldInteraction, 64));
                else if (buffer.getItem() == Item.getItemFromBlock(Blocks.cobblestone)) {
                    buffer.stackSize = Math.min(buffer.stackSize + worldInteraction, 64);
                }
            }
        }
        // Crafting
        if (TransferConfig.INSTANCE.WorldInteractionAutocrafting && block == Blocks.crafting_table) {

            ForgeDirection rightDir;
            ForgeDirection upDir;
            switch (fromDir) {
                case DOWN, UP -> {
                    rightDir = ForgeDirection.WEST;
                    upDir = ForgeDirection.NORTH;
                }
                case NORTH -> {
                    rightDir = ForgeDirection.WEST;
                    upDir = ForgeDirection.UP;
                }
                case SOUTH -> {
                    rightDir = ForgeDirection.EAST;
                    upDir = ForgeDirection.UP;
                }
                case WEST -> {
                    rightDir = ForgeDirection.NORTH;
                    upDir = ForgeDirection.UP;
                }
                case EAST -> {
                    rightDir = ForgeDirection.SOUTH;
                    upDir = ForgeDirection.UP;
                }
                default -> {
                    rightDir = ForgeDirection.EAST;
                    upDir = ForgeDirection.UP;
                }
            }

            int centerX = x + fromDir.offsetX;
            int centerY = y + fromDir.offsetY;
            int centerZ = z + fromDir.offsetZ;

            ForgeDirection inventorySide = fromDir.getOpposite();

            ItemStack[] ingredients = new ItemStack[9];
            InventoryIterator[] ingredientIterators = new InventoryIterator[9];
            InventoryItemSink[] inventorySinks = new InventoryItemSink[9];

            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {

                    int offsetX = (col - 1) * rightDir.offsetX + (1 - row) * upDir.offsetX;
                    int offsetY = (col - 1) * rightDir.offsetY + (1 - row) * upDir.offsetY;
                    int offsetZ = (col - 1) * rightDir.offsetZ + (1 - row) * upDir.offsetZ;

                    int inventoryX = centerX + offsetX;
                    int inventoryY = centerY + offsetY;
                    int inventoryZ = centerZ + offsetZ;

                    int craftingSlot = row * 3 + col;

                    TileEntity tile = world.getTileEntity(inventoryX, inventoryY, inventoryZ);

                    if (tile instanceof IInventory inventory) {
                        inventorySinks[craftingSlot] = new InventoryItemSink(inventory, inventorySide);

                        InventoryItemSource source = new InventoryItemSource(inventory, inventorySide);

                        InventoryIterator iterator = source.sourceIterator();

                        while (iterator.hasNext()) {
                            ImmutableItemStack stack = iterator.next();

                            if (stack != null && !stack.isEmpty()) {
                                ingredients[craftingSlot] = stack.toStack();
                                ingredientIterators[craftingSlot] = iterator;
                                break;
                            }
                        }
                    }
                }
            }

            InventoryCrafting craftingInventory = new InventoryCrafting(DUMMY_CONTAINER, 3, 3);

            for (int i = 0; i < 9; i++) {
                craftingInventory.setInventorySlotContents(i, ingredients[i] == null ? null : ingredients[i].copy());
            }

            ItemStack result = CraftingManager.getInstance()
                .findMatchingRecipe(craftingInventory, world);

            // Vanilla recipes consume one item from each occupied grid slot, while custom recipes may
            // explicitly require a larger stack. Find the smallest count each slot can use and still
            // match, so the simulation and extraction agree on how many items the recipe consumes.
            if (result != null) {
                for (int i = 0; i < ingredients.length; i++) {
                    ItemStack ingredient = ingredients[i];
                    if (ingredient == null || ingredient.stackSize <= 1) continue;

                    int originalSize = ingredient.stackSize;
                    for (int required = 1; required <= originalSize; required++) {
                        ingredient.stackSize = required;
                        craftingInventory.setInventorySlotContents(i, ingredient.copy());
                        if (CraftingManager.getInstance()
                            .findMatchingRecipe(craftingInventory, world) != null) {
                            break;
                        }
                    }
                    ingredient.stackSize = craftingInventory.getStackInSlot(i).stackSize;
                }
                result = CraftingManager.getInstance()
                    .findMatchingRecipe(craftingInventory, world);
            }

            if (result != null) {
                if (buffer != null) {
                    if (!ItemUtil.areStacksEqual(buffer, result)
                        || buffer.stackSize + result.stackSize > buffer.getMaxStackSize()) {
                        return;
                    }
                }

                ItemStack[] consumed = new ItemStack[9];

                for (int i = 0; i < 9; i++) {
                    if (ingredientIterators[i] != null) {
                        consumed[i] = ingredientIterators[i].extract(ingredients[i].stackSize, false);

                        if (consumed[i] == null) {
                            return;
                        }
                    }
                }

                if (buffer == null) {
                    buffer = result.copy();
                } else {
                    buffer.stackSize += result.stackSize;
                }

                for (int i = 0; i < 9; i++) {
                    if (consumed[i] == null) continue;

                    ItemStack container = consumed[i].getItem()
                        .getContainerItem(consumed[i]);

                    if (container == null) continue;

                    InventoryItemSink sink = inventorySinks[i];

                    int rejected = sink == null ? container.stackSize : sink.store(new InsertionItemStack(container));

                    if (rejected > 0) {
                        ItemStack dropped = container.copy();
                        dropped.stackSize = rejected;

                        EntityItem entity = new EntityItem(world, x + 0.5, y + 1.0, z + 0.5, dropped);

                        entity.motionX = 0;
                        entity.motionY = 0;
                        entity.motionZ = 0;

                        world.spawnEntityInWorld(entity);
                    }
                }
            }
        }
    }

    private @NotNull AxisAlignedBB getAxisAlignedBB(int interaction, ForgeDirection fromDir) {
        double size = 1.0D + (interaction - 1) * VACUUM_RANGE_PER_UPGRADE;
        double halfSize = size / 2.0D;

        double minX = fromDir.offsetX > 0 ? host.getX() + 1.0D
            : fromDir.offsetX < 0 ? host.getX() - size : host.getX() + 0.5D - halfSize;

        double maxX = fromDir.offsetX > 0 ? host.getX() + 1.0D + size
            : fromDir.offsetX < 0 ? host.getX() : host.getX() + 0.5D + halfSize;

        double minY = fromDir.offsetY > 0 ? host.getY() + 1.0D
            : fromDir.offsetY < 0 ? host.getY() - size : host.getY() + 0.5D - halfSize;

        double maxY = fromDir.offsetY > 0 ? host.getY() + 1.0D + size
            : fromDir.offsetY < 0 ? host.getY() : host.getY() + 0.5D + halfSize;

        double minZ = fromDir.offsetZ > 0 ? host.getZ() + 1.0D
            : fromDir.offsetZ < 0 ? host.getZ() - size : host.getZ() + 0.5D - halfSize;

        double maxZ = fromDir.offsetZ > 0 ? host.getZ() + 1.0D + size
            : fromDir.offsetZ < 0 ? host.getZ() : host.getZ() + 0.5D + halfSize;

        return AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static final Container DUMMY_CONTAINER = new Container() {

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return false;
        }
    };

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slotIn) {
        return buffer;
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        return ItemStackInventory.decrStackSize(count, this);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        return buffer;
    }

    @Override
    public String getInventoryName() {
        return "uie.gui.title.item_transfer_node.name";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        host.markHostDirty();
    }

    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory() {

    }

    @Override
    public void closeInventory() {

    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return true;
    }

    // ======================================= Upgrades =======================================
    // Applicable upgrades: Creative, Speed, Stack , BFS, DFS, RoundRobin, Filter, Adv Filter, World Interaction
    @Override
    public void resetUpgrades() {
        super.resetUpgrades();
        this.walker.setStepper(new RandomStepper());
        this.isCreative = false;
        this.isStackUpgrade = false;
        this.logicalFilter = null;
        this.isRoundRobin = false;
        this.worldInteraction = 0;
    }

    @Override
    public void applySearchDepthUpgrade(ItemStack stack) {
        this.walker.setStepper(new DFSStepper());
    }

    @Override
    public void applySearchBreadthUpgrade(ItemStack stack) {
        this.walker.setStepper(new BFSStepper());
    }

    @Override
    public void applySearchRoundRobinUpgrade(ItemStack stack) {
        this.isRoundRobin = true;
    }

    @Override
    public void applyCreativeUpgrade(ItemStack stack) {
        this.isCreative = true;
    }

    @Override
    public void applyStackUpgrade(ItemStack stack) {
        this.isStackUpgrade = true;
    }

    @Override
    public void applyFilterUpgrade(ItemStack filter) {
        if (logicalFilter == null) {
            logicalFilter = new ItemFilter();
        }
        parseFilterItem(logicalFilter, filter, 0);
    }

    @Override
    public void applyAdvFilterUpgrade(ItemStack advFilter) {
        if (logicalFilter == null) {
            logicalFilter = new ItemFilter();
        }
        logicalFilter.addToPredicates(
            AdvancedFilterMode.values()[getAdvFilterMode(advFilter)]::matches,
            ItemTransferUpgrade.FilterMode.isInverted(advFilter));
    }

    @Override
    public void applyWorldInteractionUpgrade(ItemStack stack) {
        this.worldInteraction += stack.stackSize;
    }
}

package com.fouristhenumber.utilitiesinexcess.common.items;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSlab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.factory.GuiFactories;
import com.cleanroommc.modularui.factory.PlayerInventoryGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.fouristhenumber.utilitiesinexcess.ModItems;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.compat.mui.nina.NinaMenu;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** N.I.N.A. (No Inventory Needed Anymore): a carried block buffer. Damage value = Mark (0 = Mk I). */
public class ItemNina extends Item implements IGuiHolder<PlayerInventoryGuiData> {

    /** Number of Marks. Damage values 0 .. MARKS - 1 are valid. */
    public static final int MARKS = 3;

    /** HUD text color per Mark. */
    private static final int[] HUD_COLORS = { 0xFFE0B0, 0x55FF55, 0xD080FF };

    /** Name color per Mark. */
    private static final EnumChatFormatting[] NAME_COLORS = { EnumChatFormatting.GRAY, EnumChatFormatting.DARK_GREEN,
        EnumChatFormatting.LIGHT_PURPLE };

    /** Frame texture per Mark. */
    @SideOnly(Side.CLIENT)
    private IIcon[] faceIcons;
    /** Shown inside when nothing is selected. */
    @SideOnly(Side.CLIENT)
    private IIcon coreIcon;

    public ItemNina() {
        setUnlocalizedName("nina");
        setMaxStackSize(1);
        setHasSubtypes(true);
    }

    private static int mark(ItemStack stack) {
        return NinaStorage.mark(stack);
    }

    // ---- fill bar of the selected slot ----

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return NinaStorage.getSelected(stack) >= 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        // 0 = full bar
        int slot = NinaStorage.getSelected(stack);
        if (slot < 0) return 1D;
        return 1D - Math.min(1D, NinaStorage.getCount(stack, slot) / (double) NinaStorage.getMaxPerSlot(stack));
    }

    public static boolean isNina(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemNina;
    }

    public static int getTierColorRGB(ItemStack stack) {
        return HUD_COLORS[mark(stack)];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        // item.nina.mk1 ... item.nina.mk3
        return "item.nina.mk" + (mark(stack) + 1);
    }

    // ---- placing ----

    /** Places the selected block through the block's own item, so it acts like holding that block. */
    @Override
    public boolean onItemUse(ItemStack nina, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        // Sneak: open the menu instead
        if (player.isSneaking()) return false;

        int slot = NinaStorage.getSelected(nina);
        if (slot < 0) return false; // empty: open the menu instead

        ItemStack placing = NinaStorage.getType(nina, slot);
        if (placing == null) return false;
        placing.stackSize = 1;

        // Save last block
        if (NinaStorage.isSaveLastOn(nina) && !player.capabilities.isCreativeMode
            && NinaStorage.getCount(nina, slot) <= 1) {
            if (world.isRemote) showLastSaved(placing);
            return true;
        }

        // Into the clicked block if it's replaceable, else next to it (like ItemBlock)
        int[] target = placementTarget(world, x, y, z, side);

        // Vanilla lets you place a block inside yourself
        if (!mergesSlab(placing, world, x, y, z, side, target)
            && wouldPlaceInsidePlayer(placing, player, world, target)) return true;

        if (placing.getItem()
            .onItemUse(placing, player, world, x, y, z, side, hitX, hitY, hitZ) && placing.stackSize <= 0) {
            if (!player.capabilities.isCreativeMode) NinaStorage.extract(nina, slot, 1);
            if (mark(nina) == 0 && world.isRemote) steamPuff(world, target);
        }
        // Never fall through to opening the menu
        return true;
    }

    /** Why nothing was placed, above the hotbar. */
    @SideOnly(Side.CLIENT)
    private static void showLastSaved(ItemStack placing) {
        Minecraft.getMinecraft().ingameGUI.func_110326_a(
            StatCollector.translateToLocalFormatted("uie.nina.lastSaved", placing.getDisplayName()),
            false);
    }

    private static int[] placementTarget(World world, int x, int y, int z, int side) {
        Block clicked = world.getBlock(x, y, z);
        boolean replaceClicked = (clicked == Blocks.snow_layer && (world.getBlockMetadata(x, y, z) & 7) < 1)
            || clicked == Blocks.vine
            || clicked == Blocks.tallgrass
            || clicked == Blocks.deadbush
            || clicked.isReplaceable(world, x, y, z);
        if (replaceClicked) return new int[] { x, y, z };
        ForgeDirection dir = ForgeDirection.getOrientation(side);
        return new int[] { x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ };
    }

    /** Would the placed block overlap the player? */
    private static boolean wouldPlaceInsidePlayer(ItemStack placing, EntityPlayer player, World world, int[] at) {
        Block block = Block.getBlockFromItem(placing.getItem());
        AxisAlignedBB box = block.getCollisionBoundingBoxFromPool(world, at[0], at[1], at[2]);
        // No collision box: can't trap anyone
        return box != null && box.intersectsWith(player.boundingBox);
    }

    /** A slab merging into a slab: ItemSlab checks for the player itself. */
    private static boolean mergesSlab(ItemStack placing, World world, int x, int y, int z, int side, int[] target) {
        if (!(placing.getItem() instanceof ItemSlab)) return false;
        Block slab = Block.getBlockFromItem(placing.getItem());
        if (world.getBlock(target[0], target[1], target[2]) == slab) return true;
        int meta = world.getBlockMetadata(x, y, z);
        boolean top = (meta & 8) != 0;
        return world.getBlock(x, y, z) == slab && (meta & 7) == placing.getItemDamage()
            && (side == 1 && !top || side == 0 && top);
    }

    /** Mk I: a puff of steam and a hiss when placing. */
    private static void steamPuff(World world, int[] at) {
        double cx = at[0] + 0.5, cy = at[1] + 0.9, cz = at[2] + 0.5;
        for (int i = 0; i < 5; i++) {
            double ox = (world.rand.nextDouble() - 0.5) * 0.6, oz = (world.rand.nextDouble() - 0.5) * 0.6;
            world.spawnParticle(
                "cloud",
                cx + ox,
                cy,
                cz + oz,
                ox * 0.05,
                0.04 + world.rand.nextDouble() * 0.03,
                oz * 0.05);
        }
        world.playSound(cx, cy, cz, "random.fizz", 0.15F, 1.6F + world.rand.nextFloat() * 0.3F, false);
    }

    // ---- menu ----

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        // Right-click the air: open the menu
        if (!world.isRemote) GuiFactories.playerInventory()
            .openFromMainHand(player);
        return stack;
    }

    @Override
    public ModularPanel buildUI(PlayerInventoryGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return NinaMenu.build(data, syncManager, settings);
    }

    @Override
    public ModularScreen createScreen(PlayerInventoryGuiData data, ModularPanel mainPanel) {
        return new ModularScreen(UtilitiesInExcess.MODID, mainPanel);
    }

    // ---- name, tooltip, icons ----

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        // Name colored by Mark
        return NAME_COLORS[mark(stack)] + super.getItemStackDisplayName(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("uie.desc.item.nina"));
        tooltip.add(
            EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                "uie.desc.item.nina.storage",
                NinaStorage.getSlotCount(stack),
                NinaStorage.getMaxPerSlot(stack)));
        int selected = NinaStorage.getSelected(stack);
        if (selected >= 0) {
            tooltip.add(
                EnumChatFormatting.WHITE + StatCollector.translateToLocalFormatted(
                    "uie.desc.item.nina.selected",
                    NinaStorage.getType(stack, selected)
                        .getDisplayName(),
                    NinaStorage.getCount(stack, selected)));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        // nina_face_mk1..3: the frame, nina_core: the empty inside
        faceIcons = new IIcon[MARKS];
        for (int i = 0; i < MARKS; i++) {
            faceIcons[i] = ir.registerIcon("utilitiesinexcess:nina_face_mk" + (i + 1));
        }
        coreIcon = ir.registerIcon("utilitiesinexcess:nina_core");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getFaceIcon(ItemStack stack) {
        return faceIcons[mark(stack)];
    }

    @SideOnly(Side.CLIENT)
    public IIcon getCoreIcon() {
        return coreIcon;
    }

    /** Flat icon (e.g. break particles): the frame face. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return faceIcons[damage < 0 || damage >= MARKS ? 0 : damage];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
        // One per Mark
        for (int i = 0; i < MARKS; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    /** Picked-up blocks a N.I.N.A. already holds go into it first. */
    @EventBusSubscriber
    public static class Events {

        @EventBusSubscriber.Condition
        public static boolean shouldSubscribe() {
            return ModItems.NINA.isEnabled();
        }

        @SubscribeEvent
        public static void onPickup(EntityItemPickupEvent event) {
            EntityPlayer player = event.entityPlayer;
            if (player.worldObj.isRemote) return;
            ItemStack picked = event.item.getEntityItem();
            if (picked == null || picked.stackSize <= 0 || !NinaStorage.canStore(picked)) return;
            // Reserved for another player (vanilla checks this after the event)
            String owner = event.item.func_145798_i();
            if (owner != null && event.item.lifespan - event.item.age > 200
                && !owner.equals(player.getCommandSenderName())) return;

            boolean changed = false;
            ItemStack[] inventory = player.inventory.mainInventory;
            for (int i = 0; i < inventory.length && picked.stackSize > 0; i++) {
                if (isNina(inventory[i]) && NinaStorage.isPickupOn(inventory[i])) {
                    changed |= NinaStorage.absorb(inventory[i], picked);
                }
            }
            if (!changed) return;

            player.inventory.markDirty();
            if (picked.stackSize <= 0) {
                // All taken: let vanilla finish the pickup
                event.setResult(Event.Result.ALLOW);
            }
            // Vanilla puts the rest in the inventory
        }
    }
}

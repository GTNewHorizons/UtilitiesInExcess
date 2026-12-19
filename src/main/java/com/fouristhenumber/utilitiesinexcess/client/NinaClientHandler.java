package com.fouristhenumber.utilitiesinexcess.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.cleanroommc.modularui.factory.GuiFactories;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemNina;
import com.fouristhenumber.utilitiesinexcess.network.PacketHandler;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketNinaSelect;
import com.fouristhenumber.utilitiesinexcess.utils.NinaStorage;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

/** Client controls without the menu: sneak + scroll, pick block, keys, and the HUD. */
public class NinaClientHandler {

    private static final String CATEGORY = "uie.key.categories.uie";
    private final KeyBinding keyNext = new KeyBinding("uie.key.nina.next", Keyboard.KEY_NONE, CATEGORY);
    private final KeyBinding keyPrevious = new KeyBinding("uie.key.nina.previous", Keyboard.KEY_NONE, CATEGORY);
    private final KeyBinding keyOpen = new KeyBinding("uie.key.nina.open", Keyboard.KEY_NONE, CATEGORY);
    private final KeyBinding keyHud = new KeyBinding("uie.key.nina.hud", Keyboard.KEY_NONE, CATEGORY);

    private boolean showHud = true;
    private final RenderItem itemRenderer = new RenderItem();

    /** Keys on FML's bus, mouse and HUD on Forge's. */
    public void register() {
        ClientRegistry.registerKeyBinding(keyNext);
        ClientRegistry.registerKeyBinding(keyPrevious);
        ClientRegistry.registerKeyBinding(keyOpen);
        ClientRegistry.registerKeyBinding(keyHud);
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    private static ItemStack heldNina(EntityPlayer player) {
        ItemStack held = player == null ? null : player.getCurrentEquippedItem();
        return ItemNina.isNina(held) ? held : null;
    }

    // ---- mouse ----

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) return;
        ItemStack held = heldNina(mc.thePlayer);
        if (held == null) return;

        if (event.dwheel != 0 && mc.thePlayer.isSneaking()) {
            event.setCanceled(true); // don't also scroll the hotbar
            cycle(mc, held, event.dwheel > 0 ? -1 : 1);
        } else if (event.buttonstate && event.button - 100 == mc.gameSettings.keyBindPickBlock.getKeyCode()) {
            // Follows the player's pick block binding (mouse buttons are stored as button - 100)
            if (pickBlock(mc, held)) event.setCanceled(true);
        }
    }

    /** Selects the looked-at block if it's stored. */
    private static boolean pickBlock(Minecraft mc, ItemStack held) {
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return false;
        Block block = mc.theWorld.getBlock(hit.blockX, hit.blockY, hit.blockZ);
        ItemStack picked = block.getPickBlock(hit, mc.theWorld, hit.blockX, hit.blockY, hit.blockZ, mc.thePlayer);
        int slot = NinaStorage.findSlot(held, picked);
        if (slot < 0 && picked != null) {
            // Blocks with NBT (signs, machines): fall back to block + metadata
            for (int i = 0; i < NinaStorage.getSlotCount(held) && slot < 0; i++) {
                ItemStack type = NinaStorage.getType(held, i);
                if (type != null && type.isItemEqual(picked)) slot = i;
            }
        }
        if (slot < 0) return false;
        NinaStorage.setSelected(held, slot);
        PacketHandler.INSTANCE.sendToServer(new PacketNinaSelect(PacketNinaSelect.SELECT, slot));
        showSelected(mc, held);
        return true;
    }

    private static void cycle(Minecraft mc, ItemStack held, int direction) {
        NinaStorage.cycleSelected(held, direction);
        PacketHandler.INSTANCE.sendToServer(new PacketNinaSelect(PacketNinaSelect.CYCLE, direction));
        showSelected(mc, held);
    }

    /** "Cobblestone (812)" above the hotbar. */
    private static void showSelected(Minecraft mc, ItemStack held) {
        int slot = NinaStorage.getSelected(held);
        if (slot < 0) return;
        String text = NinaStorage.getType(held, slot)
            .getDisplayName() + " ("
            + NinaStorage.getCount(held, slot)
            + ")";
        mc.ingameGUI.func_110326_a(text, false);
    }

    // ---- keys ----

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        handleKeys();
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        handleKeys(); // keys bound to mouse buttons
    }

    private void handleKeys() {
        // Always use up the presses, so ones made while holding something else don't fire later
        boolean hud = pressed(keyHud), open = pressed(keyOpen);
        boolean next = pressed(keyNext), previous = pressed(keyPrevious);
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || mc.thePlayer == null) return;

        if (hud) showHud = !showHud;
        if (open) openFirst(mc);

        ItemStack held = heldNina(mc.thePlayer);
        if (held == null) return;
        if (next) cycle(mc, held, 1);
        if (previous) cycle(mc, held, -1);
    }

    private static boolean pressed(KeyBinding key) {
        boolean pressed = false;
        while (key.isPressed()) pressed = true;
        return pressed;
    }

    /** Opens the held N.I.N.A., else the first one in the inventory. */
    private static void openFirst(Minecraft mc) {
        EntityPlayer player = mc.thePlayer;
        int found = heldNina(player) != null ? player.inventory.currentItem : -1;
        for (int i = 0; i < player.inventory.mainInventory.length && found < 0; i++) {
            if (ItemNina.isNina(player.inventory.mainInventory[i])) found = i;
        }
        if (found < 0) {
            mc.ingameGUI.func_110326_a(StatCollector.translateToLocal("uie.nina.notFound"), false);
            return;
        }
        GuiFactories.playerInventory()
            .openFromPlayerInventoryClient(found);
    }

    // ---- HUD ----

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || !showHud) return;
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack held = heldNina(mc.thePlayer);
        if (held == null) return;

        FontRenderer font = mc.fontRenderer;
        int slot = NinaStorage.getSelected(held);
        ItemStack type = slot < 0 ? null : NinaStorage.getType(held, slot);
        String name = type == null ? StatCollector.translateToLocal("uie.nina.empty")
            : font.trimStringToWidth(type.getDisplayName(), 100);
        String amount = type == null ? ""
            : NinaStorage.formatCount(NinaStorage.getCount(held, slot)) + " / "
                + NinaStorage.formatCount(NinaStorage.getMaxPerSlot(held));

        // Left of the hotbar (182 wide, centered)
        int width = 16 + 4 + Math.max(font.getStringWidth(name), font.getStringWidth(amount)) + 6;
        int right = event.resolution.getScaledWidth() / 2 - 91 - 4;
        int left = right - width, top = event.resolution.getScaledHeight() - 22;
        Gui.drawRect(left, top, right, top + 22, 0x90000000);

        if (type != null) {
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            RenderHelper.enableGUIStandardItemLighting();
            itemRenderer.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), type, left + 3, top + 3);
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        }
        font.drawStringWithShadow(name, left + 22, top + 2, 0xFFFFFF);
        font.drawStringWithShadow(amount, left + 22, top + 12, ItemNina.getTierColorRGB(held));
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }
}

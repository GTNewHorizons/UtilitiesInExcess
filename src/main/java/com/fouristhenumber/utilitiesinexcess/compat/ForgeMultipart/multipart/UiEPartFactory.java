package com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart;

import static com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.ConversionRegistry.getPartByBlock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.fouristhenumber.utilitiesinexcess.common.blocks.BlockGigaTorch.ItemBlockGigaTorch;
import com.fouristhenumber.utilitiesinexcess.common.items.BaseTransferItemBlock;
import com.fouristhenumber.utilitiesinexcess.common.items.ItemPipe;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.transfer.TileEntityNetworkComponentBase;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.LegacyPartMigration;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.Transfer.EnergyNodePart;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.Transfer.LogicComponentBasePart;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.Transfer.PipeJacketPart;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.Transfer.PipePart;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.Transfer.RetrievalNodePart;
import com.fouristhenumber.utilitiesinexcess.compat.ForgeMultipart.multipart.Transfer.TransferNodePart;
import com.fouristhenumber.utilitiesinexcess.compat.Mods;
import com.fouristhenumber.utilitiesinexcess.config.OtherConfig;
import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;
import com.fouristhenumber.utilitiesinexcess.network.PacketHandler;
import com.fouristhenumber.utilitiesinexcess.network.client.PacketFMPPlaceBlock;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import codechicken.lib.data.MCDataInput;
import codechicken.lib.packet.PacketCustom;
import codechicken.lib.raytracer.RayTracer;
import codechicken.lib.vec.BlockCoord;
import codechicken.lib.vec.Vector3;
import codechicken.microblock.MicroMaterialRegistry;
import codechicken.multipart.MultiPartRegistry;
import codechicken.multipart.TMultiPart;
import codechicken.multipart.TileMultipart;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;

public class UiEPartFactory implements MultiPartRegistry.IPartFactory2, MultiPartRegistry.IPartConverter {

    public static final String[] materialBasedPartNames = new String[] { PipeJacketPart.name, FencePart.name,
        WallPart.name, SpherePart.name };

    public static final String[] transferPartNames = new String[] { ConversionRegistry.TransferNode.getName(),
        ConversionRegistry.RetrievalNode.getName(), ConversionRegistry.EnergyNode.getName(),
        ConversionRegistry.Pipe.getName() };

    public static final Map<String, Integer> partMap = new HashMap<>();

    public static final Map<String, String> legacyAliases = new HashMap<>();

    public void init() {
        for (int i = 0; i < materialBasedPartNames.length; i++) {
            partMap.put(materialBasedPartNames[i], i);
        }
        for (int i = 0; i < transferPartNames.length; i++) {
            partMap.put(transferPartNames[i], i);
        }
        if (BlockConfig.gigaTorch.enableGigaTorch) {
            partMap.put(GigaTorchPart.name, 0);
        }

        if (!Mods.ExtraUtilities.isLoaded() && OtherConfig.enableWorldConversion) {
            legacyAliases.put("extrautils:pipeJacket", PipeJacketPart.name);
            legacyAliases.put("extrautils:sphere", SpherePart.name);
            legacyAliases.put("extrautils:fence", FencePart.name);
            legacyAliases.put("extrautils:wall", WallPart.name);
            if (BlockConfig.gigaTorch.enableGigaTorch) {
                legacyAliases.put("XU|MagnumTorch", GigaTorchPart.name);
            }
        }

        Set<String> namesToRegister = new HashSet<>();
        namesToRegister.addAll(partMap.keySet());
        namesToRegister.addAll(legacyAliases.keySet());
        if (!Mods.ExtraUtilities.isLoaded() && OtherConfig.enableWorldConversion) {
            namesToRegister.addAll(LegacyPartMigration.legacyIds());
        }

        MultiPartRegistry.registerParts(this, namesToRegister.toArray(new String[0]));
        MultiPartRegistry.registerConverter(this);
    }

    private String translateName(String name) {
        return legacyAliases.getOrDefault(name, name);
    }

    public static TMultiPart createUEMultiPart(int meta, int material, String name) {
        return switch (name) {
            case (FencePart.name) -> new FencePart(material, meta);
            case (WallPart.name) -> new WallPart(material, meta);
            case (SpherePart.name) -> new SpherePart(material);
            case ("utilitiesinexcess:retrieval_node") -> new RetrievalNodePart(meta);
            case ("utilitiesinexcess:transfer_node") -> new TransferNodePart(meta);
            case ("utilitiesinexcess:transfer_pipe") -> new PipePart(meta);
            case ("utilitiesinexcess:transfer_node_energy") -> new EnergyNodePart(meta);
            case (PipeJacketPart.name) -> new PipeJacketPart(material);
            case GigaTorchPart.name -> new GigaTorchPart();
            default -> null;
        };
    }

    public static TMultiPart createUEMultiPart(MCDataInput packet, String name) {
        return switch (name) {
            case (FencePart.name) -> new FencePart(packet);
            case (WallPart.name) -> new WallPart(packet);
            case (SpherePart.name) -> new SpherePart(packet);
            case ("utilitiesinexcess:retrieval_node") -> new RetrievalNodePart(packet);
            case ("utilitiesinexcess:transfer_node") -> new TransferNodePart(packet);
            case ("utilitiesinexcess:transfer_pipe") -> new PipePart(packet);
            case ("utilitiesinexcess:transfer_node_energy") -> new EnergyNodePart(packet);
            case (PipeJacketPart.name) -> new PipeJacketPart(packet);
            case GigaTorchPart.name -> new GigaTorchPart();
            default -> null;
        };
    }

    // Called on the server
    @Override
    public TMultiPart createPart(String name, NBTTagCompound nbt) {
        LegacyPartMigration.Plan plan = LegacyPartMigration.plan(name, nbt);
        if (plan != null) {
            TMultiPart part = createUEMultiPart(plan.uieMeta, 0, plan.uieName);
            if (part instanceof LogicComponentBasePart logicPart) {
                logicPart.setLegacyPlan(plan);
            }
            return part;
        }
        return createFromNBT(nbt, translateName(name));
    }

    // Called on the client
    @Override
    public TMultiPart createPart(String name, MCDataInput packet) {
        String actualName = translateName(name);
        return createUEMultiPart(packet, actualName);
    }

    // Called on the client for off-world previews (Schematica, GuideNH)
    @Override
    public TMultiPart createPartForClientPreview(String name, NBTTagCompound nbt) {
        return createFromNBT(nbt, translateName(name));
    }

    // Transfer parts have no material
    private static TMultiPart createFromNBT(NBTTagCompound nbt, String name) {
        int material = nbt.hasKey("mat") ? MicroMaterialRegistry.materialID(nbt.getString("mat")) : 0;
        return createUEMultiPart(nbt.getInteger("side"), material, name);
    }

    @Override
    public Iterable<Block> blockTypes() {
        return Arrays.stream(ConversionRegistry.values())
            .map(ConversionRegistry::getBlock)
            .collect(Collectors.toList());
    }

    @Override
    public TMultiPart convert(World world, BlockCoord pos) {
        Block block = world.getBlock(pos.x, pos.y, pos.z);
        int meta = world.getBlockMetadata(pos.x, pos.y, pos.z);
        TileEntity te = world.getTileEntity(pos.x, pos.y, pos.z);
        TMultiPart part = getPartByBlock(block, meta);

        // It's super irritating, but due to how FMP initializes things it needs to build a whole new logic object
        // instead of just taking control of the old logic object.
        if (!world.isRemote) // Just do the logic init on the server because placement is irrelevant to the logical
                             // state
        {
            if (part instanceof LogicComponentBasePart logicalPart
                && te instanceof TileEntityNetworkComponentBase componentBase) {
                logicalPart.initFromTE(componentBase);
            }
        }
        return part;
    }

    // Pretty much ripped from fmp
    // This class deals with the conversion of normal blocks to FMP blocks
    @EventBusSubscriber(side = Side.CLIENT)
    public static class EventHandler {

        @EventBusSubscriber.Condition
        public static boolean shouldEnable() {
            return Mods.ForgeMicroBlock.isLoaded();
        }

        private static ThreadLocal<Object> placing = new ThreadLocal<>();

        @SubscribeEvent
        public static void playerInteract(PlayerInteractEvent event) {
            if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK && event.world.isRemote) {
                if (placing.get() != null) return; // for mods that do dumb stuff and call this event like MFR
                placing.set(event);
                if (place(event.entityPlayer, event.entityPlayer.worldObj)) event.setCanceled(true);
                placing.set(null);
            }
        }

        public static boolean place(EntityPlayer player, World world) {
            MovingObjectPosition hit = RayTracer.reTrace(world, player);
            if (hit == null) return false;

            final BlockCoord pos = new BlockCoord(hit.blockX, hit.blockY, hit.blockZ).offset(hit.sideHit);
            final ItemStack held = player.getHeldItem();

            if (held == null) {
                return false;
            }

            if (!player.canPlayerEdit(pos.x, pos.y, pos.z, hit.sideHit, held)) {
                return false;
            }

            Block itemBlock = null;
            TMultiPart part = null;
            if (held.getItem() instanceof ItemPipe item) // Pipes don't care about sidedness
            {
                itemBlock = Block.getBlockFromItem(item);
                part = getPartByBlock(itemBlock, held.getItemDamage());
            } else if (held.getItem() instanceof BaseTransferItemBlock item) // Nodes do
            {
                itemBlock = Block.getBlockFromItem(item);
                part = getPartByBlock(
                    itemBlock,
                    held.getItemDamage() | (ForgeDirection.getOrientation(hit.sideHit)
                        .getOpposite()
                        .ordinal() << 1));
            } else if (held.getItem() instanceof ItemBlockGigaTorch item) {
                itemBlock = Block.getBlockFromItem(item);
                part = getPartByBlock(itemBlock, held.getItemDamage());
            }

            if (part == null) {
                return false;
            }

            if (world.isRemote && !player.isSneaking()) // attempt to use block activated like normal and tell the
                                                        // server
            { // the right stuff
                Vector3 f = new Vector3(hit.hitVec).add(-hit.blockX, -hit.blockY, -hit.blockZ);
                Block block = world.getBlock(hit.blockX, hit.blockY, hit.blockZ);
                if (!ignoreActivate(block) && block.onBlockActivated(
                    world,
                    hit.blockX,
                    hit.blockY,
                    hit.blockZ,
                    player,
                    hit.sideHit,
                    (float) f.x,
                    (float) f.y,
                    (float) f.z)) {
                    player.swingItem();
                    PacketCustom.sendToServer(
                        new C08PacketPlayerBlockPlacement(
                            hit.blockX,
                            hit.blockY,
                            hit.blockZ,
                            hit.sideHit,
                            player.inventory.getCurrentItem(),
                            (float) f.x,
                            (float) f.y,
                            (float) f.z));
                    return true;
                }
            }

            TileMultipart tile = TileMultipart.getOrConvertTile(world, pos);
            if (tile == null || !tile.canAddPart(part)) return false;

            if (!world.isRemote) {
                TileMultipart.addPart(world, pos, part);
                world.playSoundEffect(
                    pos.x + 0.5,
                    pos.y + 0.5,
                    pos.z + 0.5,
                    itemBlock.stepSound.func_150496_b(),
                    (itemBlock.stepSound.getVolume() + 1.0F) / 2.0F,
                    itemBlock.stepSound.getPitch() * 0.8F);
                if (!player.capabilities.isCreativeMode) {
                    held.stackSize--;
                    if (held.stackSize == 0) {
                        player.inventory.mainInventory[player.inventory.currentItem] = null;
                        MinecraftForge.EVENT_BUS.post(new PlayerDestroyItemEvent(player, held));
                    }
                }
            } else {
                player.swingItem();
                PacketHandler.INSTANCE.sendToServer(new PacketFMPPlaceBlock());
            }
            return true;
        }

        /**
         * Because vanilla is weird.
         */
        private static boolean ignoreActivate(Block block) {
            if (block instanceof BlockFence) return true;
            return false;
        }
    }
}

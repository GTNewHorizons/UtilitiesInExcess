package com.fouristhenumber.utilitiesinexcess.common.items.tools;

import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;

import com.fouristhenumber.utilitiesinexcess.config.items.invertedtools.RecallShearsConfig;
import com.gtnewhorizon.gtnhlib.api.ITranslucentItem;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class ItemRecallShears extends ItemShears implements ITranslucentItem {

    public static final String COOLDOWN_NBT_TAG = "uie:cooldown";
    private IIcon cooldownIcon;

    public ItemRecallShears() {
        setTextureName("utilitiesinexcess:recall_shears");
        setUnlocalizedName("recall_shears");
        if (RecallShearsConfig.INSTANCE.unbreakable) setMaxDamage(0);
    }

    @Override
    public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int p_77663_4_, boolean p_77663_5_) {
        if (stack.hasTagCompound()) {
            NBTTagCompound nbt = stack.getTagCompound();
            int cooldown = nbt.getInteger(COOLDOWN_NBT_TAG);
            if (cooldown > 0) {
                nbt.setInteger(COOLDOWN_NBT_TAG, cooldown - 1);
                stack.setTagCompound(nbt);
            }
        }
        super.onUpdate(stack, worldIn, entityIn, p_77663_4_, p_77663_5_);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer player, World world, int x, int y, int z, int side,
        float clickX, float clickY, float clickZ) {
        NBTTagCompound nbt = itemStack.hasTagCompound() ? itemStack.getTagCompound() : new NBTTagCompound();
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        float hardness = block.getPlayerRelativeBlockHardness(player, world, x, y, z);
        int miningLevel = block.getHarvestLevel(meta);
        if (!player.isSneaking() || nbt.getInteger(COOLDOWN_NBT_TAG) != 0
            || hardness <= 0
            || miningLevel > RecallShearsConfig.INSTANCE.toolLevel)
            return super.onItemUse(itemStack, player, world, x, y, z, side, clickX, clickY, clickZ);
        if (world.isRemote) {
            if (RecallShearsConfig.INSTANCE.spawnParticles) {
                world.spawnParticle("smoke", x + 0.5D, y + 0.5D, z + 0.5D, 0.0D, 0.0D, 0.0D);
            }
            return true;
        }
        if (!(player instanceof EntityPlayerMP serverPlayer)) return false;

        boolean harvested = serverPlayer.theItemInWorldManager.tryHarvestBlock(x, y, z);
        if (harvested) {
            world.notifyBlocksOfNeighborChange(x, y, z, block);
            nbt.setInteger(COOLDOWN_NBT_TAG, RecallShearsConfig.INSTANCE.cooldown);
            itemStack.setTagCompound(nbt);
        }
        return true;
    }

    @Override
    public int getHarvestLevel(ItemStack stack, String toolClass) {
        return RecallShearsConfig.INSTANCE.toolLevel;
    }

    @Override
    public boolean canHarvestBlock(Block block, ItemStack stack) {
        return true;
    }

    @Override
    public float getDigSpeed(ItemStack itemstack, Block block, int metadata) {
        float shearsSpeed = super.getDigSpeed(itemstack, block, metadata);
        if (shearsSpeed > 1.0F) return shearsSpeed;
        return block.getHarvestLevel(metadata) <= RecallShearsConfig.INSTANCE.toolLevel
            ? RecallShearsConfig.INSTANCE.efficiency
            : 1.0F;
    }

    @Override
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        cooldownIcon = register.registerIcon("utilitiesinexcess:recall_shears_cooldown");
    }

    @Override
    public IIcon getIcon(ItemStack stack, int pass) {
        if (stack.hasTagCompound()) {
            if (stack.getTagCompound()
                .getInteger(COOLDOWN_NBT_TAG) > 0) {
                return cooldownIcon;
            }
        }
        return super.getIcon(stack, pass);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean p_77624_4_) {
        if (RecallShearsConfig.INSTANCE.unbreakable)
            tooltip.add(EnumChatFormatting.RED + StatCollector.translateToLocalFormatted("uie.desc.item.unbreakable"));
    }

    // Unbreakable
    @Override
    public boolean isDamageable() {
        if (RecallShearsConfig.INSTANCE.unbreakable) return false;
        return super.isDamageable();
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack repairMaterial) {
        if (RecallShearsConfig.INSTANCE.unbreakable) return false;
        return super.getIsRepairable(stack, repairMaterial);
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        if (RecallShearsConfig.INSTANCE.unbreakable) return false;
        return super.showDurabilityBar(stack);
    }
    //

    @SuppressWarnings("unused")
    @EventBusSubscriber
    public static class Events {

        @EventBusSubscriber.Condition
        public static boolean shouldSubscribe() {
            return RecallShearsConfig.INSTANCE.enable;
        }

        @SubscribeEvent
        public static void onBlockBroken(BlockEvent.HarvestDropsEvent event) {
            if (event.harvester == null) return;
            if (event.harvester.getHeldItem() == null) return;

            if (event.harvester.getHeldItem()
                .getItem() instanceof ItemRecallShears) {
                EntityPlayer player = event.harvester;

                AxisAlignedBB dropSearchArea = AxisAlignedBB
                    .getBoundingBox(event.x - 1, event.y - 1, event.z - 1, event.x + 1, event.y + 1, event.z + 1);
                List<EntityItem> foundItems = event.world.getEntitiesWithinAABBExcludingEntity(player, dropSearchArea)
                    .stream()
                    .filter(EntityItem.class::isInstance)
                    .map(EntityItem.class::cast)
                    .filter(entityItem -> entityItem.age == 0)
                    .collect(Collectors.toList());
                for (EntityItem item : foundItems) {
                    if (!event.world.isRemote) item.setPosition(player.posX, player.posY, player.posZ);
                }

                for (ItemStack drop : event.drops) {
                    if (!player.inventory.addItemStackToInventory(drop)) {
                        // Not player.entityDropItem(drop, 0.0f); cause i don't want the pickup delay:P
                        EntityItem entityitem = new EntityItem(
                            player.worldObj,
                            player.posX,
                            player.posY,
                            player.posZ,
                            drop);
                        player.worldObj.spawnEntityInWorld(entityitem);
                    }
                }
                player.inventoryContainer.detectAndSendChanges();
                event.drops.clear();
            }
        }
    }
}

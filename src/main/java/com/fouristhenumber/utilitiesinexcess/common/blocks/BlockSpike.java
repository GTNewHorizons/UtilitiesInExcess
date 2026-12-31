package com.fouristhenumber.utilitiesinexcess.common.blocks;

import static com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSpike.SpikeType.DIAMOND;
import static com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSpike.SpikeType.GOLD;
import static com.fouristhenumber.utilitiesinexcess.common.blocks.BlockSpike.SpikeType.WOOD;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import com.fouristhenumber.utilitiesinexcess.common.tileentities.TileEntitySpike;
import com.fouristhenumber.utilitiesinexcess.config.blocks.BlockConfig;
import com.fouristhenumber.utilitiesinexcess.mixins.early.minecraft.accessors.AccessorEntityLivingBase;
import com.google.common.collect.Multimap;
import com.gtnewhorizon.gtnhlib.client.model.ModelISBRH;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;

@Optional.Interface(iface = "mcp.mobius.waila.api.IWailaDataProvider", modid = "Waila")
public class BlockSpike extends Block implements IWailaDataProvider {

    public BlockSpike(SpikeType spikeType, String name) {
        super(spikeType.material.getMaterial());
        this.spikeType = spikeType;
        setBlockName(name);
        setBlockTextureName("utilitiesinexcess:models/wood_spike");
        setHardness(spikeType.material.getBlockHardness(null, 0, 0, 0));
        setResistance(spikeType.material.getExplosionResistance(null));
        setHarvestLevel(spikeType.material.getHarvestTool(0), spikeType.material.getHarvestLevel(0));
    }

    private final SpikeType spikeType;

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntitySpike(spikeType);
    }

    public static int getMetaFromFacing(ForgeDirection facing) {
        return switch (facing) {
            case UP -> 0;
            case DOWN -> 1;
            default -> facing.ordinal();
        };
    }

    public static ForgeDirection getFacingFromMeta(int meta) {
        return switch (meta) {
            case 1 -> ForgeDirection.DOWN;
            case 2, 3, 4, 5 -> ForgeDirection.getOrientation(meta);
            default -> ForgeDirection.UP;
        };
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return getMetaFromFacing(ForgeDirection.getOrientation(side));
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntitySpike spike) {
                ItemStack copy = stack.copy();
                copy.stackSize = 1;
                spike.setFakeWeapon(copy);
            }
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote) {
            if (world.getTileEntity(x, y, z) instanceof TileEntitySpike spike) {
                spike.damageEntity(entity);
            }
        }
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity collider) {
        AxisAlignedBB fullBox = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
        if (fullBox.intersectsWith(mask)) {
            list.add(fullBox);
        }

        if (collider instanceof EntityLivingBase) {
            ForgeDirection facing = getFacingFromMeta(world.getBlockMetadata(x, y, z));
            double inset = 0.05;
            double insetX = facing.offsetX == 0 ? inset : 0;
            double insetY = facing.offsetY == 0 ? inset : 0;
            double insetZ = facing.offsetZ == 0 ? inset : 0;
            AxisAlignedBB damageBox = fullBox.contract(insetX, insetY, insetZ);

            if (damageBox.intersectsWith(mask)) {
                TileEntity te = world.getTileEntity(x, y, z);
                if (te instanceof TileEntitySpike spike) {
                    spike.damageEntity(collider);
                }
            }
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
        ItemStack drop = new ItemStack(this);

        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntitySpike spike) {
            ItemStack stack = spike.getFakeWeapon();
            if (stack != null) {
                drop = stack.copy();
            }
        }

        drops.add(drop);
        return drops;
    }

    @Override
    public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        if (spikeType == SpikeType.WOOD) {
            return 20;
        } else {
            return 0;
        }
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        if (spikeType == SpikeType.WOOD) {
            return 5;
        } else {
            return 0;
        }
    }

    public SpikeType getSpikeType() {
        return spikeType;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return ModelISBRH.JSON_ISBRH_ID;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    private final static IIcon[] icons = new IIcon[4];

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        icons[0] = reg.registerIcon("utilitiesinexcess:models/wood_spike");
        icons[1] = reg.registerIcon("utilitiesinexcess:models/iron_spike");
        icons[2] = reg.registerIcon("utilitiesinexcess:models/gold_spike");
        icons[3] = reg.registerIcon("utilitiesinexcess:models/diamond_spike");
        super.registerBlockIcons(reg);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return switch (spikeType) {
            case WOOD -> icons[0];
            case IRON -> icons[1];
            case GOLD -> icons[2];
            case DIAMOND -> icons[3];
        };
    }

    public enum SpikeType {

        WOOD(Blocks.planks, 0.5F),
        IRON(Blocks.iron_block, 6F),
        GOLD(Blocks.gold_block, 4F),
        DIAMOND(Blocks.diamond_block, 7F);

        final Block material;
        final float damage;

        SpikeType(Block material, float damage) {
            this.material = material;
            this.damage = damage;
        }
    }

    public static class ItemSpike extends ItemBlock {

        private final float attackDamage;

        public ItemSpike(Block block) {
            super(block);
            this.setHasSubtypes(true);
            this.setMaxDamage(0);

            BlockSpike spike = (BlockSpike) block;
            this.attackDamage = spike.getSpikeType().damage;
        }

        @Override
        public int getItemEnchantability() {
            return 10;
        }

        @Override
        public boolean isItemTool(ItemStack p_77616_1_) {
            return true;
        }

        @Override
        public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
            Multimap<String, AttributeModifier> map = super.getAttributeModifiers(stack);

            map.put(
                SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
                new AttributeModifier(field_111210_e, "Spike Weapon modifier", this.attackDamage, 0));
            return map;
        }
    }

    @SuppressWarnings("unused")
    @EventBusSubscriber
    public static class Events {

        @EventBusSubscriber.Condition
        public static boolean shouldSubscribe() {
            return BlockConfig.spikes.enableDiamondSpike || BlockConfig.spikes.enableGoldSpike
                || BlockConfig.spikes.enableIronSpike
                || BlockConfig.spikes.enableWoodenSpike;
        }

        @SubscribeEvent
        public static void onLivingDeath(LivingDeathEvent event) {
            if (!(event.source.getEntity() instanceof EntityPlayer player)) return;
            if (!(event.entityLiving instanceof EntityLiving entity)) return;

            ItemStack weapon = player.getHeldItem();
            if (weapon == null || !(weapon.getItem() instanceof BlockSpike.ItemSpike spike)) return;

            BlockSpike.SpikeType type = ((BlockSpike) spike.field_150939_a).getSpikeType();

            if (type != DIAMOND) {
                entity.recentlyHit = 0;
            }
            if (type == GOLD) {
                int xp = ((AccessorEntityLivingBase) entity).accessGetExperiencePoints(player);

                while (xp > 0) {
                    int j = EntityXPOrb.getXPSplit(xp);
                    xp -= j;
                    entity.worldObj
                        .spawnEntityInWorld(new EntityXPOrb(entity.worldObj, entity.posX, entity.posY, entity.posZ, j));
                }
            }
        }

        @SubscribeEvent
        public static void onLivingAttack(LivingAttackEvent event) {
            if (!(event.source.getEntity() instanceof EntityPlayer player)) return;

            ItemStack weapon = player.getHeldItem();
            if (weapon == null || !(weapon.getItem() instanceof BlockSpike.ItemSpike spike)) return;

            if (((BlockSpike) spike.field_150939_a).getSpikeType() != WOOD) return;

            EntityLivingBase target = event.entityLiving;
            float base = (float) player.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .getAttributeValue();
            float ench = EnchantmentHelper.getEnchantmentModifierLiving(player, target);
            float total = base + ench;

            // If attack would kill, cancel
            if (target.getHealth() - total <= 0.01F) {
                event.setCanceled(true);
            }
        }
    }

    @Optional.Method(modid = "Waila")
    @Override
    public List<String> getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        NBTTagList list = (NBTTagList) accessor.getNBTData()
            .getTag("ench");
        if (list == null) {
            return currentTip;
        }

        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            short id = tag.getShort("id");
            short level = tag.getShort("lvl");
            currentTip.add(Enchantment.enchantmentsList[id].getTranslatedName(level));
        }
        return currentTip;
    }

    @Optional.Method(modid = "Waila")
    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, int x,
        int y, int z) {
        NBTTagList enchants = ((TileEntitySpike) te).getFakeWeapon()
            .getEnchantmentTagList();
        if (enchants == null) {
            return tag;
        }
        tag.setTag("ench", enchants);
        return tag;
    }

    // <editor-fold desc="IWailaDataProvider Stubs" defaultstate="collapsed">
    @Optional.Method(modid = "Waila")
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Optional.Method(modid = "Waila")
    public List<String> getWailaHead(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currentTip;
    }

    @Optional.Method(modid = "Waila")
    public List<String> getWailaTail(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currentTip;
    }
    // </editor-fold>
}

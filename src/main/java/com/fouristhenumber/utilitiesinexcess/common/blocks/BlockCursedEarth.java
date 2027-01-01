package com.fouristhenumber.utilitiesinexcess.common.blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockMobSpawner;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.fouristhenumber.utilitiesinexcess.config.blocks.CursedEarthConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockCursedEarth extends Block {

    private static final String DESPAWN_TIME_KEY = "UIECursedEarthDespawnTime";

    public final boolean blessed;

    public IIcon sideTexture;

    // Most of the logic for cursed earth interactions with spawners is
    // implemented in mixins.early.minecraft.CursedEarthSpawner
    public BlockCursedEarth(boolean blessed) {
        super(Material.ground);
        this.blessed = blessed;
        if (!blessed) {
            setBlockName("cursed_earth");
            setBlockTextureName("utilitiesinexcess:cursed_earth");
            this.setStepSound(soundTypeGravel);
        } else {
            setBlockName("cursed_earth.blessed");
            setBlockTextureName("utilitiesinexcess:blessed_earth");
            this.setStepSound(soundTypeCloth);
        }
        this.setHardness(0.5F);
        this.setResistance(100.0F);
        this.setTickRandomly(true);
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        for (int i = 0; i < (blessed ? 2 : 4); i++) {
            double px = x + random.nextFloat();
            double py = y + random.nextFloat();
            double pz = z + random.nextFloat();
            double vx = (random.nextFloat() - 0.5) * 0.5;
            double vy = (random.nextFloat() - 0.5) * 0.5;
            double vz = (random.nextFloat() - 0.5) * 0.5;
            if (blessed) {
                world.spawnParticle("enchantmenttable", px, py + 0.7, pz, vx, vy, vz);
            } else {
                world.spawnParticle("portal", px, py, pz, vx, vy, vz);
            }
        }
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(Blocks.dirt, 1));
        return drops;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        super.updateTick(world, x, y, z, random);
        if (world.isRemote) return;
        tryBurn(world, x, y, z, random);
        trySpawnMob(world, x, y, z, random);
        if (CursedEarthConfig.INSTANCE.cursedEarthSpreads) trySpread(world, x, y, z, random);
    }

    public void trySpread(World world, int x, int y, int z, Random random) {
        // Basically just vanilla grass spreading logic
        for (int l = 0; l < 4; ++l) {
            int i = x + random.nextInt(3) - 1;
            int j = y + random.nextInt(5) - 3;
            int k = z + random.nextInt(3) - 1;

            Block block = world.getBlock(i, j, k);

            if ((block == Blocks.grass || block == Blocks.dirt)) {
                if ((!blessed && world.getBlockLightOpacity(i, j + 1, k) <= 2)
                    || blessed && world.getBlockLightOpacity(i, j + 1, k) >= 8) {
                    world.setBlock(i, j, k, this);
                }
            } else if (CursedEarthConfig.INSTANCE.volatileReaction) {
                if ((blessed && block == ModBlocks.CURSED_EARTH.get())
                    || (!blessed && block == ModBlocks.BLESSED_EARTH.get())) {
                    world.setBlockToAir(i, j, k);
                    world.newExplosion(null, i + 0.5D, j + 0.5D, k + 0.5D, 4.0F, true, true);
                }
            }
        }
    }

    public void trySpawnMob(World world, int x, int y, int z, Random random) {
        if (!world.isAirBlock(x, y + 1, z)) return;
        int light = world.getBlockLightValue(x, y + 1, z);
        if ((light >= 8 && !blessed) || light < 8 && blessed) return;
        if (!world.getGameRules()
            .getGameRuleBooleanValue("doMobSpawning")) return;
        if (world.difficultySetting == EnumDifficulty.PEACEFUL && !blessed) return;
        if (random.nextInt(100) >= (blessed ? CursedEarthConfig.INSTANCE.blessedEarthSpawnRate
            : CursedEarthConfig.INSTANCE.cursedEarthSpawnRate)) return;

        AxisAlignedBB spawnArea = AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 2, z + 1);
        List<EntityLiving> entitiesAbove = world.getEntitiesWithinAABB(EntityLiving.class, spawnArea);
        if (!entitiesAbove.isEmpty()) return;

        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        List<BiomeGenBase.SpawnListEntry> monsterList = blessed ? biome.getSpawnableList(EnumCreatureType.creature)
            : biome.getSpawnableList(EnumCreatureType.monster);

        if (monsterList == null || monsterList.isEmpty()) return;

        BiomeGenBase.SpawnListEntry spawnEntry = monsterList.get(random.nextInt(monsterList.size()));

        EntityLiving mob;
        try {
            mob = spawnEntry.entityClass.getConstructor(World.class)
                .newInstance(world);
        } catch (Exception e) {
            UtilitiesInExcess.LOG.error("Error while spawning mob {}", spawnEntry);
            UtilitiesInExcess.LOG.error(e.getStackTrace());
            return;
        }

        mob.setLocationAndAngles(
            x + 0.5D,
            y + 1D,
            z + 0.5D,
            MathHelper.wrapAngleTo180_float(random.nextFloat() * 360.0F),
            0.0F);

        // These are checks copied from EntityLiving.getCanSpawnHere(). We don't call it directly
        // because many of the overrides check additional conditions like that the block is Blocks.grass
        if (world.checkNoEntityCollision(mob.boundingBox) && world.getCollidingBoundingBoxes(mob, mob.boundingBox)
            .isEmpty() && !world.isAnyLiquid(mob.boundingBox)) {
            onMobSpawned(mob);
            world.spawnEntityInWorld(mob);
        }
    }

    /**
     * Applies this earth's effects to a mob about to be spawned either by the block itself or by a spawner
     */
    public void onMobSpawned(EntityLiving mob) {
        mob.getEntityData()
            .setLong(
                DESPAWN_TIME_KEY,
                mob.worldObj.getTotalWorldTime() + CursedEarthConfig.INSTANCE.cursedEarthDespawnTime);
        mob.forceSpawn = true;
        mob.func_110163_bv();

        if (blessed) {
            mob.addPotionEffect(new PotionEffect(Potion.regeneration.id, 72000, 1));
            return;
        }

        mob.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 7200, 1));
        mob.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 7200, 1));
        mob.addPotionEffect(new PotionEffect(Potion.resistance.id, 40, 0));
    }

    public void tryBurn(World world, int x, int y, int z, Random random) {
        Block aboveBlock = world.getBlock(x, y + 1, z);
        if (world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN) && !(aboveBlock instanceof BlockMobSpawner)) {
            world.setBlock(x, y, z, Blocks.dirt);
            return;
        }

        if (blessed && !CursedEarthConfig.INSTANCE.enableBlessedEarthBurn) return;

        if (world.isAirBlock(x, y + 1, z) && shouldBurn(world, x, y, z)) {
            world.setBlock(x, y + 1, z, Blocks.fire);
            return;
        }

        if (aboveBlock instanceof BlockFire) {
            world.setBlock(x, y, z, Blocks.dirt);
        }
    }

    public boolean shouldBurn(World world, int x, int y, int z) {
        if (world.provider.hasNoSky || !world.canBlockSeeTheSky(x, y + 1, z)) return false;
        boolean lit = world.getSavedLightValue(EnumSkyBlock.Sky, x, y + 1, z) - world.skylightSubtracted >= 8;
        // Burns if blessed and in moonlight or cursed and in sunlight
        return blessed ^ lit;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon(this.getTextureName() + "_top");
        this.sideTexture = reg.registerIcon(this.getTextureName() + "_side");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 1 ? this.blockIcon : (side == 0 ? Blocks.dirt.getBlockTextureFromSide(side) : this.sideTexture);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(IBlockAccess worldIn, int x, int y, int z, int side) {
        return getIcon(side, 0);
    }

    @Override
    public boolean isFlammable(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        return face == ForgeDirection.UP;
    }

    @SuppressWarnings("unused")
    @EventBusSubscriber
    public static class Events {

        @EventBusSubscriber.Condition
        public static boolean shouldSubscribe() {
            return CursedEarthConfig.INSTANCE.enableCursedEarth;
        }

        @SubscribeEvent
        public static void despawnCursedMobs(LivingUpdateEvent event) {
            if (event.entityLiving.ticksExisted % 20 != 0 || event.entityLiving.worldObj.isRemote) return;
            if (!(event.entityLiving instanceof EntityLiving mob)) return;
            if (!mob.getEntityData()
                .hasKey(DESPAWN_TIME_KEY)) return;

            if (mob.worldObj.getTotalWorldTime() >= mob.getEntityData()
                .getLong(DESPAWN_TIME_KEY)) {
                mob.setDead();
            }
        }
    }
}

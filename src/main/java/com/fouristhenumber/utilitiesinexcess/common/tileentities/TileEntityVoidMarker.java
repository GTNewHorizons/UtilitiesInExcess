package com.fouristhenumber.utilitiesinexcess.common.tileentities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.WorldEvent;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;
import com.fouristhenumber.utilitiesinexcess.common.tileentities.utils.IFacingTE;
import com.fouristhenumber.utilitiesinexcess.config.blocks.VoidQuarryConfig;
import com.fouristhenumber.utilitiesinexcess.utils.DirectionUtil;
import com.fouristhenumber.utilitiesinexcess.utils.Tuple;
import com.gtnewhorizon.gtnhlib.blockpos.BlockPos;
import com.gtnewhorizon.gtnhlib.chat.customcomponents.ChatComponentNumber;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;

public class TileEntityVoidMarker extends TileEntity implements IFacingTE {

    public static final ForgeDirection[] HORIZONTAL_DIRECTIONS = new ForgeDirection[] { ForgeDirection.NORTH,
        ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST };
    public static final ConcurrentHashMap<Integer, ConcurrentHashMap<BlockPos, TileEntityVoidMarker>> registeredMarkers = new ConcurrentHashMap<>();

    public final HashMap<ForgeDirection, Tuple<@Nullable TileEntityVoidMarker, BlockPos>> alignedMarkers = new HashMap<>();
    private ForgeDirection facing = ForgeDirection.UNKNOWN;
    private int activeDirections = 0;
    public MarkerOperationMode operationMode = MarkerOperationMode.DEFAULT;
    private boolean hasChangedMode = false;
    private int cuboidSize = 16;

    @Override
    public void validate() {
        super.validate();
        if (worldObj.isRemote) return;
        // Always update the marker for the current position, for world load and stale cases
        getRegistryForDimension().put(new BlockPos(xCoord, yCoord, zCoord), this);
    }

    // Helper to get the marker register for the current dimension
    private ConcurrentHashMap<BlockPos, TileEntityVoidMarker> getRegistryForDimension() {
        int dim = worldObj.provider.dimensionId;
        return registeredMarkers.computeIfAbsent(dim, k -> new ConcurrentHashMap<>());
    }

    public @Nullable List<Vector2i> checkForBoundary(ForgeDirection starterFacing, @Nullable EntityPlayer player) {
        return switch (operationMode) {
            case DEFAULT -> boundaryFromThree(starterFacing);
            case SINGLE -> boundaryForSizedCuboid(starterFacing);
            case ARBITRARY_LOOP -> boundaryForArbitraryLoop(player);
        };
    }

    private @Nullable List<Vector2i> boundaryFromThree(ForgeDirection starterFacing) {
        for (ForgeDirection dir : HORIZONTAL_DIRECTIONS) {
            // Don't check the direction back towards the quarry
            if (dir == starterFacing.getOpposite()) continue;

            Tuple<TileEntityVoidMarker, BlockPos> secondCorner = alignedMarkers.getOrDefault(dir, null);
            if (secondCorner != null && secondCorner.getKey() != null) {
                Tuple<TileEntityVoidMarker, BlockPos> thirdCorner = Optional
                    .ofNullable(secondCorner.getKey().alignedMarkers.getOrDefault(DirectionUtil.turnRight90(dir), null))
                    .orElse(secondCorner.getKey().alignedMarkers.getOrDefault(DirectionUtil.turnLeft90(dir), null));
                if (thirdCorner != null) {
                    return Stream
                        .of(
                            new Vector2i(this.xCoord, this.zCoord),
                            new Vector2i(thirdCorner.getValue().x, thirdCorner.getValue().z))
                        .collect(Collectors.toList());
                }
            }
        }
        return null;
    }

    private List<Vector2i> boundaryForSizedCuboid(ForgeDirection facing) {
        BlockPos otherCorner = DirectionUtil
            .offsetByForward(this.xCoord, this.yCoord, this.zCoord, facing, cuboidSize, 0);
        otherCorner = DirectionUtil.offsetByRight(otherCorner, facing, cuboidSize, 0);
        return Stream.of(new Vector2i(this.xCoord, this.zCoord), new Vector2i(otherCorner.x, otherCorner.z))
            .collect(Collectors.toList());
    }

    public List<Vector2i> boundaryForArbitraryLoop(@Nullable EntityPlayer player) {
        ArrayList<StackEntry> stack = new ArrayList<>();
        stack.add(new StackEntry(new LinkedHashMap<>(), this));
        StackEntry lastVisited = stack.getFirst();
        Set<TileEntityVoidMarker> markerChain = null;
        int searchSteps = 0;

        searchStack: while (!stack.isEmpty() && searchSteps < 10) {
            StackEntry entry = stack.remove(stack.size() - 1);
            lastVisited = entry;
            searchSteps++;

            if (entry.current.operationMode != MarkerOperationMode.ARBITRARY_LOOP) {
                // Set to arbitrary loop mode to avoid automatic linking to more than 2 directions
                entry.current.operationMode = MarkerOperationMode.ARBITRARY_LOOP;
            }

            // If we have no discovered aligned markers yet, or the only discovered marker
            // is the one we came from (a single back-connection), refresh discovery so we
            // can populate any missing/stale connections (e.g. after chunk reload).
            if (entry.current.alignedMarkers.isEmpty() || entry.current.alignedMarkers.size() == 1
                && (entry.lastVisited == null || (entry.current.alignedMarkers.get(entry.lastVisited.getValue()) != null
                    && entry.current.alignedMarkers.get(entry.lastVisited.getValue())
                        .getKey() == entry.lastVisited.getKey()))) {
                entry.current.checkForAlignedMarkers(entry.current.getActiveDirsFromMeta(), false, true);
            }

            int realizedDirections = 0;
            for (Map.Entry<ForgeDirection, Tuple<@Nullable TileEntityVoidMarker, BlockPos>> otherMarker : entry.current.alignedMarkers
                .entrySet()) {
                if (otherMarker.getValue()
                    .getKey() != null) {
                    // Has not already been visited & we have not already queued 2 new directions from this marker
                    // (avoid markers with >2 connections)
                    if (!entry.visitedMarkers.containsKey(
                        otherMarker.getValue()
                            .getKey())
                        && realizedDirections < 2) {
                        @SuppressWarnings("unchecked") // Same type
                        LinkedHashMap<TileEntityVoidMarker, ForgeDirection> visitedMarkers = (LinkedHashMap<TileEntityVoidMarker, ForgeDirection>) entry.visitedMarkers
                            .clone();
                        StackEntry stackEntry = new StackEntry(
                            visitedMarkers,
                            otherMarker.getValue()
                                .getKey(),
                            entry.current,
                            otherMarker.getKey()
                                .getOpposite());
                        stack.add(stackEntry);
                        realizedDirections++;
                        continue;
                    }

                    // Check if we have completed a loop by arriving at the starter from a different direction
                    if (otherMarker.getValue()
                        .getKey() == this
                        && entry.visitedMarkers.get(
                            otherMarker.getValue()
                                .getKey())
                            != otherMarker.getKey()
                        && !entry.visitedMarkers.isEmpty()) {
                        // Append the last marker
                        entry.visitedMarkers.put(entry.current, otherMarker.getKey());
                        markerChain = entry.visitedMarkers.keySet();
                        break searchStack;
                    }
                }
            }
        }

        if (markerChain != null) {
            ArrayList<Vector2i> pointChain = new ArrayList<>(markerChain.size());
            markerChain.forEach((e) -> pointChain.add(new Vector2i(e.xCoord, e.zCoord)));
            return pointChain;
        }

        if (player != null) player.addChatComponentMessage(
            new ChatComponentTranslation(
                "uie.gui.text.quarry.scanmessage.5",
                lastVisited.current.xCoord,
                lastVisited.current.yCoord,
                lastVisited.current.zCoord));

        // Spawn particles to show where the chain broke
        for (Object obj : worldObj.playerEntities) {
            EntityPlayerMP playerMP = (EntityPlayerMP) obj;
            double distance = playerMP.getDistanceSq(
                lastVisited.current.xCoord + 0.5,
                lastVisited.current.yCoord + 3.25,
                lastVisited.current.zCoord + 0.5);
            if (distance < 1024) { // 32 block range
                S2APacketParticles packet = new S2APacketParticles(
                    "flame",
                    (float) (lastVisited.current.xCoord + 0.5),
                    (float) (lastVisited.current.yCoord + 3.25),
                    (float) (lastVisited.current.zCoord + 0.5),
                    0.0F,
                    1F,
                    0.0F,
                    0.04F, // speed
                    400 // count
                );
                playerMP.playerNetServerHandler.sendPacket(packet);
            }
        }

        return null;
    }

    private static class StackEntry {

        // A map of previously visited markers further down the stack & the direction they were visited from
        LinkedHashMap<TileEntityVoidMarker, ForgeDirection> visitedMarkers;
        TileEntityVoidMarker current;
        Tuple<TileEntityVoidMarker, ForgeDirection> lastVisited;

        StackEntry(LinkedHashMap<TileEntityVoidMarker, ForgeDirection> visitedMarkers, TileEntityVoidMarker current) {
            this.visitedMarkers = visitedMarkers;
            this.current = current;
            this.lastVisited = null;
        }

        StackEntry(LinkedHashMap<TileEntityVoidMarker, ForgeDirection> visitedMarkers, TileEntityVoidMarker current,
            TileEntityVoidMarker previous, ForgeDirection previousDir) {
            this(visitedMarkers, current);
            this.visitedMarkers.put(previous, previousDir);
            lastVisited = new Tuple<>(previous, previousDir);
        }
    }

    public void checkForAlignedMarkers() {
        this.checkForAlignedMarkers(HORIZONTAL_DIRECTIONS, false, false);
    }

    /**
     * Checks for and establishes connections to aligned markers in the specified directions.
     * <p>
     * This method performs two main operations:
     * <p>
     * Attempts to resolve any null aligned markers by loading their chunks and retrieving
     * the actual {@link TileEntityVoidMarker} instances from saved positions.</li>
     *
     * Scans the dimension registry for new markers that can be connected in the given directions,
     * respecting ARBITRARY_LOOP operation mode constraints.</li>
     *
     * @param dirs                The {@link ForgeDirection}s to check for aligned markers
     * @param onlyValidate        If true, only validates existing connections without establishing new ones
     * @param forceMetaDirections If true, only accepts connections where the target marker's metadata
     *                            indicates a connection back to this marker - meant to be used to restore stale
     *                            connections
     *
     * @see #setAlignedMarker(ForgeDirection, TileEntityVoidMarker)
     * @see #removeAlignedMarker(ForgeDirection)
     */
    public void checkForAlignedMarkers(@NotNull ForgeDirection[] dirs, boolean onlyValidate,
        boolean forceMetaDirections) {
        ConcurrentHashMap<BlockPos, TileEntityVoidMarker> dimRegistry = getRegistryForDimension();

        // First try to resolve any null aligned markers from saved positions
        for (Map.Entry<ForgeDirection, Tuple<@Nullable TileEntityVoidMarker, BlockPos>> entry : new ArrayList<>(
            alignedMarkers.entrySet())) {
            if (entry.getValue()
                .getKey() == null) {
                BlockPos alignedMarkerPos = entry.getValue()
                    .getValue();
                worldObj.getChunkProvider()
                    .loadChunk(alignedMarkerPos.x >> 4, alignedMarkerPos.z >> 4);
                TileEntity te = worldObj.getTileEntity(alignedMarkerPos.x, alignedMarkerPos.y, alignedMarkerPos.z);
                if (te instanceof TileEntityVoidMarker marker) {
                    setAlignedMarker(entry.getKey(), marker);
                    marker.setAlignedMarker(
                        entry.getKey()
                            .getOpposite(),
                        this);
                } else {
                    removeAlignedMarker(entry.getKey());
                }
            }
        }

        // Now check for any aligned markers in the given directions
        for (ForgeDirection dir : dirs) {
            if (!alignedMarkers.containsKey(dir)) {
                for (Map.Entry<BlockPos, @Nullable TileEntityVoidMarker> entry : dimRegistry.entrySet()) {
                    if (operationMode == MarkerOperationMode.ARBITRARY_LOOP && alignedMarkers.size() >= 2) {
                        // In arbitrary loop mode, only allow 2 connections
                        break;
                    }
                    if (entry.getValue() != null && entry.getValue() != this
                        && !entry.getValue().alignedMarkers.containsKey(dir.getOpposite())
                        && entry.getKey().y == this.yCoord
                        && (entry.getKey().x == this.xCoord || entry.getKey().z == this.zCoord)) {
                        int dx = entry.getKey().x - this.xCoord;
                        int dz = entry.getKey().z - this.zCoord;

                        // Don't want markers right next to us
                        if (Math.max(Math.abs(dx), Math.abs(dz)) < 2) continue;

                        ForgeDirection markerDirection;
                        if (dx == 0) {
                            markerDirection = dz > 0 ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
                        } else {
                            markerDirection = dx > 0 ? ForgeDirection.EAST : ForgeDirection.WEST;
                        }
                        if (markerDirection == dir) {
                            if (forceMetaDirections
                                && (worldObj.getBlockMetadata(entry.getKey().x, entry.getKey().y, entry.getKey().z)
                                    & (1 << (dir.getOpposite()
                                        .ordinal() - 2)))
                                    == 0) {
                                // The other marker's metadata does not indicate a (stale) connection to us, skip
                                continue;
                            }
                            // If this other marker is in loop mode only link if it has free connections (less than 2)
                            if (!onlyValidate && (entry.getValue().operationMode != MarkerOperationMode.ARBITRARY_LOOP
                                || entry.getValue().alignedMarkers.size() < 2)) {
                                setAlignedMarker(dir, entry.getValue());
                                entry.getValue()
                                    .setAlignedMarker(dir.getOpposite(), this);
                                // If we aren't in loop mode and just linked to a marker in loop mode, switch to loop
                                // mode (if we have less than 3 connections)
                                if (entry.getValue().operationMode == MarkerOperationMode.ARBITRARY_LOOP
                                    && this.operationMode != MarkerOperationMode.ARBITRARY_LOOP
                                    && this.alignedMarkers.size() < 3) {
                                    this.operationMode = MarkerOperationMode.ARBITRARY_LOOP;
                                }
                            } else if (!entry.getValue().alignedMarkers.containsKey(dir.getOpposite())
                                && (worldObj.getBlockMetadata(entry.getKey().x, entry.getKey().y, entry.getKey().z)
                                    & (1 << (dir.getOpposite()
                                        .ordinal() - 2)))
                                    != 0) {
                                        // Does the active store for this marker not contain us & but the metadata does?
                                        // Suggests we reloaded with previous connections,
                                        // and since we would usually link from "this" to "entry" unlink (just from the
                                        // meta) instead
                                        entry.getValue()
                                            .removeAlignedMarker(dir.getOpposite());
                                        entry.getValue()
                                            .checkForAlignedMarkers();
                                    }
                        }
                    }
                }
            }
        }

        // Finally check if the block metadata matches the active directions
        if (worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) != this.activeDirections) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, this.activeDirections, 2);
        }
    }

    public void setAlignedMarker(ForgeDirection dir, TileEntityVoidMarker marker) {
        alignedMarkers.put(dir, new Tuple<>(marker, new BlockPos(marker.xCoord, marker.yCoord, marker.zCoord)));
        int prevActiveDirs = this.activeDirections;
        this.activeDirections |= 1 << (dir.ordinal() - 2);
        if (prevActiveDirs != activeDirections) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, this.activeDirections, 2);
        }
    }

    public void removeAlignedMarker(ForgeDirection dir) {
        alignedMarkers.remove(dir);
        int prevActiveDirs = this.activeDirections;
        this.activeDirections &= ~(1 << (dir.ordinal() - 2));
        if (prevActiveDirs != activeDirections) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, this.activeDirections, 2);
        }
    }

    public ForgeDirection[] getActiveDirsFromMeta() {
        // Make sure the loaded meta matches the blocks meta
        if (worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord)
            .equals(ModBlocks.VOID_MARKER.get())
            && worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) != this.activeDirections) {
            this.activeDirections = worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
        }

        List<ForgeDirection> activeDirList = new ArrayList<>();
        for (ForgeDirection dir : HORIZONTAL_DIRECTIONS) {
            // Is the bit for this direction set?
            if ((activeDirections & (1 << (dir.ordinal() - 2))) != 0) {
                activeDirList.add(dir);
            }
        }
        return activeDirList.toArray(new ForgeDirection[0]);
    }

    public void teardownConnections() {
        checkForAlignedMarkers(getActiveDirsFromMeta(), true, false);
        getRegistryForDimension().remove(new BlockPos(this.xCoord, this.yCoord, this.zCoord));
        for (Map.Entry<ForgeDirection, Tuple<@Nullable TileEntityVoidMarker, BlockPos>> alignedMarker : alignedMarkers
            .entrySet()) {
            TileEntityVoidMarker markerTE = alignedMarker.getValue()
                .getKey();
            if (markerTE != null) {
                markerTE.removeAlignedMarker(
                    alignedMarker.getKey()
                        .getOpposite());
                markerTE.checkForAlignedMarkers();
            } else {
                BlockPos alignedMarkerPos = alignedMarker.getValue()
                    .getValue();
                TileEntity te = worldObj.getTileEntity(alignedMarkerPos.x, alignedMarkerPos.y, alignedMarkerPos.z);
                if (te instanceof TileEntityVoidMarker marker) {
                    marker.removeAlignedMarker(
                        alignedMarker.getKey()
                            .getOpposite());
                    marker.checkForAlignedMarkers();
                }
            }
        }
        alignedMarkers.clear();
    }

    public IChatComponent getMode() {
        return switch (operationMode) {
            case DEFAULT -> new ChatComponentTranslation("uie.gui.text.quarry.marker_mode.1.2");
            case SINGLE -> new ChatComponentTranslation(
                "uie.gui.text.quarry.marker_mode.2.2",
                new ChatComponentNumber(this.cuboidSize));
            case ARBITRARY_LOOP -> new ChatComponentTranslation("uie.gui.text.quarry.marker_mode.3.2");
        };
    }

    public void rotateMode() {
        // Don't change the mode the first time, want them to be able to read the default
        if (!hasChangedMode) {
            hasChangedMode = true;
            return;
        }
        int ord = operationMode.ordinal() + 1;
        if (ord >= MarkerOperationMode.values().length) {
            ord = 0;
        }
        operationMode = MarkerOperationMode.values()[ord];
    }

    public int increaseCuboidSize() {
        int nextSize = cuboidSize * 2;
        cuboidSize = nextSize > 512 ? 2 : cuboidSize * 2;
        return cuboidSize;
    }

    // IFacingTE
    @Override
    public ForgeDirection getFacing() {
        return this.facing;
    }

    @Override
    public void setFacing(ForgeDirection newFacing) {
        this.facing = newFacing;
    }

    // TileEntity
    @Override
    public void invalidate() {
        super.invalidate();
        if (!worldObj.isRemote) {
            teardownConnections();
        }
    }

    @Override
    public void onChunkUnload() {
        super.onChunkUnload();
        if (!worldObj.isRemote) {
            teardownConnections();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        readFacingFromNBT(compound);
        this.activeDirections = compound.getInteger("meta");
        int dim = compound.getInteger("dim");
        // Can't use getRegistryForDimension yet since worldobj is null
        registeredMarkers.computeIfAbsent(dim, k -> new ConcurrentHashMap<>())
            .put(new BlockPos(xCoord, yCoord, zCoord), this);
        try {
            this.operationMode = MarkerOperationMode.valueOf(compound.getString("mode"));
        } catch (IllegalArgumentException e) {
            this.operationMode = MarkerOperationMode.DEFAULT;
        }
        this.cuboidSize = compound.getInteger("cuboidSize");
        if (this.cuboidSize <= 0) {
            this.cuboidSize = 16;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        writeFacingToNBT(compound);
        compound.setInteger("meta", this.activeDirections);
        compound.setInteger("dim", this.worldObj.provider.dimensionId);
        compound.setString("mode", this.operationMode.name());
        compound.setInteger("cuboidSize", this.cuboidSize);
    }

    public enum MarkerOperationMode {

        DEFAULT("uie.gui.text.quarry.marker_mode.1.1"),
        SINGLE("uie.gui.text.quarry.marker_mode.2.1"),
        ARBITRARY_LOOP("uie.gui.text.quarry.marker_mode.3.1");

        public static final TileEntityVoidMarker.MarkerOperationMode[] VALUES = values();

        public final String localKey;

        MarkerOperationMode(String localKey) {
            this.localKey = localKey;
        }
    }

    @SuppressWarnings("unused")
    @EventBusSubscriber(side = Side.SERVER)
    public static class Events {

        @EventBusSubscriber.Condition
        public static boolean shouldEventBusSubscribe() {
            return VoidQuarryConfig.INSTANCE.enableVoidQuarry;
        }

        @SubscribeEvent
        public static void onWorldUnload(WorldEvent.Unload event) {
            if (event.world.isRemote) return;

            // Clear the entire dimension registry
            ConcurrentHashMap<BlockPos, TileEntityVoidMarker> dimRegistry = TileEntityVoidMarker.registeredMarkers
                .get(event.world.provider.dimensionId);

            if (dimRegistry != null) {
                dimRegistry.clear();
                TileEntityVoidMarker.registeredMarkers.remove(event.world.provider.dimensionId);
            }
        }
    }
}

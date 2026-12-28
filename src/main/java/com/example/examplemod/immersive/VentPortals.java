package com.example.examplemod.immersive;

import com.example.examplemod.World.WorldGenBedrockVent;
import com.example.examplemod.block.BlockCrumblingBedrock;
import com.example.examplemod.block.IVentPortal;
import com.example.examplemod.network.ModNetwork;
import com.example.examplemod.network.VentPortalMessage;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.config.Configuration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Covers the teleporter blocks of the bedrock vents with see-through portals from Immersive Portals Classic.
 *
 * Each player decides through their own graphics setting (see VentPortalsClient). Players who want them get portals that are private to
 * them; for everyone else the teleporter blocks work as usual, even at the same vent and at the same time.
 *
 * Every open portal makes that mod load, and send to nearby players, the terrain on its far side. A portal
 * therefore only exists while its player is close to one of its ends. Seen from above, the crumbling bedrock over
 * the teleporter must (by default) be broken as well. There is nothing to break on the way up.
 *
 * Close means close enough to see it: a portal sits at the end of a one block wide bedrock shaft, so it is only
 * visible from a cone around the axis of the vent. Outside of that cone it would cost a lot and show nothing. Vents lie on a fixed grid, so finding the close ones is plain arithmetic.
 *
 * The teleporter blocks stay in place. They ignore a player while that player has a portal covering them.
 */
public class VentPortals {

    /** From top to bottom. Each dimension's floor vents lead to the roof vents of the next one. */
    private static final int[] DIMENSIONS = { 0, ExampleMod.dimensionIDVoid, ExampleMod.dimensionIDDepths,
            ExampleMod.dimensionIDInferno, ExampleMod.dimensionIDAbyss };

    private static final int GRID = WorldGenBedrockVent.SPACING * 16;
    private static final int OFFSET = WorldGenBedrockVent.OFFSET;

    /** Uppermost teleporter block of a floor vent and lowest one of a roof vent. */
    private static final int FLOOR_BLOCK_Y = 1;
    private static final int ROOF_BLOCK_Y = 254;
    /** Highest block that the cap or shaft of a floor vent can reach. */
    private static final int SHAFT_TOP_Y = 8;
    /** The portal planes, just clear of the block faces so that the two never flicker. */
    private static final double FLOOR_Y = FLOOR_BLOCK_Y + 1.02;
    private static final double ROOF_Y = ROOF_BLOCK_Y - 0.02;

    private static final int SCAN_INTERVAL = 5;
    private static final int RETRY_TICKS = 100;
    /** Looking for a structure that is not there costs chunk loads, so do that rarely. */
    private static final int MISSING_TICKS = 1200;
    /** Extra distance before an open portal closes again, so that it does not flap at the edge of the range. */
    private static final int CLOSE_MARGIN = 4;
    /**
     * The visible cone. The shaft is at least three blocks long and a block (1.41 diagonally) wide, so nothing
     * further off the axis than 0.47 blocks per block of distance can look in. The width is a head start for
     * loading the far side.
     */
    private static final double CONE_SLOPE = 0.5D, CONE_WIDTH = 6.0D;
    private static final int STUCK_TICKS = 5;

    private static final Logger LOG = LogManager.getLogger("Junction");

    /** This client's own choice. Never read for anyone else. */
    private static boolean enabled = true;
    private static boolean allowOnServer = true;
    private static boolean onlyWhenOpened = true;
    private static int activationDistance = 48;

    /** Null unless the feature is running. */
    private static VentPortals instance;

    private final ImmersivePortalsBridge bridge;
    private final Map<Long, Vent> vents = new HashMap<Long, Vent>();
    private Set<Vent> nearby = new HashSet<Vent>();
    /** Players who asked for see-through portals. */
    private final Set<UUID> users = new HashSet<UUID>();
    private int tick;

    /** One floor vent together with the roof vent below it. */
    private static class Vent {

        final int upper, lower, x, z;
        /** Players close to the upper or the lower end, as of the last scan. */
        final Set<UUID> above = new HashSet<UUID>(), below = new HashSet<UUID>();
        /** The open portals by player. */
        final Map<UUID, Object> portals = new HashMap<UUID, Object>();
        int retryAt;
        /** Ticks that each player (by entity id) has spent behind the portal without being taken through. */
        final Map<Integer, Integer> stuck = new HashMap<Integer, Integer>();

        Vent(int upper, int lower, int x, int z) {
            this.upper = upper;
            this.lower = lower;
            this.x = x;
            this.z = z;
        }

        /** Whoever should have a portal now. */
        Set<UUID> entitled() {
            Set<UUID> players = new HashSet<UUID>(below);
            if (!above.isEmpty() && capOpen(this)) players.addAll(above);
            return players;
        }

        boolean inColumn(EntityPlayerMP player) {
            return MathHelper.floor_double(player.posX) == x && MathHelper.floor_double(player.posZ) == z;
        }
    }

    private VentPortals(ImmersivePortalsBridge bridge) {
        this.bridge = bridge;
    }

    // ── Setup ─────────────────────────────────────────────────────────────

    public static void loadConfig(Configuration config) {
        String category = "immersive_portals";
        config.setCategoryComment(category,
                "See-through portals in the bedrock vents. Only used if Immersive Portals Classic is installed.");
        enabled = config.getBoolean("enabled", category, true,
                "Your own choice, also on servers: use see-through portals in bedrock vents while your graphics "
                        + "are set to Fancy. With Fast graphics, or if this is false, you use the plain "
                        + "teleporters. Other players are not affected.");
        allowOnServer = config.getBoolean("allowOnServer", category, true,
                "For the server or LAN host: let players who want see-through portals have them.");
        onlyWhenOpened = config.getBoolean("onlyWhenOpened", category, true,
                "For the server or host: from above, only create a portal once the crumbling bedrock over the "
                        + "teleporter is broken. Portals leading up never wait for that. "
                        + "Turning this off costs performance near every sealed vent.");
        activationDistance = config.getInt("activationDistance", category, 48, 8, 128,
                "For the server or host: how close, in blocks, a player must be to either end of a vent for its portal to "
                        + "exist. Portals also need the player to be roughly in line with the vent, where it can be seen.");
        if (config.hasChanged()) config.save();
    }

    public static void init() {
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            FMLCommonHandler.instance().bus().register(new VentPortalsClient());
        }
        if (!allowOnServer || !Loader.isModLoaded(ImmersivePortalsBridge.MOD_ID)) return;
        try {
            instance = new VentPortals(new ImmersivePortalsBridge());
        } catch (ReflectiveOperationException e) {
            LOG.error("This version of Immersive Portals Classic is not supported. Vents keep plain teleporters.", e);
            return;
        } catch (LinkageError e) {
            LOG.error("This version of Immersive Portals Classic is not supported. Vents keep plain teleporters.", e);
            return;
        }
        FMLCommonHandler.instance().bus().register(instance);
        LOG.info("Bedrock vents will use Immersive Portals Classic");
    }

    /** On a client: whether its player may get see-through portals at all, whatever the graphics setting. */
    static boolean enabledInConfig() {
        return enabled && Loader.isModLoaded(ImmersivePortalsBridge.MOD_ID);
    }

    /** On the server: a player answered, or changed their graphics setting. */
    public static void choose(EntityPlayerMP player, boolean immersive, UUID clientId) {
        if (instance == null) return;
        // Portals are private by player id. An online account on an offline-mode server has two different ones.
        if (immersive && !player.getUniqueID().equals(clientId)) {
            LOG.warn("Client and server disagree on the id of " + player.getCommandSenderName()
                    + ". This player keeps plain teleporters.");
            immersive = false;
        }
        if (immersive) instance.users.add(player.getUniqueID());
        else instance.users.remove(player.getUniqueID());
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (instance != this || !(event.player instanceof EntityPlayerMP)) return;
        users.remove(event.player.getUniqueID());
        ModNetwork.INSTANCE.sendTo(new VentPortalMessage.Request(), (EntityPlayerMP) event.player);
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        users.remove(event.player.getUniqueID());
    }

    /** Forget everything about the world that was just closed. */
    public static void serverStopped() {
        PortalMotions.serverStopped();
        if (instance == null) return;
        instance.vents.clear();
        instance.nearby.clear();
        instance.users.clear();
        instance.tick = 0;
    }

    /** Whether this player has a portal in front of this teleporter block, which must then leave them alone. */
    public static boolean covers(EntityPlayerMP player, World world, int x, int y, int z) {
        if (instance == null || world.isRemote) return false;
        int dimension = world.provider.dimensionId;
        int pair = y <= FLOOR_BLOCK_Y ? pairAbove(dimension) : y >= ROOF_BLOCK_Y ? pairBelow(dimension) : -1;
        Vent vent = instance.find(pair, x, z);
        return vent != null && vent.portals.containsKey(player.getUniqueID());
    }

    // ── Vent grid ─────────────────────────────────────────────────────────

    /** The pair whose floor vents are in this dimension, or -1. */
    private static int pairAbove(int dimension) {
        for (int i = 0; i < DIMENSIONS.length - 1; i++) if (DIMENSIONS[i] == dimension) return i;
        return -1;
    }

    /** The pair whose roof vents are in this dimension, or -1. */
    private static int pairBelow(int dimension) {
        for (int i = 1; i < DIMENSIONS.length; i++) if (DIMENSIONS[i] == dimension) return i - 1;
        return -1;
    }

    private static long key(int pair, int gridX, int gridZ) {
        return (gridX & 0xFFFFFFL) << 32 | (gridZ & 0xFFFFFFL) << 4 | pair;
    }

    /** The known vent in this block column, or null. */
    private Vent find(int pair, int x, int z) {
        if (pair < 0 || (x - OFFSET) % GRID != 0 || (z - OFFSET) % GRID != 0) return null;
        return vents.get(key(pair, (x - OFFSET) / GRID, (z - OFFSET) / GRID));
    }

    private void collect(EntityPlayerMP player, int pair, boolean above, Set<Vent> found) {
        if (pair < 0) return;
        double reach = activationDistance + CLOSE_MARGIN;
        double dy = player.posY - (above ? FLOOR_Y : ROOF_Y);
        if (Math.abs(dy) > reach) return;
        double px = player.posX - OFFSET - 0.5, pz = player.posZ - OFFSET - 0.5;
        for (int gx = MathHelper.ceiling_double_int((px - reach) / GRID); gx * GRID <= px + reach; gx++) {
            for (int gz = MathHelper.ceiling_double_int((pz - reach) / GRID); gz * GRID <= pz + reach; gz++) {
                double dx = px - gx * GRID, dz = pz - gz * GRID;
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double offAxis = Math.sqrt(dx * dx + dz * dz) - CONE_WIDTH - Math.abs(dy) * CONE_SLOPE;
                if (distance > reach || offAxis > CLOSE_MARGIN) continue;
                long key = key(pair, gx, gz);
                Vent vent = vents.get(key);
                if ((distance > activationDistance || offAxis > 0.0D) && (vent == null || !vent.portals.containsKey(player.getUniqueID()))) continue;
                if (vent == null) {
                    vent = new Vent(DIMENSIONS[pair], DIMENSIONS[pair + 1], gx * GRID + OFFSET, gz * GRID + OFFSET);
                    vents.put(key, vent);
                }
                found.add(vent);
                (above ? vent.above : vent.below).add(player.getUniqueID());
            }
        }
    }

    // ── Opening and closing ───────────────────────────────────────────────

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || instance != this) return;
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) return;
        tick++;
        try {
            if (tick % SCAN_INTERVAL == 0) scan(server);
            // Chunk loads are spread out: at most one vent per tick.
            for (Vent vent : nearby) if (update(server, vent)) break;
            rescue(server);
        } catch (ReflectiveOperationException e) {
            fail(e);
        } catch (LinkageError e) {
            fail(e);
        }
    }

    /** Stop for good. The teleporter blocks take over again. */
    private void fail(Throwable problem) {
        LOG.error("Immersive Portals Classic did not respond as expected. Vents go back to plain teleporters.", problem);
        instance = null;
        for (Vent vent : vents.values()) {
            for (Object portal : vent.portals.values()) {
                try {
                    bridge.close(portal);
                } catch (ReflectiveOperationException ignored) {
                    // Already reported above.
                } catch (LinkageError ignored) {
                    // Already reported above.
                }
            }
            vent.portals.clear();
        }
    }

    @SuppressWarnings("unchecked")
    private static List<EntityPlayerMP> players(MinecraftServer server) {
        return (List<EntityPlayerMP>) server.getConfigurationManager().playerEntityList;
    }

    private void scan(MinecraftServer server) throws ReflectiveOperationException {
        for (Vent vent : nearby) {
            vent.above.clear();
            vent.below.clear();
        }
        Set<Vent> found = new HashSet<Vent>();
        for (EntityPlayerMP player : players(server)) {
            if (!users.contains(player.getUniqueID())) continue;
            collect(player, pairAbove(player.dimension), true, found);
            collect(player, pairBelow(player.dimension), false, found);
        }
        for (Vent vent : nearby) {
            if (found.contains(vent)) continue;
            closeAll(vent);
            release(vent, vent.upper);
            release(vent, vent.lower);
        }
        nearby = found;
        for (Vent vent : found) {
            if (vent.portals.isEmpty()) continue;
            if (!stillValid(vent)) {
                closeAll(vent);
                continue;
            }
            Set<UUID> entitled = vent.entitled();
            for (Iterator<Map.Entry<UUID, Object>> it = vent.portals.entrySet().iterator(); it.hasNext();) {
                Map.Entry<UUID, Object> portal = it.next();
                if (entitled.contains(portal.getKey()) && bridge.isOpen(portal.getValue())) continue;
                it.remove();
                bridge.close(portal.getValue());
            }
        }
    }

    /** Only looks at chunks that are loaded: whatever is unloaded cannot have changed. */
    private static boolean stillValid(Vent vent) {
        WorldServer upper = DimensionManager.getWorld(vent.upper), lower = DimensionManager.getWorld(vent.lower);
        if (upper != null && isLoaded(upper, vent) && !hasTeleporter(upper, vent, FLOOR_BLOCK_Y, vent.lower)) return false;
        return lower == null || !isLoaded(lower, vent) || hasTeleporter(lower, vent, ROOF_BLOCK_Y, vent.upper);
    }

    /**
     * Open the portals that are missing at this vent.
     *
     * @return true if chunks had to be loaded, which uses up this tick's share of work
     */
    private boolean update(MinecraftServer server, Vent vent) throws ReflectiveOperationException {
        if (tick < vent.retryAt) return false;
        Set<UUID> missing = vent.entitled();
        missing.removeAll(vent.portals.keySet());
        if (missing.isEmpty()) return false;

        WorldServer upper = server.worldServerForDimension(vent.upper);
        WorldServer lower = server.worldServerForDimension(vent.lower);
        boolean worked = upper == null || !isLoaded(upper, vent) || lower == null || !isLoaded(lower, vent);
        if (!prepare(upper, vent, FLOOR_BLOCK_Y, vent.lower) || !prepare(lower, vent, ROOF_BLOCK_Y, vent.upper)) {
            vent.retryAt = tick + MISSING_TICKS;
            return true;
        }
        double x = vent.x + 0.5, z = vent.z + 0.5;
        if (bridge.occupied(upper, vent.upper, x, FLOOR_Y, z)
                || bridge.occupied(upper, vent.lower, x, ROOF_Y, z)) {
            vent.retryAt = tick + RETRY_TICKS;
            return worked;
        }
        for (UUID player : missing) {
            vent.portals.put(player, bridge.open(player, upper, vent.lower, x, z, FLOOR_Y, ROOF_Y));
        }
        return worked;
    }

    /**
     * Make sure that this end of the vent has been generated. Structures only appear once a chunk and its
     * neighbours towards +X and +Z are loaded, so up to four chunks may be needed.
     *
     * They must all load within one tick: vanilla unloads every chunk of a dimension without players each tick
     * (see PlayerManager.updatePlayerInstances), so loading them bit by bit would never get all four together.
     *
     * @return false if there is no matching teleporter here
     */
    private static boolean prepare(WorldServer world, Vent vent, int y, int target) {
        if (world == null) return false;
        for (int i = 0; i < 4; i++) {
            world.theChunkProviderServer.loadChunk((vent.x >> 4) + (i & 1), (vent.z >> 4) + (i >> 1));
            // An end that was generated earlier only needs its own chunk.
            if (hasTeleporter(world, vent, y, target)) return true;
        }
        return false;
    }

    private static boolean isLoaded(WorldServer world, Vent vent) {
        return world.theChunkProviderServer.chunkExists(vent.x >> 4, vent.z >> 4);
    }

    private static boolean hasTeleporter(WorldServer world, Vent vent, int y, int target) {
        Block block = world.getBlock(vent.x, y, vent.z);
        return block instanceof IVentPortal && ((IVentPortal) block).getTargetDimension() == target;
    }

    /** Players above are standing next to the cap, so its chunk is loaded whenever this matters. */
    private static boolean capOpen(Vent vent) {
        if (!onlyWhenOpened) return true;
        WorldServer world = DimensionManager.getWorld(vent.upper);
        if (world == null || !isLoaded(world, vent)) return false;
        for (int y = FLOOR_BLOCK_Y + 1; y <= SHAFT_TOP_Y; y++) {
            if (world.getBlock(vent.x, y, vent.z) instanceof BlockCrumblingBedrock) return false;
        }
        return true;
    }

    private void closeAll(Vent vent) throws ReflectiveOperationException {
        List<Object> open = new ArrayList<Object>(vent.portals.values());
        vent.portals.clear();
        vent.stuck.clear();
        for (Object portal : open) bridge.close(portal);
    }

    /** Let go of chunks that were only loaded for the portal. */
    private static void release(Vent vent, int dimension) {
        WorldServer world = DimensionManager.getWorld(dimension);
        if (world == null) return;
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            // Far beyond any view distance. Closer players keep and release these chunks themselves.
            if (Math.abs(player.posX - vent.x) < 640 && Math.abs(player.posZ - vent.z) < 640) return;
        }
        // Generating a vent also carves into the chunks on its -X and -Z sides, which loads those too.
        for (int i = 0; i < 9; i++) {
            int cx = (vent.x >> 4) + i % 3 - 1, cz = (vent.z >> 4) + i / 3 - 1;
            if (world.theChunkProviderServer.chunkExists(cx, cz)) {
                world.theChunkProviderServer.unloadChunksIfNotNearSpawn(cx, cz);
            }
        }
    }

    // ── Travel ────────────────────────────────────────────────────────────

    /**
     * Players go through a portal at eye height, so for a moment their body is inside the teleporter blocks.
     * If a portal ever refuses someone they would drop out of the world. Use the teleporter for them instead.
     */
    private void rescue(MinecraftServer server) {
        List<EntityPlayerMP> late = null;
        List<IVentPortal> exits = null;
        for (Vent vent : nearby) {
            if (vent.portals.isEmpty()) continue;
            for (EntityPlayerMP player : players(server)) {
                if (!vent.portals.containsKey(player.getUniqueID())) continue;
                boolean above = player.dimension == vent.upper;
                if (!above && player.dimension != vent.lower) continue;
                double eye = player.posY + player.getEyeHeight();
                boolean behind = vent.inColumn(player) && !player.isDead
                        && (above ? eye < FLOOR_Y - 0.01 : eye > ROOF_Y + 0.01 && player.posY < 256);
                if (!behind) {
                    vent.stuck.remove(player.getEntityId());
                    continue;
                }
                Integer before = vent.stuck.get(player.getEntityId());
                int ticks = before == null ? 1 : before + 1;
                vent.stuck.put(player.getEntityId(), ticks);
                if (ticks < STUCK_TICKS) continue;
                vent.stuck.remove(player.getEntityId());
                Block block = player.worldObj.getBlock(vent.x, above ? FLOOR_BLOCK_Y : ROOF_BLOCK_Y, vent.z);
                if (!(block instanceof IVentPortal)) continue;
                if (late == null) {
                    late = new ArrayList<EntityPlayerMP>();
                    exits = new ArrayList<IVentPortal>();
                }
                late.add(player);
                exits.add((IVentPortal) block);
            }
        }
        if (late != null) for (int i = 0; i < late.size(); i++) exits.get(i).transfer(late.get(i));
    }

    /** Give travellers through a portal what the teleporters give them: a cooldown, and a push out of the shaft. */
    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (instance != this || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        int x = MathHelper.floor_double(player.posX), z = MathHelper.floor_double(player.posZ);

        Vent down = find(pairAbove(event.fromDim), x, z);
        if (down != null && down.portals.containsKey(player.getUniqueID()) && down.lower == event.toDim && player.posY > 200) {
            // The roof teleporters pull in everyone below them who has no cooldown.
            player.timeUntilPortal = 60;
            return;
        }
        Vent up = find(pairBelow(event.fromDim), x, z);
        if (up != null && up.portals.containsKey(player.getUniqueID()) && up.upper == event.toDim && player.posY < 32) {
            for (int y = 0; y <= SHAFT_TOP_Y; y++) {
                Block block = player.worldObj.getBlock(x, y, z);
                if (block != Blocks.bedrock && !(block instanceof IVentPortal)) player.worldObj.setBlockToAir(x, y, z);
            }
            player.timeUntilPortal = 40;
            player.motionY = Math.max(player.motionY, event.toDim == 0 ? 2.5 : 1.5);
            player.velocityChanged = true;
        }
    }
}

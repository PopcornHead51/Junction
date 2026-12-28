package com.example.examplemod.immersive;

import com.example.examplemod.network.ModNetwork;
import com.example.examplemod.network.PortalMotionMessage;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Server side: moves portals every tick while someone is near, and remembers how they move. */
public class PortalMotions {

    private static final Logger LOG = LogManager.getLogger("Junction Portal Motion");
    /** Portals further than this from every player stand still. They continue where they should be by then. */
    private static final int ACTIVE_DISTANCE = 160;
    /** How far to look for the portals that a player wants to change. */
    private static final int SELECT_DISTANCE = 64;
    /** How far in front of or behind a portal, on top of its own step, someone could reach it within a tick. */
    private static final double CARRY_DISTANCE = 4;

    /** Where one end was and is now. */
    static class Step {

        final PortalFrame from, to;
        final double width, height;

        Step(PortalFrame from, PortalFrame to, double[] size) {
            this.from = from;
            this.to = to;
            this.width = size[0];
            this.height = size[1];
        }
    }

    /** Saved with the overworld. Has to be public with this constructor for Minecraft to load it. */
    public static class Data extends WorldSavedData {

        final Map<UUID, MovingPortal> portals = new LinkedHashMap<UUID, MovingPortal>();

        public Data(String name) {
            super(name);
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            portals.clear();
            for (MovingPortal portal : readAll(tag)) portals.put(portal.id, portal);
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            NBTTagList list = new NBTTagList();
            for (MovingPortal portal : portals.values()) list.appendTag(portal.write());
            tag.setTag("portals", list);
        }
    }

    private static final String STORAGE = "junction_moving_portals";

    private static PortalMotions instance;

    private final PortalMotionBridge bridge;
    private PortalMotionBridge.Travellers travellers;
    private final List<Step> steps = new ArrayList<Step>();

    private PortalMotions(PortalMotionBridge bridge) {
        this.bridge = bridge;
    }

    /** @return whether portals can move with this version of Immersive Portals */
    static boolean init() {
        try {
            instance = new PortalMotions(new PortalMotionBridge());
        } catch (ReflectiveOperationException e) {
            LOG.error("This version of Immersive Portals Classic is not supported. Portals will not move.", e);
            return false;
        } catch (LinkageError e) {
            LOG.error("This version of Immersive Portals Classic is not supported. Portals will not move.", e);
            return false;
        }
        try {
            instance.travellers = instance.bridge.new Travellers();
        } catch (ReflectiveOperationException e) {
            LOG.warn("Portals will not take along what they move over, only what goes into them.", e);
        } catch (RuntimeException e) {
            LOG.warn("Portals will not take along what they move over, only what goes into them.", e);
        } catch (LinkageError e) {
            LOG.warn("Portals will not take along what they move over, only what goes into them.", e);
        }
        FMLCommonHandler.instance().bus().register(instance);
        return true;
    }

    static List<MovingPortal> readAll(NBTTagCompound tag) {
        List<MovingPortal> portals = new ArrayList<MovingPortal>();
        NBTTagList list = tag.getTagList("portals", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            try {
                portals.add(MovingPortal.read(list.getCompoundTagAt(i)));
            } catch (IllegalArgumentException e) {
                LOG.warn("Skipping an unreadable moving portal", e);
            }
        }
        return portals;
    }

    private static Data data() {
        World overworld = DimensionManager.getWorld(0);
        if (overworld == null) return null;
        Data data = (Data) overworld.loadItemData(Data.class, STORAGE);
        if (data == null) {
            data = new Data(STORAGE);
            overworld.setItemData(STORAGE, data);
        }
        return data;
    }

    private static PortalMotionMessage message(Data data) {
        NBTTagCompound tag = new NBTTagCompound();
        data.writeToNBT(tag);
        return new PortalMotionMessage(tag);
    }

    private static void changed(Data data) {
        data.markDirty();
        ModNetwork.INSTANCE.sendToAll(message(data));
    }

    public static void serverStopped() {
        if (instance != null) instance.steps.clear();
    }

    // ── Choosing how portals move ─────────────────────────────────────────

    /** Start moving a pair that the gadget has just made. Its second end is the entrance. */
    static void begin(EntityPlayer player, UUID id, PortalMotion first, PortalMotion second)
            throws ReflectiveOperationException {
        Data data = data();
        if (instance == null || data == null || first.still() && second.still()) return;
        Object group = instance.bridge.find(player.worldObj, id);
        data.portals.put(id, new MovingPortal(id, instance.bridge.entrance(group), instance.bridge.exit(group), second,
                first, player.worldObj.getTotalWorldTime()));
        changed(data);
    }

    /**
     * Change the pair that the player is closest to.
     *
     * @param made ids of pairs made with the gadget, of which the second end is the entrance
     * @return the distance to it in blocks, or -1 if there is none
     */
    static int change(EntityPlayer player, List<UUID> made, PortalMotion first, PortalMotion second, boolean owned)
            throws ReflectiveOperationException {
        Data data = data();
        if (instance == null || data == null) return -1;
        PortalMotionBridge bridge = instance.bridge;
        Object nearest = null;
        double best = SELECT_DISTANCE * SELECT_DISTANCE;
        for (Object group : bridge.all(player.worldObj)) {
            if (!bridge.movable(group)) continue;
            for (PortalFrame end : new PortalFrame[] { bridge.entrance(group), bridge.exit(group) }) {
                double distance = distance(end, player);
                if (end.dimension != player.dimension || distance >= best || !bridge.mayEdit(player, group, owned))
                    continue;
                best = distance;
                nearest = group;
            }
        }
        if (nearest == null) return -1;

        UUID id = bridge.id(nearest);
        MovingPortal old = data.portals.remove(id);
        // Always from where it was placed, not from where it happens to be.
        PortalFrame entrance = old == null ? bridge.entrance(nearest) : old.entrance;
        PortalFrame exit = old == null ? bridge.exit(nearest) : old.exit;
        if (first.still() && second.still()) {
            if (old != null) bridge.replace(player.worldObj, bridge.moved(nearest, entrance, exit));
        } else {
            boolean swapped = made.contains(id);
            data.portals.put(id, new MovingPortal(id, entrance, exit, swapped ? second : first,
                    swapped ? first : second, player.worldObj.getTotalWorldTime()));
        }
        changed(data);
        return (int) Math.round(Math.sqrt(best));
    }

    private static double distance(PortalFrame end, EntityPlayer player) {
        double dx = end.x - player.posX, dy = end.y - player.posY, dz = end.z - player.posZ;
        return dx * dx + dy * dy + dz * dz;
    }

    // ── Moving them ───────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            steps.clear();
            move();
        } else if (!steps.isEmpty() && travellers != null) {
            // Just before Immersive Portals looks for travellers.
            MinecraftServer server = MinecraftServer.getServer();
            try {
                travellers.carry(steps, players(), server.getTickCounter());
            } catch (ReflectiveOperationException e) {
                LOG.error("Portals will no longer take along what they move over.", PortalGadgetBridge.cause(e));
                travellers = null;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static List<EntityPlayerMP> players() {
        return (List<EntityPlayerMP>) MinecraftServer.getServer().getConfigurationManager().playerEntityList;
    }

    private void move() {
        // Moving happens before anything else in the tick, so that all of it sees the portal in the same place.
        WorldServer overworld = DimensionManager.getWorld(0);
        List<EntityPlayerMP> players = overworld == null ? null : players();
        if (players == null || players.isEmpty()) return;
        Data data = data();
        if (data == null || data.portals.isEmpty()) return;

        long now = overworld.getTotalWorldTime();
        boolean removed = false;
        for (Iterator<MovingPortal> all = data.portals.values().iterator(); all.hasNext(); ) {
            MovingPortal portal = all.next();
            try {
                Object group = bridge.find(overworld, portal.id);
                if (group == null) {
                    all.remove();
                    removed = true;
                    continue;
                }
                if (!near(portal, players)) {
                    portal.moving = false;
                    continue;
                }
                boolean moving = portal.moving;
                portal.moving = true;
                PortalFrame entrance = portal.entranceAt(now), exit = portal.exitAt(now);
                Object moved = bridge.moved(group, entrance, exit);
                if (moved.equals(group)) continue;
                if (moving) {
                    double[] size = bridge.size(group);
                    steps.add(new Step(bridge.entrance(group), entrance, size));
                    steps.add(new Step(bridge.exit(group), exit, size));
                }
                bridge.replace(overworld, moved);
            } catch (ReflectiveOperationException e) {
                LOG.error("Could not move portal " + portal.id + ". It stays where it is.", PortalGadgetBridge.cause(e));
                all.remove();
                removed = true;
            }
        }
        if (removed) changed(data);
    }

    private static boolean near(MovingPortal portal, List<EntityPlayerMP> players) {
        for (EntityPlayer player : players) {
            if (player.dimension == portal.entrance.dimension
                    && distance(portal.entrance, player) < ACTIVE_DISTANCE * ACTIVE_DISTANCE
                    || player.dimension == portal.exit.dimension
                    && distance(portal.exit, player) < ACTIVE_DISTANCE * ACTIVE_DISTANCE) return true;
        }
        return false;
    }

    /**
     * Where a point would have been last tick, had the portal next to it already been where it is now.
     *
     * @return null if there is no moving portal next to it
     */
    static double[] carried(List<Step> steps, int dimension, double[] point) {
        double[] result = null;
        double nearest = Double.MAX_VALUE;
        for (Step step : steps) {
            if (step.from.dimension != dimension) continue;
            double[] local = step.from.local(point[0], point[1], point[2]);
            double out = Math.abs(local[2]);
            if (out >= nearest || Math.abs(local[0]) > step.width / 2 + 1 || Math.abs(local[1]) > step.height / 2 + 1)
                continue;
            double[] moved = step.to.point(local[0], local[1], local[2]);
            double dx = moved[0] - point[0], dy = moved[1] - point[1], dz = moved[2] - point[2];
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            // Further steps than Immersive Portals looks at are jumps, for example after everyone was far away.
            if (out > CARRY_DISTANCE + distance || distance < 1.0E-6 || distance > 16) continue;
            nearest = out;
            result = moved;
        }
        return result;
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Data data = data();
        if (data == null || !(event.player instanceof EntityPlayerMP)) return;
        // Also when there are none, so that nothing is left over from another server.
        ModNetwork.INSTANCE.sendTo(message(data), (EntityPlayerMP) event.player);
    }
}

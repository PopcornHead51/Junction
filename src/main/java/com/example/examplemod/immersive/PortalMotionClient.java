package com.example.examplemod.immersive;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.logging.log4j.LogManager;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Client only. The server moves portals 20 times a second. This puts them where they should be in every frame in
 * between, from the same formulas, so that they glide. It is only for the eye: the server decides who goes through.
 */
public class PortalMotionClient {

    private static List<MovingPortal> portals = Collections.emptyList();
    /** The server's time in ticks, without the small jumps it makes on a client. */
    private static double clock;

    private final PortalMotionBridge bridge;
    private final Object index;
    private final Method find, put, faces, portalOf, faceId;
    private final Field revoked;
    private boolean broken;

    private PortalMotionClient() throws ReflectiveOperationException {
        String root = "dev.immersiveportals.classic.";
        bridge = new PortalMotionBridge();
        Class<?> group = Class.forName(root + "api.PortalGroup"), type = Class.forName(root + "portal.PortalIndex");
        index = PortalMotionBridge.field(Class.forName(root + "client.ClientPortals"), "INDEX").get(null);
        find = type.getMethod("find", UUID.class);
        put = type.getMethod("put", group);
        faces = type.getMethod("faces", group);
        portalOf = Class.forName(root + "api.PortalFace").getMethod("portal");
        faceId = Class.forName(root + "core.portal.PortalSnapshot").getMethod("id");
        revoked = PortalMotionBridge.field(Class.forName(root + "client.PortalHandoff"), "revoked");
    }

    static void register() {
        try {
            FMLCommonHandler.instance().bus().register(new PortalMotionClient());
        } catch (ReflectiveOperationException e) {
            LogManager.getLogger("Junction Portal Motion").warn("Moving portals will not look smooth.", e);
        } catch (RuntimeException e) {
            LogManager.getLogger("Junction Portal Motion").warn("Moving portals will not look smooth.", e);
        } catch (LinkageError e) {
            LogManager.getLogger("Junction Portal Motion").warn("Moving portals will not look smooth.", e);
        }
    }

    public static void receive(NBTTagCompound tag) {
        portals = PortalMotions.readAll(tag);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.isGamePaused()) return;
        if (mc.theWorld == null) {
            clock = 0;
            return;
        }
        double difference = mc.theWorld.getTotalWorldTime() - (clock + 1);
        clock += 1 + (Math.abs(difference) > 20 ? difference : difference * 0.1);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || broken || portals.isEmpty() || clock == 0
                || Minecraft.getMinecraft().theWorld == null) return;
        try {
            double now = clock - 1 + event.renderTickTime;
            Object lost = revoked.get(null);
            for (MovingPortal portal : portals) {
                Object group = find.invoke(index, portal.id);
                if (group == null) continue; // Not in sight of this player.
                // The mod stops a trip from being seamless if its portal changes meanwhile. These always do.
                if (lost != null) {
                    for (Object face : (List<?>) faces.invoke(index, group)) {
                        if (lost.equals(faceId.invoke(portalOf.invoke(face)))) revoked.set(null, null);
                    }
                }
                Object moved = bridge.moved(group, portal.entranceAt(now), portal.exitAt(now));
                if (!moved.equals(group)) put.invoke(index, moved);
            }
        } catch (ReflectiveOperationException e) {
            broken = true;
            LogManager.getLogger("Junction Portal Motion").error("Moving portals will no longer look smooth.",
                    PortalGadgetBridge.cause(e));
        }
    }
}

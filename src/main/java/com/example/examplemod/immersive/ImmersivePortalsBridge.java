package com.example.examplemod.immersive;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

/**
 * The only class that talks to Immersive Portals Classic. It uses reflection so that Junction still builds and
 * runs without that mod (or its dependencies) on the classpath.
 *
 * Portals are registered through PortalRegistry.bind, the mod's API for portals owned by another mod: they are
 * never written to the save, and players cannot edit or remove them.
 */
class ImmersivePortalsBridge {

    static final String MOD_ID = "ipclassic";
    private static final String ROOT = "dev.immersiveportals.classic.";

    private final Constructor<?> newVec, newBuilder, newGroup;
    private final Method origin, destination, facing, size, flags, ownedBy, groupId, preview, primary;
    private final Method faceGroup, groupAttachment;
    private final Method registryOf, nearby, bind, bindingActive, bindingClose;
    private final Object attachment;
    private final int portalFlags;

    ImmersivePortalsBridge() throws ReflectiveOperationException {
        Class<?> vec = Class.forName(ROOT + "core.math.Vec3D");
        Class<?> builder = Class.forName(ROOT + "api.PortalBuilder");
        Class<?> group = Class.forName(ROOT + "api.PortalGroup");
        Class<?> spec = Class.forName(ROOT + "core.portal.PortalSpec");
        Class<?> owner = Class.forName(ROOT + "api.PortalAttachment");
        Class<?> registry = Class.forName(ROOT + "api.PortalRegistry");
        Class<?> binding = Class.forName(ROOT + "api.PortalRegistry$Binding");
        Class<?> edge = Class.forName(ROOT + "core.portal.PortalEdge");

        newVec = vec.getConstructor(double.class, double.class, double.class);
        newBuilder = builder.getConstructor(WorldServer.class);
        newGroup = group.getConstructor(int.class, spec, boolean.class, boolean.class, owner);
        origin = builder.getMethod("origin", vec);
        destination = builder.getMethod("destination", int.class, vec);
        facing = builder.getMethod("facing", ForgeDirection.class);
        size = builder.getMethod("size", double.class, double.class);
        flags = builder.getMethod("flags", int.class);
        ownedBy = builder.getMethod("owner", UUID.class);
        groupId = builder.getMethod("groupId", UUID.class);
        preview = builder.getMethod("preview");
        primary = group.getMethod("primary");
        groupAttachment = group.getMethod("attachment");
        faceGroup = Class.forName(ROOT + "api.PortalFace").getMethod("group");
        registryOf = registry.getMethod("get", World.class);
        nearby = registry.getMethod("nearby", int.class, vec, double.class);
        bind = registry.getMethod("bind", group);
        bindingActive = binding.getMethod("active");
        bindingClose = binding.getMethod("close");

        attachment = owner.getConstructor(String.class, int.class, int.class).newInstance("junction", 0, 0);
        Class<?> flag = Class.forName(ROOT + "core.portal.PortalFlags");
        // Private to one player: nobody else is sent it, sees it, collides with it or travels through it.
        int base = flag.getField("DEFAULTS").getInt(null) | flag.getField("PLAYER_SPECIFIC").getInt(null);
        // No glowing border: the bedrock shaft is the frame.
        Object noEdge = edge.getField("OFF").get(null);
        portalFlags = (Integer) edge.getMethod("apply", int.class).invoke(noEdge, base);
    }

    /** Whether a portal that is not ours, for example one placed by hand, already covers this spot. */
    boolean occupied(WorldServer world, int dimension, double x, double y, double z)
            throws ReflectiveOperationException {
        Object registry = registryOf.invoke(null, world);
        for (Object face : (List<?>) nearby.invoke(registry, dimension, newVec.newInstance(x, y, z), 2.0)) {
            if (!attachment.equals(groupAttachment.invoke(faceGroup.invoke(face)))) return true;
        }
        return false;
    }

    /**
     * Open a 1x1 two-way portal for a single player: its entrance faces up in the upper world, its exit faces down in the lower one.
     * With no rotation between them, falling in at the top comes out still falling at the bottom.
     */
    Object open(UUID player, WorldServer upper, int lowerDimension, double x, double z, double upperY, double lowerY)
            throws ReflectiveOperationException {
        int dimension = upper.provider.dimensionId;
        Object builder = newBuilder.newInstance(upper);
        origin.invoke(builder, newVec.newInstance(x, upperY, z));
        destination.invoke(builder, lowerDimension, newVec.newInstance(x, lowerY, z));
        facing.invoke(builder, ForgeDirection.UP);
        size.invoke(builder, 1.0, 1.0);
        flags.invoke(builder, portalFlags);
        ownedBy.invoke(builder, player);
        String name = "junction:vent/" + dimension + "/" + x + "/" + z + "/" + player;
        groupId.invoke(builder, UUID.nameUUIDFromBytes(name.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        Object group = newGroup.newInstance(dimension, primary.invoke(preview.invoke(builder)), true, false, attachment);
        return bind.invoke(registryOf.invoke(null, upper), group);
    }

    boolean isOpen(Object binding) throws ReflectiveOperationException {
        return (Boolean) bindingActive.invoke(binding);
    }

    void close(Object binding) throws ReflectiveOperationException {
        bindingClose.invoke(binding);
    }
}

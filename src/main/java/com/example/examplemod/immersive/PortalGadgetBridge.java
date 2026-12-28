package com.example.examplemod.immersive;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Creates ordinary, saved Immersive Portals Classic portals for the portal gadget, the same kind that the mod's own
 * tools and commands make and edit. Uses reflection for the same reason as {@link ImmersivePortalsBridge}.
 */
class PortalGadgetBridge {

    private static final String ROOT = "dev.immersiveportals.classic.";

    private final Constructor<?> newVec, newBuilder;
    private final Method fromBasis, multiply, inverse;
    private final Method origin, destination, orientation, rotation, size, ownedBy, twoWay, twoSided, build;
    private final Method registryOf, find, remove, canEdit, primary, owner, record;

    PortalGadgetBridge() throws ReflectiveOperationException {
        Class<?> vec = Class.forName(ROOT + "core.math.Vec3D");
        Class<?> quat = Class.forName(ROOT + "core.math.Quat");
        Class<?> builder = Class.forName(ROOT + "api.PortalBuilder");
        Class<?> group = Class.forName(ROOT + "api.PortalGroup");
        Class<?> registry = Class.forName(ROOT + "api.PortalRegistry");

        newVec = vec.getConstructor(double.class, double.class, double.class);
        fromBasis = quat.getMethod("fromBasis", vec, vec);
        multiply = quat.getMethod("mul", quat);
        inverse = quat.getMethod("inverse");
        newBuilder = builder.getConstructor(WorldServer.class);
        origin = builder.getMethod("origin", vec);
        destination = builder.getMethod("destination", int.class, vec);
        orientation = builder.getMethod("orientation", quat);
        rotation = builder.getMethod("rotation", quat);
        size = builder.getMethod("size", double.class, double.class);
        ownedBy = builder.getMethod("owner", UUID.class);
        twoWay = builder.getMethod("twoWay");
        twoSided = builder.getMethod("twoSided");
        build = builder.getMethod("build");
        registryOf = registry.getMethod("get", World.class);
        find = registry.getMethod("find", UUID.class);
        remove = registry.getMethod("remove", UUID.class);
        canEdit = registry.getMethod("canEdit", EntityPlayer.class, group);
        primary = group.getMethod("primary");
        owner = Class.forName(ROOT + "core.portal.PortalSpec").getMethod("owner");
        record = Class.forName(ROOT + "editor.EditHistory").getMethod("record", EntityPlayer.class, group, group);
    }

    /** Whether the mod itself lets this player create portals: operators, and creative players unless disabled. */
    boolean mayCreate(EntityPlayer player) throws ReflectiveOperationException {
        return (Boolean) canEdit.invoke(registryOf.invoke(null, player.worldObj), player, null);
    }

    /**
     * Connect two ends of the same size. What goes in at the front of one comes out of the front of the other.
     *
     * @param here  the end in the player's world
     * @param there the other end. Its dimension does not have to be loaded.
     */
    UUID connect(EntityPlayer player, PortalEnd here, PortalEnd there, int width, int height, boolean bothSides)
            throws ReflectiveOperationException {
        Object entrance = fromBasis.invoke(null, vec(here.right(), 1), vec(here.up(), 1));
        // Going in at the front means moving against it, and coming out means moving along it: turned half way round.
        Object exit = fromBasis.invoke(null, vec(there.right(), -1), vec(there.up(), 1));

        Object builder = newBuilder.newInstance((WorldServer) player.worldObj);
        origin.invoke(builder, newVec.newInstance(here.x, here.y, here.z));
        destination.invoke(builder, there.dimension, newVec.newInstance(there.x, there.y, there.z));
        orientation.invoke(builder, entrance);
        rotation.invoke(builder, multiply.invoke(exit, inverse.invoke(entrance)));
        size.invoke(builder, (double) width, (double) height);
        ownedBy.invoke(builder, player.getUniqueID());
        twoWay.invoke(builder);
        if (bothSides) twoSided.invoke(builder);
        UUID id = (UUID) build.invoke(builder);
        // So that /ipr undo knows about it too.
        record.invoke(null, player, null, find.invoke(registryOf.invoke(null, player.worldObj), id));
        return id;
    }

    /** Remove a pair again. False if it no longer exists or belongs to someone else. */
    boolean disconnect(EntityPlayer player, WorldServer world, UUID id) throws ReflectiveOperationException {
        Object registry = registryOf.invoke(null, world);
        Object group = find.invoke(registry, id);
        return group != null && player.getUniqueID().equals(owner.invoke(primary.invoke(group)))
                && (Boolean) remove.invoke(registry, id);
    }

    private Object vec(double[] v, int sign) throws ReflectiveOperationException {
        return newVec.newInstance(v[0] * sign, v[1] * sign, v[2] * sign);
    }

    static Throwable cause(ReflectiveOperationException e) {
        return e instanceof InvocationTargetException && e.getCause() != null ? e.getCause() : e;
    }
}

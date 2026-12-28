package com.example.examplemod.immersive;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Moves Immersive Portals Classic portals, by reflection like {@link ImmersivePortalsBridge}. */
class PortalMotionBridge {

    private static final String ROOT = "dev.immersiveportals.classic.";

    private final Constructor<?> newVec, newSpec, newGroup;
    private final Method vx, vy, vz, fromBasis, multiply, inverse, rotate;
    private final Method specId, role, origin, orientation, shape, target, exitOrigin, rotation, scale, flags, owner;
    private final Method bounds, width, height;
    private final Method groupId, dimension, primary, twoWay, twoSided, attached;
    private final Method registryOf, find, groups, replace, canEdit;
    private final int frameBound;

    PortalMotionBridge() throws ReflectiveOperationException {
        Class<?> vec = Class.forName(ROOT + "core.math.Vec3D"), quat = Class.forName(ROOT + "core.math.Quat");
        Class<?> spec = Class.forName(ROOT + "core.portal.PortalSpec"), group = Class.forName(ROOT + "api.PortalGroup");
        Class<?> shapes = Class.forName(ROOT + "core.geom.Shape2D"), rect = Class.forName(ROOT + "core.geom.Rect2D");
        Class<?> roles = Class.forName(ROOT + "core.portal.GroupRole");
        Class<?> registry = Class.forName(ROOT + "api.PortalRegistry");

        newVec = vec.getConstructor(double.class, double.class, double.class);
        vx = vec.getMethod("x");
        vy = vec.getMethod("y");
        vz = vec.getMethod("z");
        fromBasis = quat.getMethod("fromBasis", vec, vec);
        multiply = quat.getMethod("mul", quat);
        inverse = quat.getMethod("inverse");
        rotate = quat.getMethod("rotate", vec);
        newSpec = spec.getConstructor(UUID.class, roles, vec, quat, shapes, String.class, vec, quat, double.class,
                int.class, UUID.class);
        specId = spec.getMethod("group");
        role = spec.getMethod("role");
        origin = spec.getMethod("origin");
        orientation = spec.getMethod("orientation");
        shape = spec.getMethod("shape");
        target = spec.getMethod("targetDimension");
        exitOrigin = spec.getMethod("exitOrigin");
        rotation = spec.getMethod("rotation");
        scale = spec.getMethod("scale");
        flags = spec.getMethod("flags");
        owner = spec.getMethod("owner");
        bounds = shapes.getMethod("bounds");
        width = rect.getMethod("width");
        height = rect.getMethod("height");
        newGroup = group.getConstructor(int.class, spec, boolean.class, boolean.class);
        groupId = group.getMethod("id");
        dimension = group.getMethod("dimension");
        primary = group.getMethod("primary");
        twoWay = group.getMethod("twoWay");
        twoSided = group.getMethod("twoSided");
        attached = group.getMethod("attached");
        registryOf = registry.getMethod("get", World.class);
        find = registry.getMethod("find", UUID.class);
        groups = registry.getMethod("groups");
        replace = registry.getMethod("replace", group);
        canEdit = registry.getMethod("canEdit", EntityPlayer.class, group);
        frameBound = Class.forName(ROOT + "core.portal.PortalFlags").getField("FRAME_BOUND").getInt(null);
    }

    // ── Portals ───────────────────────────────────────────────────────────

    Object find(World world, UUID id) throws ReflectiveOperationException {
        return find.invoke(registryOf.invoke(null, world), id);
    }

    Collection<?> all(World world) throws ReflectiveOperationException {
        return (Collection<?>) groups.invoke(registryOf.invoke(null, world));
    }

    void replace(World world, Object group) throws ReflectiveOperationException {
        replace.invoke(registryOf.invoke(null, world), group);
    }

    UUID id(Object group) throws ReflectiveOperationException {
        return (UUID) groupId.invoke(group);
    }

    /** Not Nether, End or vent portals, which belong to blocks. */
    boolean movable(Object group) throws ReflectiveOperationException {
        return !(Boolean) attached.invoke(group) && ((Integer) flags.invoke(primary.invoke(group)) & frameBound) == 0;
    }

    boolean mayEdit(EntityPlayer player, Object group, boolean owned) throws ReflectiveOperationException {
        return owned && player.getUniqueID().equals(owner.invoke(primary.invoke(group)))
                || (Boolean) canEdit.invoke(registryOf.invoke(null, player.worldObj), player, group);
    }

    double[] size(Object group) throws ReflectiveOperationException {
        Object rect = bounds.invoke(shape.invoke(primary.invoke(group)));
        return new double[] { (Double) width.invoke(rect), (Double) height.invoke(rect) };
    }

    PortalFrame entrance(Object group) throws ReflectiveOperationException {
        Object spec = primary.invoke(group), turned = orientation.invoke(spec);
        return frame((Integer) dimension.invoke(group), origin.invoke(spec),
                vector(rotate.invoke(turned, newVec.newInstance(1.0, 0.0, 0.0))),
                vector(rotate.invoke(turned, newVec.newInstance(0.0, 1.0, 0.0))));
    }

    PortalFrame exit(Object group) throws ReflectiveOperationException {
        Object spec = primary.invoke(group);
        Object turned = multiply.invoke(rotation.invoke(spec), orientation.invoke(spec));
        // Seen from its own front, so turned half way round. See PortalGadgetBridge.connect.
        return frame(Integer.parseInt((String) target.invoke(spec)), exitOrigin.invoke(spec),
                vector(rotate.invoke(turned, newVec.newInstance(-1.0, 0.0, 0.0))),
                vector(rotate.invoke(turned, newVec.newInstance(0.0, 1.0, 0.0))));
    }

    /** The same portals with their ends somewhere else. */
    Object moved(Object group, PortalFrame entrance, PortalFrame exit) throws ReflectiveOperationException {
        Object spec = primary.invoke(group);
        Object in = fromBasis.invoke(null, vec(entrance.right, 1), vec(entrance.up, 1));
        Object out = fromBasis.invoke(null, vec(exit.right, -1), vec(exit.up, 1));
        Object changed = newSpec.newInstance(specId.invoke(spec), role.invoke(spec),
                newVec.newInstance(entrance.x, entrance.y, entrance.z), in, shape.invoke(spec), target.invoke(spec),
                newVec.newInstance(exit.x, exit.y, exit.z), multiply.invoke(out, inverse.invoke(in)),
                scale.invoke(spec), flags.invoke(spec), owner.invoke(spec));
        return newGroup.newInstance(dimension.invoke(group), changed, twoWay.invoke(group), twoSided.invoke(group));
    }

    private PortalFrame frame(int dimension, Object at, double[] right, double[] up)
            throws ReflectiveOperationException {
        double[] p = vector(at);
        return new PortalFrame(dimension, p[0], p[1], p[2], right, up);
    }

    private Object vec(double[] v, int sign) throws ReflectiveOperationException {
        return newVec.newInstance(v[0] * sign, v[1] * sign, v[2] * sign);
    }

    private double[] vector(Object v) throws ReflectiveOperationException {
        return new double[] { (Double) vx.invoke(v), (Double) vy.invoke(v), (Double) vz.invoke(v) };
    }

    // ── Travellers ────────────────────────────────────────────────────────

    /**
     * Immersive Portals looks for travellers that went through a portal during a tick by where they were and are, as
     * if the portal had stood still. Someone who a portal moves over would be missed, or go through the wrong way.
     * This changes where they were to the same place relative to the portal. Kept apart since it needs the mod's
     * internals: without it, portals still move and can be walked through.
     */
    class Travellers {

        private final Map<?, ?> eyes, crossings;
        private final Constructor<?> newSample;
        private final Method sampleEntity, sampleDimension, sampleTick, sampleEye, sampleX, sampleY, sampleZ;
        private final Method crossingTick;
        private final List<?> movements;
        private final Field count, mover, startY, mx, my, mz;

        Travellers() throws ReflectiveOperationException {
            Class<?> travel = Class.forName(ROOT + "travel.PortalTravel");
            Class<?> sample = Class.forName(ROOT + "travel.PortalTravel$Sample");
            Class<?> movement = Class.forName(ROOT + "travel.PortalTravel$Movement");
            Class<?> crossing = Class.forName(ROOT + "travel.PortalTravel$LastCrossing");
            Class<?> vec = Class.forName(ROOT + "core.math.Vec3D");
            eyes = (Map<?, ?>) field(travel, "PLAYER_EYES").get(null);
            crossings = (Map<?, ?>) field(travel, "LAST_CROSSING").get(null);
            movements = (List<?>) field(travel, "MOVEMENTS").get(null);
            count = field(travel, "movementCount");
            newSample = sample.getDeclaredConstructor(int.class, int.class, int.class, vec, double.class, double.class,
                    double.class);
            newSample.setAccessible(true);
            sampleEntity = method(sample, "entityId");
            sampleDimension = method(sample, "dimension");
            sampleTick = method(sample, "tick");
            sampleEye = method(sample, "eye");
            sampleX = method(sample, "motionX");
            sampleY = method(sample, "motionY");
            sampleZ = method(sample, "motionZ");
            crossingTick = method(crossing, "tick");
            mover = field(movement, "entity");
            startY = field(movement, "startY");
            mx = field(movement, "x");
            my = field(movement, "y");
            mz = field(movement, "z");
        }

        /** Someone who has just come through is left alone, or a portal following them would take them back. */
        private boolean settled(UUID id, int tick) throws ReflectiveOperationException {
            ArrayDeque<?> history = (ArrayDeque<?>) crossings.get(id);
            return history == null || history.isEmpty() || tick - (Integer) crossingTick.invoke(history.getFirst()) > 20;
        }

        @SuppressWarnings("unchecked")
        void carry(List<PortalMotions.Step> steps, Collection<? extends EntityPlayer> players, int tick)
                throws ReflectiveOperationException {
            for (EntityPlayer player : players) {
                Object sample = eyes.get(player.getUniqueID());
                if (sample == null || (Integer) sampleTick.invoke(sample) != tick - 1
                        || (Integer) sampleDimension.invoke(sample) != player.dimension
                        || !settled(player.getUniqueID(), tick)) continue;
                double[] eye = vector(sampleEye.invoke(sample));
                double[] carried = PortalMotions.carried(steps, player.dimension, eye);
                if (carried == null) continue;
                ((Map<Object, Object>) eyes).put(player.getUniqueID(), newSample.newInstance(
                        sampleEntity.invoke(sample), player.dimension, tick - 1, vec(carried, 1),
                        sampleX.invoke(sample), sampleY.invoke(sample), sampleZ.invoke(sample)));
            }
            for (int i = 0, size = count.getInt(null); i < size; i++) {
                Object movement = movements.get(i);
                Entity entity = (Entity) mover.get(movement);
                if (entity == null || entity.isDead) continue;
                double[] from = { mx.getDouble(movement), my.getDouble(movement), mz.getDouble(movement) };
                double[] carried = PortalMotions.carried(steps, entity.dimension, from);
                if (carried == null || !settled(entity.getUniqueID(), tick)) continue;
                mx.setDouble(movement, carried[0]);
                my.setDouble(movement, carried[1]);
                mz.setDouble(movement, carried[2]);
                startY.setDouble(movement, startY.getDouble(movement) + carried[1] - from[1]);
            }
        }
    }

    static Field field(Class<?> type, String name) throws ReflectiveOperationException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Method method(Class<?> type, String name) throws ReflectiveOperationException {
        Method method = type.getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }
}

package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.EntityRegistry.EntityRegistration;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mirrors TFCreatures — manages mod-local entity registration and the spawn egg map.
 *
 * Key difference from vanilla: we use mod-local IDs (the registerModEntity ID) as the
 * egg damage value, NOT global EntityList IDs. This completely avoids ID conflicts with
 * other mods like Dragon Mounts that hardcode specific global IDs.
 *
 * registerGlobalEntityID is called separately only for entities that need it (vanilla
 * spawners, /summon). The egg system is entirely independent of it.
 */
public class ExampleModCreatures {

    /** Mod-local ID → egg info. Keyed by the ID passed to registerModEntity(). */
    public static final Map<Integer, ExampleModEntityEggInfo> entityEggs = new LinkedHashMap<>();

    /**
     * Register an entity with a spawn egg.
     * modLocalID must be unique within this mod (same value used in registerModEntity).
     */
    public static void registerCreature(
            Class<? extends Entity> entityClass,
            String entityName,
            int modLocalID,
            int trackingRange,
            int updateFrequency,
            boolean sendsVelocity,
            int primaryColor,
            int secondaryColor) {

        EntityRegistry.registerModEntity(
                entityClass, entityName, modLocalID,
                ExampleMod.instance, trackingRange, updateFrequency, sendsVelocity);

        entityEggs.put(modLocalID,
                new ExampleModEntityEggInfo(modLocalID, primaryColor, secondaryColor));
    }

    /**
     * Register an entity without a spawn egg.
     */
    public static void registerCreature(
            Class<? extends Entity> entityClass,
            String entityName,
            int modLocalID,
            int trackingRange,
            int updateFrequency,
            boolean sendsVelocity) {

        EntityRegistry.registerModEntity(
                entityClass, entityName, modLocalID,
                ExampleMod.instance, trackingRange, updateFrequency, sendsVelocity);
    }

    /**
     * Create an entity instance by mod-local ID.
     * Mirrors TFCreatures.createEntityByID() — uses EntityRegistry.lookupModSpawn()
     * so it works without any global EntityList registration.
     */
    public static Entity createEntityByID(int modLocalID, World world) {
        try {
            ModContainer mc = FMLCommonHandler.instance().findContainerFor(ExampleMod.instance);
            EntityRegistration er = EntityRegistry.instance().lookupModSpawn(mc, modLocalID);
            if (er != null) {
                Class<?> clazz = er.getEntityClass();
                if (clazz != null) {
                    return (Entity) clazz.getConstructor(World.class).newInstance(world);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get entity name by mod-local ID (for display name in spawn egg tooltip).
     * Mirrors TFCreatures.getStringFromID().
     */
    public static String getStringFromID(int modLocalID) {
        ModContainer mc = FMLCommonHandler.instance().findContainerFor(ExampleMod.instance);
        EntityRegistration er = EntityRegistry.instance().lookupModSpawn(mc, modLocalID);
        return er != null ? er.getEntityName() : null;
    }
}

package com.example.examplemod.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;

/**
 * NOTE ON BUSES -- these handlers are split across two event buses:
 *
 *   MinecraftForge.EVENT_BUS          -> EntityConstructing, Clone
 *   FMLCommonHandler.instance().bus() -> PlayerLoggedIn, PlayerRespawn,
 *                                        PlayerChangedDimension
 *
 * Register the SAME instance on both, or half of these silently never fire.
 */
public class PlayerLevelEventHandler {

    // -------------------------------------------------
    // Attach the properties to every newly built player
    // -------------------------------------------------
    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.entity;

            if (PlayerLevelProperties.get(player) == null) {
                PlayerLevelProperties.register(player);
            }
        }
    }

    // -------------------------------------------------
    // THE DEATH FIX
    //
    // Respawning discards the old EntityPlayerMP and builds a fresh one,
    // so the new player's properties start blank. Clone gives us both
    // entities at once, which is the only chance to carry data across.
    //
    // Fires for death AND for leaving the End, so do not gate on wasDeath.
    // -------------------------------------------------
    @SubscribeEvent
    public void onClone(Clone event) {
        PlayerLevelProperties oldProps = PlayerLevelProperties.get(event.original);
        PlayerLevelProperties newProps = PlayerLevelProperties.get(event.entityPlayer);

        if (oldProps == null || newProps == null) return;

        newProps.copyFrom(oldProps);
    }

    // -------------------------------------------------
    // Sync points -- the client entity is rebuilt or
    // freshly created at each of these
    // -------------------------------------------------
    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        PlayerLevelProperties props = PlayerLevelProperties.get(event.player);
        if (props != null) props.sync();
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        // Runs after Clone, so the copied data is already in place.
        PlayerLevelProperties props = PlayerLevelProperties.get(event.player);
        if (props != null) props.sync();
    }

    @SubscribeEvent
    public void onPlayerChangeDimension(PlayerChangedDimensionEvent event) {
        EntityPlayer player = event.player;
        World world = player.worldObj;

        // -------------------------
        // PLAYER PROGRESSION
        // -------------------------
        PlayerLevelProperties props = PlayerLevelProperties.get(player);

        if (props != null) {
            props.onEnterDimension(event.toDim);
            props.sync(); // always resync: the client player was rebuilt
        }

        // -------------------------
        // WORLD PROGRESSION
        // -------------------------
        if (!world.isRemote) { // VERY IMPORTANT
            WorldProgressionData worldData = WorldProgressionData.get(world);
            worldData.onEnterDimension(event.toDim);
        }
    }
}
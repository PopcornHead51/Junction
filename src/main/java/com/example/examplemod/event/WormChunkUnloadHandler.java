package com.example.examplemod.event;

import com.example.examplemod.entities.worm.EntityWormSegment;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.world.ChunkEvent;

import java.util.ArrayList;
import java.util.List;

public class WormChunkUnloadHandler {

    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (event.world.isRemote) return;

        // Snapshot first — the head branch below walks child references into
        // OTHER chunks, and we don't want anything mutating these per-chunk
        // entity lists while we're still iterating them.
        List<EntityWormSegment> segments = new ArrayList<EntityWormSegment>();
        for (List slice : event.getChunk().entityLists) {
            for (Object o : slice) {
                if (o instanceof EntityWormSegment) {
                    segments.add((EntityWormSegment) o);
                }
            }
        }

        for (EntityWormSegment seg : segments) {
            if (seg.segNumber > 0) {
                // Body segment: it will never be saved (writeToNBTOptional
                // returns false), so unloading IS its death. Marking isDead is
                // what makes the rest of the chain react: a still-loaded parent
                // sees child.isDead next tick, clears the ref, and rebuilds the
                // tail from itself; a still-loaded child sees parent.isDead and
                // cascades its own self-destruct.
                seg.setDead();
            } else {
                // Head is unloading. It WILL be saved, but once it stops
                // ticking, unloading alone leaves isDead == false (see
                // World.updateEntities: unloaded entities are removed from
                // loadedEntityList without isDead ever being set), so loaded
                // body segments would tick against a ghost parent forever.
                // Kill the whole body now; it regrows when the head reloads.
                EntityWormSegment child = seg.child;
                while (child != null) {
                    child.setDead();
                    child = child.child;
                }
                seg.child = null;
            }
        }
    }
}
package com.example.examplemod.immersive;

import net.minecraft.nbt.NBTTagCompound;

import java.util.UUID;

/** A pair of portals of which at least one end moves. The same on the server, in the save and on clients. */
class MovingPortal {

    final UUID id;
    /** The two ends as they were placed. The entrance is the end that Immersive Portals counts as the first. */
    final PortalFrame entrance, exit;
    final PortalMotion entranceMotion, exitMotion;
    /** In ticks of the world's total time, which is the same in every dimension. */
    final long start;
    /** Whether it was already moving last tick. If not, getting to where it should be is no movement. */
    boolean moving;

    MovingPortal(UUID id, PortalFrame entrance, PortalFrame exit, PortalMotion entranceMotion, PortalMotion exitMotion,
                 long start) {
        this.id = id;
        this.entrance = entrance;
        this.exit = exit;
        this.entranceMotion = entranceMotion;
        this.exitMotion = exitMotion;
        this.start = start;
    }

    PortalFrame entranceAt(double ticks) {
        return entranceMotion.at(entrance, (ticks - start) / 20);
    }

    PortalFrame exitAt(double ticks) {
        return exitMotion.at(exit, (ticks - start) / 20);
    }

    NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("id", id.toString());
        tag.setTag("entrance", entrance.write());
        tag.setTag("exit", exit.write());
        tag.setTag("entranceMotion", entranceMotion.write());
        tag.setTag("exitMotion", exitMotion.write());
        tag.setLong("start", start);
        return tag;
    }

    static MovingPortal read(NBTTagCompound tag) {
        return new MovingPortal(UUID.fromString(tag.getString("id")), PortalFrame.read(tag.getCompoundTag("entrance")),
                PortalFrame.read(tag.getCompoundTag("exit")), PortalMotion.read(tag.getCompoundTag("entranceMotion")),
                PortalMotion.read(tag.getCompoundTag("exitMotion")), tag.getLong("start"));
    }
}

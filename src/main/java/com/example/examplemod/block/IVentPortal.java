package com.example.examplemod.block;

import net.minecraft.entity.player.EntityPlayerMP;

/** A teleporter block found inside the bedrock vents that link the overworld and the cave dimensions. */
public interface IVentPortal {

    int getTargetDimension();

    /** Teleport the player right away, ignoring any portal cooldown. */
    void transfer(EntityPlayerMP player);
}

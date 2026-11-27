package com.example.examplemod.entities;

import net.minecraft.util.AxisAlignedBB;

public interface IBlacklistedFromStatues {
    // Return the collision bounding box, which is the entity's boundingBox.
    AxisAlignedBB getCollisionBoundingBox();

    boolean canBeTurnedToStone();
}
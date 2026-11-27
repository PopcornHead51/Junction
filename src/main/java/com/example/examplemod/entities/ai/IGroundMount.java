package com.example.examplemod.entities.ai;

import net.minecraft.entity.player.EntityPlayer;

public interface IGroundMount {
    EntityPlayer getRidingPlayer();
    double getRideSpeedModifier();
}

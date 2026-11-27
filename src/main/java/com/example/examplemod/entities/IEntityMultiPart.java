package com.example.examplemod.entities;

import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public interface IEntityMultiPart {

    boolean attackEntityFromPart(EntityMultipartPart part, DamageSource source, float damage);

    World getWorld();
}

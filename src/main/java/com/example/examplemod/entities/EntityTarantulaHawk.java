package com.example.examplemod.entities;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

public class EntityTarantulaHawk extends EntityMob {
    public float prevFlyProgress;
    public float flyProgress;
    public float prevDragProgress;
    public float dragProgress;
    public float prevSitProgress;
    public float sitProgress;
    public float prevDigProgress;
    public float digProgress;
    public float prevAttackProgress;
    public float attackProgress;
    public float prevFlyAngle;

    public EntityTarantulaHawk(World p_i1738_1_) {
        super(p_i1738_1_);
    }

    public EntityTarantulaHawk(World world, double x, double y, double z) {
        this(world) ;
        setPosition(x,y,z);    }


    public float getFlyAngle() {
        return 0F;
    }

    public boolean isDragging() {
        return false;
    }
}

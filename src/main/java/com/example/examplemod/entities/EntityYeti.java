package com.example.examplemod.entities;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

public class EntityYeti extends EntityMob {
    public EntityYeti(World p_i1738_1_) {
        super(p_i1738_1_);
        this.setSize(1,1);
    }

    public EntityYeti(World world, double x, float y, double z) {
        this(world) ;
        setPosition(x,y,z);

    }

    public static int getAttackTimer() {

        return 20 ;
    }
}

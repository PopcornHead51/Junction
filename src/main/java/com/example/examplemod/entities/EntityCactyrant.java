package com.example.examplemod.entities;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

public class EntityCactyrant extends EntityMob {
    public EntityCactyrant(World p_i1738_1_) {
        super(p_i1738_1_);
        setSize(1,2);
    }

    public EntityCactyrant(World world, double v, float v1, double v2) {
        super(world) ;
        setPosition(v, v1, v2);
    }

    public int getSpellTicks() {

        return 0;

    }

    public int getAttackTimer() {

        return 15 ;

    }

    public boolean isCamouflaging() {
        return false ;

    }

    public int getGrowingStage() {

        return 2 ;

    }

    public boolean isBeingRidden() {

        return false ;

    }
}

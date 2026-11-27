package com.example.examplemod.entities;

import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.world.World;

public class EntityImp extends EntityFoglet {
    public EntityImp(World world) {
        super(world);
        setSize(1,1);
        this.tasks.addTask(0, new EntityAIWander(this, 0.3));
        this.tasks.addTask(1, new EntityAILookIdle(this));
    }

    public EntityImp(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }
}

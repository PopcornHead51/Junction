package com.example.examplemod.entities;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.init.Items;
import net.minecraft.world.World;

public class EntityUndertaker extends EntityMob {

    private int attackTimer;
    protected int spellTicks;

    public EntityUndertaker(World world) {
        super(world);
        setSize(1,1);
        this.tasks.addTask(0, new EntityAIWander(this,0.5));
        this.tasks.addTask(1, new EntityAIPanic(this,1));
        this.tasks.addTask(2, new EntityAILookIdle(this));
    }

    public EntityUndertaker(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }


    @Override
    protected boolean isAIEnabled() {

        return true;

    }

    public int getAttackTimer() {
        return this.attackTimer;
    }

    public int getSpellTicks()
    {
        return this.spellTicks;
    }

}

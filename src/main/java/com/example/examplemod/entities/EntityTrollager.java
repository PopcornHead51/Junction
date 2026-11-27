package com.example.examplemod.entities;

import com.example.examplemod.Rendering.Entity.IAnimatedMob;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

public class EntityTrollager extends EntityMob implements IAnimatedMob {



    public EntityTrollager(World world) {
        super(world);
        setSize(1,1);
        this.tasks.addTask(0, new EntityAIWander(this, 0.3));
        this.tasks.addTask(1, new EntityAILookIdle(this));
    }

    public EntityTrollager(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }

    public boolean isStone()
    {
        return false;
    }

    @Override
    public void performAction(EntityLivingBase target, int id) {

    }

    @Override
    public void setAnimationState(int state) {

    }

    @Override
    public int getAnimationState() {
        return 0;
    }

    @Override
    public void setPreviousAnimationState(int state) {

    }

    @Override
    public int getPreviousAnimationState() {
        return 0;
    }

    @Override
    public void setAnimVar(float var) {

    }

    @Override
    public float getAnimVar() {
        return 0;
    }

    public boolean isAIEnabled(){

        return true;

    }}

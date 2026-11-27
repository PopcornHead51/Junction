package com.example.examplemod.entities.naga;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class EntityTFNagaSegment extends Entity {

    EntityTFNaga naga;
    int segment;

    String texture;

    //private int deathCounter;

    public EntityTFNagaSegment(World par1World) {
        super(par1World);
        // this.texture = TwilightForestMod.MODEL_DIR + "nagasegment.png";
        setSize(1.8F, 1.8F);
        this.stepHeight = 2;
    }

    public EntityTFNagaSegment(EntityTFNaga myNaga, int segNum) {
        this(myNaga.func_82194_d());
        this.naga = myNaga;
        this.segment = segNum;
    }

    /**
     * When we're attacked transfer damage to the head. Segments only transfer 2/3 normal damage to the head. Segments
     * do not transfer damage from fire, explosions or lava.
     */
    @Override
    public boolean attackEntityFrom(DamageSource damagesource, float damage) {

        if (naga != null) {
            return naga.attackEntityFrom(damagesource, Math.round(damage * 2.0F / 3.0F));
        } else {
            return false;
        }
    }

    /**
     * Skip most of the living update things
     */
    @Override
    public void onUpdate() {
        super.onUpdate();

        // remove if invalid
        if (this.naga == null || this.naga.isDead) {
            this.setDead();
        }

        collideWithOthers();

    }

    protected void collideWithOthers() {
        List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(
                this,
                this.boundingBox.expand(0.20000000298023224D, 0.0D, 0.20000000298023224D));

        for (Entity entity : list) {
            if (entity.canBePushed() && entity != this.naga) {
            }
        }
    }



    /**
     * Returns true if other Entities should be prevented from moving through this Entity.
     */
    public boolean canBeCollidedWith() {
        return true;
    }



    public boolean isEntityEqual(Entity entity) {
        return this == entity || this.naga == entity;
    }

    @Override
    protected void entityInit() {}

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbttagcompound) {}

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbttagcompound) {}

    /**
     * Plays step sound at given x, y, z for the entity
     */
    protected void func_145780_a(int par1, int par2, int par3, Block par4) {}



}

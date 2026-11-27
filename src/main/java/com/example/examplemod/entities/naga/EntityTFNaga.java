package com.example.examplemod.entities.naga;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;


public class EntityTFNaga extends EntityMob implements IMob, IBossDisplayData, IEntityMultiPart {


    private static int MAX_SEGMENTS = 12;

    EntityTFNagaSegment[] body;
    protected Entity targetEntity;


    public EntityTFNaga(World world) {
        super(world);

        this.setSize(1.75f, 3.0f);
        this.setHealth(getMaxHealth());
        // make segments
        this.body = new EntityTFNagaSegment[MAX_SEGMENTS];
        for (int i = 0; i < body.length; i++) {
            this.body[i] = new EntityTFNagaSegment(this, i);
            world.spawnEntityInWorld(body[i]);
        }

    }

    public EntityTFNaga(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v,v1,v2);
    }

    /**
     * Returns true if the newer Entity AI code should be run
     */
    protected boolean isAIEnabled() {
        return true;
    }



    @Override
    public void onUpdate() {

        super.onUpdate();

        moveSegments();

        for (EntityTFNagaSegment entityTFNagaSegment : body) {
            if (!entityTFNagaSegment.addedToChunk && !worldObj.isRemote) {
                worldObj.spawnEntityInWorld(entityTFNagaSegment);
            }
        }
    }


    /**
     * We take damage from another entity.
     */
    @Override
    public boolean attackEntityFrom(DamageSource damagesource, float i) {

        // normal damage processing
        if (super.attackEntityFrom(damagesource, i)) {
            Entity entity = damagesource.getEntity();
            if (entity != this) {
                targetEntity = entity;
            }

            return true;
        } else {
            // System.out.println("Naga rejected damage");
            return false;
        }
    }


    /**
     * Sets the heading (ha ha) of the body segments
     */
    protected void moveSegments() {

        for (int i = 0; i < MAX_SEGMENTS; i++) {

                float radius = (-0.8F - (i * 0.8F)) ;
                body[i].setLocationAndAngles(this.posX + (double)radius * Math.cos((double)this.renderYawOffset * (Math.PI / 180D) + (double)0), this.posY + (double)0, this.posZ + (double)radius * Math.sin((double)this.renderYawOffset * (Math.PI / 180D) + (double)0), this.rotationYaw, this.rotationPitch);

        }

    }


    @Override
    public World func_82194_d() {
        return this.worldObj;
    }

    @Override
    public boolean attackEntityFromPart(EntityDragonPart entitydragonpart, DamageSource damagesource, float i) {
        return false;
    }

    /**
     * We need to do this for the bounding boxes on the parts to become active
     */
    @Override
    public Entity[] getParts() {
        return body;
    }

}

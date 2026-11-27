package com.example.examplemod.entities;


import com.example.examplemod.message.MessageMultipartInteract;
import com.example.examplemod.packed.ExampleMod;
import net.ilexiconn.llibrary.server.entity.multipart.PartEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

public class EntityMultipart extends PartEntity {

    public EntityMultipart(EntityLiving parent, float radius, float angleYaw, float offsetY, float sizeX, float sizeY, float damageMultiplier) {
        super(parent, radius, angleYaw, offsetY, sizeX, sizeY, damageMultiplier);
        this.setSize(width, height);
        this.parent = parent;
        this.ignoreFrustumCheck = true;
        this.renderDistanceWeight = 10.0D;
        this.noClip = false;
    }

    public boolean isAIEnabled(){
        return true;
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (worldObj.isRemote) {
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageMultipartInteract(this.parent.getEntityId(), 0));
        }
        return this.parent.interactFirst(player);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if(worldObj.isRemote && source.getEntity() instanceof EntityPlayer) {
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageMultipartInteract(this.parent.getEntityId(), damage * damageMultiplier));
        }
        if (source == DamageSource.fall || source == DamageSource.inWall) return false;
        return this.parent.attackEntityFrom(source, damage * this.damageMultiplier);
    }

    public EntityLivingBase getParent() {
        return this.parent;
    }

    public boolean canBeAttackedWithItem() {
        return true;
    }

    @Override
    public boolean hitByEntity(Entity entity) {
        return this.attackEntityFrom(DamageSource.causeMobDamage((EntityLivingBase) entity), 10.0F);
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return this.boundingBox;
    }

    public void resize(float width, float height) {
        this.setSize(width, height);
    }

    @Override
    public void onUpdate() {
        if (this.isDead) return;
        if (this.parent == null || shouldNotExist()) {
            this.setDead();
            this.worldObj.removePlayerEntityDangerously(this);
            return;
        }
        if (!this.worldObj.isRemote) {
            this.collideWithNearbyEntities();
        }
    }

    @Override
    public void collideWithNearbyEntities() {
        if (this.parent == null || this.parent.isDead || this.isDead) return;
        List<Entity> entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getBoundingBox().expand((double)0.2F, (double)0.0F, (double)0.2F));
        if (entities == null) return;
        entities.stream().filter((entity) -> entity != null && entity != this.parent && !(entity instanceof PartEntity) && entity.canBePushed()).forEach((entity) -> entity.applyEntityCollision(this.parent));
    }

    /**
     * Prevent this entity from being written to disk. EntityMultipart is a
     * runtime-only entity that cannot be reconstructed from NBT (it requires
     * a live parent EntityLiving reference). Returning false here stops
     * AnvilChunkLoader from saving it, which eliminates the NoSuchMethodException
     * on world load and the subsequent NPE crash.
     */
    @Override
    public boolean writeToNBTOptional(net.minecraft.nbt.NBTTagCompound compound) {
        return false;
    }

    @Override
    public void entityInit() {}

    @Override
    public void readEntityFromNBT(NBTTagCompound nbttagcompound) {}

    @Override
    public void writeEntityToNBT(NBTTagCompound nbttagcompound) {}

    public boolean shouldNotExist() {
        return this.parent.isDead;
    }
}
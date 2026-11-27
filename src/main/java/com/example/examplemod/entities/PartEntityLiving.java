//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.examplemod.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;

public class PartEntityLiving extends EntityDragonPart {
    protected EntityLiving parent;
    protected float radius;
    protected float angleYaw;
    protected float offsetY;
    protected float damageMultiplier;

    public PartEntityLiving(EntityLiving parent, float radius, float angleYaw, float offsetY, float sizeX, float sizeY, float damageMultiplier) {
        super((IEntityMultiPart) parent, "name", sizeX,sizeY);
        this.setSize(sizeX, sizeY);
        this.parent = parent;
        this.radius = radius;
        this.angleYaw = (angleYaw + 90.0F) * ((float)Math.PI / 180F);
        this.offsetY = offsetY;
        this.damageMultiplier = damageMultiplier;
    }

    public void onUpdate() {
        this.setLocationAndAngles(this.parent.posX + (double)this.radius * Math.cos((double)this.parent.renderYawOffset * (Math.PI / 180D) + (double)this.angleYaw), this.parent.posY + (double)this.offsetY, this.parent.posZ + (double)this.radius * Math.sin((double)this.parent.renderYawOffset * (Math.PI / 180D) + (double)this.angleYaw), this.rotationYaw, this.rotationPitch);
        if (!this.worldObj.isRemote) {
            this.collideWithNearbyEntities();
        }

        if (this.parent.isDead) {
            this.worldObj.removePlayerEntityDangerously(this);
        }

        super.onUpdate();
    }

    public boolean attackEntityFrom(DamageSource source, float damage) {
        return this.parent.attackEntityFrom(source, damage * this.damageMultiplier);
    }

    public boolean isEntityEqual(Entity entity) {
        return this == entity || this.parent == entity;
    }

    public void entityInit() {
    }

    public void readEntityFromNBT(NBTTagCompound nbtTag) {
    }

    public void writeEntityToNBT(NBTTagCompound nbtTag) {
    }

    public boolean canBeCollidedWith() {
        return true;
    }

    public void collideWithNearbyEntities() {
        List<Entity> entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getBoundingBox().expand((double)0.2F, (double)0.0F, (double)0.2F));
        entities.stream().filter((entity) -> entity != this.parent && !(entity instanceof PartEntityLiving) && entity.canBePushed()).forEach((entity) -> entity.applyEntityCollision(this.parent));
    }

    @SideOnly(Side.CLIENT)
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int posRotationIncrements) {
    }
}

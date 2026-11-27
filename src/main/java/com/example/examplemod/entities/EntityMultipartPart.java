package com.example.examplemod.entities;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMultipartPart extends Entity {

    private final EntityMultipartTestMob parent;
    private final int segmentIndex;

    public EntityMultipartPart(EntityMultipartTestMob parent, int index) {
        super(parent.worldObj);
        this.parent = parent;
        this.segmentIndex = index;
        this.setSize(1.0F, 1.0F);
        this.noClip = true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (parent == null || parent.isDead) {
            this.setDead();
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return this.boundingBox;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        System.out.println("Part hit: " + getName() + ", Source: " + source.getDamageType());
        return parent.attackEntityFromPart(this, source, damage);
    }

    @Override
    protected void entityInit() {}

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {}

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {}

    public String getName() {
        return "Part_" + segmentIndex;
    }

    public void setRotationYawHead(float yaw) {
        this.rotationYaw = MathHelper.wrapAngleTo180_float(yaw);
    }
}

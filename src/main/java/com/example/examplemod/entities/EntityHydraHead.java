package com.example.examplemod.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityHydraHead extends Entity {
    public final EntityHydra parent;
    public final String partName;
    private final float width;
    private final float height;
    public int headIndex;

    public EntityHydraHead(EntityHydra parent, String partName, float width, float height) {
        super(parent.worldObj);
        this.parent = parent;
        this.partName = partName;
        this.width = width;
        this.height = height;
        this.setSize(width, height);
    }

    @Override
    protected void entityInit() {
        // No data parameters to initialize
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tagCompund) {
        // No data to read
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tagCompound) {
        // No data to write
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return this.parent.attackEntityFromPart(this, source, amount);
    }

    @Override
    public boolean isEntityEqual(Entity entity) {
        return this == entity || this.parent == entity;
    }
}

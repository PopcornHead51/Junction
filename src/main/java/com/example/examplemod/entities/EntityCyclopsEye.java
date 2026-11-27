package com.example.examplemod.entities;

import net.ilexiconn.llibrary.server.entity.multipart.PartEntity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;

public class EntityCyclopsEye extends EntityMultipart {

    public EntityCyclopsEye(EntityLiving parent, float radius, float angleYaw, float offsetY, float sizeX, float sizeY, float damageMultiplier) {
        super(parent, radius, angleYaw, offsetY, sizeX, sizeY, damageMultiplier);
    }


    @Override
    public AxisAlignedBB getBoundingBox() {
        return this.boundingBox;
    }


    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (!this.worldObj.isRemote ) {
            ((EntityCyclops) this.parent).onHitEye(source, damage);
            return true;
        }

        return false;
    }


}

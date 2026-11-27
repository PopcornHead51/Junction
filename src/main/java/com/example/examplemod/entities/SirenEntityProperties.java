package com.example.examplemod.entities;

import net.ilexiconn.llibrary.server.entity.EntityProperties;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Tracks siren charm state on any EntityLivingBase.
 */
public class SirenEntityProperties extends EntityProperties<EntityLivingBase> {

    public boolean isCharmed;
    public int sirenID;
    public int singTime;

    /** Every 20 ticks we’ll sync this property to clients. */
    @Override
    public int getTrackingTime() {
        return 20;
    }

    /** Write our fields into NBT. */
    @Override
    public void saveNBTData(NBTTagCompound compound) {
        compound.setBoolean("CharmedBySiren", isCharmed);
        compound.setInteger("SirenID", sirenID);
        compound.setInteger("SingTime", singTime);
    }

    /** Read our fields back out of NBT. */
    @Override
    public void loadNBTData(NBTTagCompound compound) {
        this.isCharmed = compound.getBoolean("CharmedBySiren");
        this.sirenID   = compound.getInteger("SirenID");
        this.singTime  = compound.getInteger("SingTime");
    }

    /** Initialize defaults when the properties are first attached. */
    @Override
    public void init() {
        isCharmed = false;
        sirenID   = 0;
        singTime  = 0;
    }

    /**
     * Convenience method to look up the siren entity by ID.
     */
    public EntitySiren getSiren(World world) {
        Entity e = world.getEntityByID(sirenID);
        return e instanceof EntitySiren ? (EntitySiren) e : null;
    }

    /** A unique ID for this property set. */
    @Override
    public String getID() {
        return "IceAndFire-SirenProperties";
    }

    /** We attach these properties to all EntityLivingBase instances. */
    @Override
    public Class<EntityLivingBase> getEntityClass() {
        return EntityLivingBase.class;
    }

    /**
     * Reset all siren‐related state.
     */
    public void reset() {
        this.isCharmed = false;
        this.sirenID   = 0;
        this.singTime  = 0;
    }

}

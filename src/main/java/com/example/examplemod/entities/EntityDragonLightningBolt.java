package com.example.examplemod.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * 1.7.10 port of I&F EntityDragonLightningBolt.
 *
 * A damaging lightning bolt spawned on impact of the lightning breath.
 * Extends EntityLightningBolt so it gets rendered by vanilla (jagged white bolt).
 * Does NOT set blocks on fire (lightning=true suppresses that in 1.7.10).
 *
 * In 1.7.10, EntityLightningBolt constructor: (World, x, y, z)
 * The boltVertex field is public and drives the random seed for rendering.
 */
public class EntityDragonLightningBolt extends EntityLightningBolt {

    public final EntityLivingBase summoner;
    public final EntityLivingBase mainTarget;

    public EntityDragonLightningBolt(World world, double x, double y, double z,
                                      EntityLivingBase summoner, EntityLivingBase target) {
        super(world, x, y, z);
        this.summoner    = summoner;
        this.mainTarget  = target;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        // Extra damage in a 3-block radius — mirrors I&F EntityDragonLightningBolt
        if (!worldObj.isRemote && summoner != null) {
            @SuppressWarnings("unchecked")
            java.util.List<EntityLivingBase> nearby =
                    worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                            boundingBox.expand(3, 3, 3));
            for (EntityLivingBase entity : nearby) {
                if (entity == summoner || entity == mainTarget) continue;
                entity.attackEntityFrom(DamageSource.magic, 8.0F);
            }
        }
    }
}

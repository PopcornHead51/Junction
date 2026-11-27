package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityDeathWormEgg extends EntityThrowable {

    private boolean giant;

    public EntityDeathWormEgg(World world) {
        super(world);
    }

    public EntityDeathWormEgg(World world, EntityLivingBase thrower, boolean giant) {
        super(world, thrower);
        this.giant = giant;
    }

    public EntityDeathWormEgg(World world, double x, double y, double z, boolean giant) {
        super(world, x, y, z);
        this.giant = giant;
    }

    @Override
    public void handleHealthUpdate(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; ++i) {
                this.worldObj.spawnParticle("iconcrack_" + Item.getIdFromItem(ExampleMod.itemDeathwormEgg),
                        this.posX, this.posY, this.posZ,
                        (this.rand.nextFloat() - 0.5D) * 0.08D,
                        (this.rand.nextFloat() - 0.5D) * 0.08D,
                        (this.rand.nextFloat() - 0.5D) * 0.08D);
            }
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (mop == null) return;

        if (mop.entityHit != null) {
            mop.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
        }

        if (!this.worldObj.isRemote && this.getThrower() != null) {
            EntityDeathWorm deathworm = new EntityDeathWorm(this.worldObj);
            deathworm.setVariant(this.rand.nextInt(3));
            deathworm.setTamed(true);

            deathworm.setWormHome_X((int) this.posX) ;
            deathworm.setWormHome_Y((int) this.posY); ;
            deathworm.setWormHome_Z((int) this.posZ) ;

            deathworm.setWormAge(1);
            deathworm.setDeathWormScale(giant ? (0.25F + this.rand.nextFloat() * 0.35F) * 4 : 0.25F + this.rand.nextFloat() * 0.35F);
            deathworm.setTamed(true);
            deathworm.func_152115_b(this.getThrower().getUniqueID().toString());
            deathworm.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
            this.worldObj.spawnEntityInWorld(deathworm);
            this.worldObj.setEntityState(this, (byte) 3);
            this.setDead();
        }
    }
}

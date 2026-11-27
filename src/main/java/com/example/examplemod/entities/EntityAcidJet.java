package com.example.examplemod.entities;

import com.example.examplemod.effect.ModMobEffects;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityAcidJet extends EntityThrowable {
    private float damage = 6.0F;

    public EntityAcidJet(World worldIn) {
        super(worldIn);
    }

    public EntityAcidJet(World worldIn, EntityLivingBase throwerIn) {
        super(worldIn, throwerIn);
    }

    public EntityAcidJet(World worldIn, double x, double y, double z) {
        super(worldIn, x, y, z);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.worldObj.isRemote) {
            int particles = 4 + this.rand.nextInt(16);
            for (int i = 0; i < particles; i++) {
                double offsetX = this.posX + this.rand.nextDouble() * 0.5D;
                double offsetY = this.posY + 0.5D + this.rand.nextDouble() * 0.5D;
                double offsetZ = this.posZ + this.rand.nextDouble() * 0.5D;
                this.worldObj.spawnParticle("slime", offsetX, offsetY, offsetZ, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (!this.worldObj.isRemote && mop != null && mop.entityHit != null) {
            Entity target = mop.entityHit;
            // Ensure the target is an EntityLivingBase and not the thrower
            if (target instanceof EntityLivingBase && target != this.getThrower()) {
                EntityLivingBase livingTarget = (EntityLivingBase) target;

                // Check teams only if both entities are living and have a team assigned.
                if (this.getThrower() instanceof EntityLivingBase) {
                    EntityLivingBase thrower = (EntityLivingBase) this.getThrower();
                    if (thrower.getTeam() != null && livingTarget.getTeam() != null &&
                            thrower.getTeam().isSameTeam(livingTarget.getTeam())) {
                        return;
                    }
                }

                // Set damage based on the thrower’s attack damage attribute.
                this.setDamage((float) ((EntityLivingBase) this.getThrower())
                        .getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());

                if (target.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), this.getDamage())) {
                    // Determine bonus duration based on world difficulty.
                    int bonusDuration = 0;
                    EnumDifficulty difficulty = this.worldObj.difficultySetting;
                    if (difficulty == EnumDifficulty.EASY) {
                        bonusDuration = 0;
                    } else if (difficulty == EnumDifficulty.NORMAL) {
                        bonusDuration = 50;
                    } else if (difficulty == EnumDifficulty.HARD) {
                        bonusDuration = 100;
                    }
                    int duration = 100 + bonusDuration; // Duration in ticks (approx. 5 seconds plus bonus)

                    livingTarget.addPotionEffect(new PotionEffect(Potion.poison.id, duration, 0));
                    livingTarget.addPotionEffect(new PotionEffect(ModMobEffects.CORRODED.id, duration, 3));
                }
                this.setDead();
            }
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    public void setDamage(float damageIn) {
        this.damage = damageIn;
    }

    public float getDamage() {
        return this.damage;
    }
}

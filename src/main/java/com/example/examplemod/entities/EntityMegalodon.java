//package com.example.examplemod.entities;
//
//import fossilsarcheology.server.entity.EntityPrehistoric;
//import fossilsarcheology.server.entity.EntityPrehistoricSwimming;
//import fossilsarcheology.server.entity.EntityToyBase;
//import fossilsarcheology.server.entity.ai.DinoAIEatFeeders;
//import fossilsarcheology.server.entity.ai.DinoAIEatItems;
//import fossilsarcheology.server.entity.ai.DinoAIHunt;
//import fossilsarcheology.server.entity.ai.DinoAILookIdle;
//import fossilsarcheology.server.entity.ai.DinoAIRiding;
//import fossilsarcheology.server.entity.ai.DinoAIWatchClosest;
//import fossilsarcheology.server.entity.ai.DinoAIWaterFindTarget;
//import fossilsarcheology.server.enums.EnumPrehistoric;
//import fossilsarcheology.server.enums.EnumPrehistoricAI;
//import fossilsarcheology.server.item.FAItemRegistry;
//import net.ilexiconn.llibrary.server.animation.Animation;
//import net.minecraft.entity.Entity;
//import net.minecraft.entity.EntityCreature;
//import net.minecraft.entity.EntityLivingBase;
//import net.minecraft.entity.SharedMonsterAttributes;
//import net.minecraft.entity.ai.EntityAIBase;
//import net.minecraft.entity.ai.EntityAIHurtByTarget;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.item.Item;
//import net.minecraft.util.DamageSource;
//import net.minecraft.util.MathHelper;
//import net.minecraft.world.World;
//
//public class EntityMegalodon extends EntityPrehistoricSwimming {
//
//    public static Animation SHAKE_ANIMATION = Animation.create(50);
//
//    public EntityMegalodon(World world) {
//        super(world, EnumPrehistoric.Mosasaurus, 4.0D, 15.0D, 10.0D, 80.0D, 0.3D, 0.35D);
//        this.hasBabyTexture = false;
//        setActualSize(1.5F, 1.1F);
//        this.minSize = 0.9F;
//        this.maxSize = 4.4F;
//        this.teenAge = 7;
//        this.developsResistance = true;
//        this.breaksBlocks = true;
//        this.pediaScale = 40.0F;
//        this.ridingY = 0.95F;
//        this.tasks.addTask(1, (EntityAIBase) this.aiSit);
//        this.tasks.addTask(2, (EntityAIBase) new DinoAIWaterFindTarget(this, true));
//        this.tasks.addTask(3, (EntityAIBase) new DinoAIRiding((EntityPrehistoric) this, 1.0D));
//        this.tasks.addTask(4, (EntityAIBase) new DinoAIEatFeeders((EntityPrehistoric) this, 1.0D));
//        this.tasks.addTask(4, (EntityAIBase) new DinoAIEatItems((EntityPrehistoric) this, 1.0D));
//        this.tasks.addTask(5, (EntityAIBase) new DinoAIWatchClosest((EntityPrehistoric) this, EntityPlayer.class, 8.0F));
//        this.tasks.addTask(5, (EntityAIBase) new DinoAILookIdle((EntityPrehistoric) this));
//        this.targetTasks.addTask(1, (EntityAIBase) new EntityAIHurtByTarget((EntityCreature) this, true));
//        this.targetTasks.addTask(2, (EntityAIBase) new DinoAIHunt((EntityCreature) this, 20, false));
//    }
//
//    public void setSpawnValues() {}
//
//    public EnumPrehistoricAI.Activity aiActivityType() {
//        return EnumPrehistoricAI.Activity.DIURINAL;
//    }
//
//    public EnumPrehistoricAI.Attacking aiAttackType() {
//        return EnumPrehistoricAI.Attacking.DROWN;
//    }
//
//    public EnumPrehistoricAI.Climbing aiClimbType() {
//        return EnumPrehistoricAI.Climbing.NONE;
//    }
//
//    public EnumPrehistoricAI.Following aiFollowType() {
//        return EnumPrehistoricAI.Following.AGRESSIVE;
//    }
//
//    public EnumPrehistoricAI.Jumping aiJumpType() {
//        return EnumPrehistoricAI.Jumping.BASIC;
//    }
//
//    public EnumPrehistoricAI.Response aiResponseType() {
//        return EnumPrehistoricAI.Response.AGRESSIVE;
//    }
//
//    public EnumPrehistoricAI.Stalking aiStalkType() {
//        return EnumPrehistoricAI.Stalking.NONE;
//    }
//
//    public EnumPrehistoricAI.Taming aiTameType() {
//        return EnumPrehistoricAI.Taming.BLUEGEM;
//    }
//
//    public EnumPrehistoricAI.Untaming aiUntameType() {
//        return EnumPrehistoricAI.Untaming.NONE;
//    }
//
//    public EnumPrehistoricAI.Moving aiMovingType() {
//        return EnumPrehistoricAI.Moving.AQUATIC;
//    }
//
//    public EnumPrehistoricAI.WaterAbility aiWaterAbilityType() {
//        return EnumPrehistoricAI.WaterAbility.ATTACK;
//    }
//
//    public boolean doesFlock() {
//        return false;
//    }
//
//    public Item getOrderItem() {
//        return FAItemRegistry.INSTANCE.skullStick;
//    }
//
//    public int getAdultAge() {
//        return 13;
//    }
//
//    protected double getSwimSpeed() {
//        return 1.0D;
//    }
//
//    public void onLivingUpdate() {
//        super.onLivingUpdate();
//
//        if (getAttackTarget() != null &&
//                getAttackBounds().intersectsWith(getAttackTarget().boundingBox)) {
//            if (!isEntitySmallerThan((Entity) getAttackTarget(), 2.0F * getAgeScale() / this.maxSize)) {
//                if (getAnimation() != this.ATTACK_ANIMATION && getAnimation() != SHAKE_ANIMATION) {
//                    setAnimation(this.ATTACK_ANIMATION);
//                }
//                if (getAnimation() == this.ATTACK_ANIMATION && (getAnimationTick() == 5 || getAnimationTick() == 6)) {
//                    getAttackTarget().attackEntityFrom(DamageSource.causeMobDamage((EntityLivingBase) this),
//                            (float) getAttributeMap().getAttributeInstance(SharedMonsterAttributes.maxHealth).getAttributeValue());
//                }
//                attackEntityAsMob((Entity) getAttackTarget());
//            } else {
//                getAttackTarget().mountEntity((Entity) this);
//                if (getAnimation() != SHAKE_ANIMATION) {
//                    setAnimation(SHAKE_ANIMATION);
//                }
//            }
//        }
//
//        int i = this.getAir();
//        if (this.isEntityAlive() && !this.isInWater() && !this.isSkeleton()) {
//            --i;
//            this.setAir(i);
//            if (this.getAir() == -20) {
//                this.setAir(0);
//                this.attackEntityFrom(DamageSource.drown, 2.0F);
//            }
//        } else {
//            this.setAir(1000);
//        }
//    }
//
//    public void updateRiderPosition() {
//        if (getRidingPlayer() != null && func_152114_e((EntityLivingBase) getRidingPlayer())) {
//            super.updateRiderPosition();
//            return;
//        }
//        if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase) {
//            if (getAnimationTick() > 55 || getAnimation() == NO_ANIMATION) {
//                if (this.riddenByEntity instanceof EntityToyBase) {
//                    ((EntityToyBase) this.riddenByEntity).dismountEntity((Entity) this);
//                    setAttackTarget(null);
//                    doPlayBonus(((EntityToyBase) this.riddenByEntity).toyBonus);
//                    this.riddenByEntity.setPosition(this.posX, this.posY, this.posZ);
//                    this.riddenByEntity = null;
//                    return;
//                }
//                this.riddenByEntity.attackEntityFrom(DamageSource.causeMobDamage((EntityLivingBase) this),
//                        Math.max(((EntityLivingBase) this.riddenByEntity).getMaxHealth(), 100.0F));
//                onKillEntity((EntityLivingBase) this.riddenByEntity);
//            }
//
//            float modTick_1 = 5.0F * MathHelper.sin((float) (Math.PI + (getAnimationTick() * 0.275F)));
//            this.rotationYaw = this.renderYawOffset;
//            float radius = 0.35F * 0.7F * getAgeScale() * -3.0F;
//            float angle = 0.017453292F * this.renderYawOffset + 3.15F + modTick_1 * 1.75F * 0.05F;
//            double extraX = (radius * MathHelper.sin((float) (Math.PI + angle)));
//            double extraZ = (radius * MathHelper.cos(angle));
//            double extraY = (0.065F * getAgeScale());
//            this.riddenByEntity.setPosition(this.posX + extraX, this.posY + extraY, this.posZ + extraZ);
//        }
//    }
//
//    public boolean attackEntityAsMob(Entity entityIn) {
//        return true;
//    }
//
//    public int getMaxHunger() {
//        return 125;
//    }
//
//    public Animation[] getAnimations() {
//        return new Animation[] { this.SPEAK_ANIMATION, this.ATTACK_ANIMATION, SHAKE_ANIMATION };
//    }
//
//    public boolean canBeRidden() {
//        return true;
//    }
//}
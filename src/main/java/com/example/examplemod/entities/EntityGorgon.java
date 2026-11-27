package com.example.examplemod.entities;

import com.example.examplemod.entities.ai.GorgonAIStare;
import com.example.examplemod.entities.ai.StatueCreator;
import com.example.examplemod.entities.util.IsImmune;
import com.example.examplemod.message.MessageStoneStatue;
import com.example.examplemod.packed.ExampleMod;

import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIFleeSun;
import net.minecraft.entity.ai.EntityAIRestrictSun;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

public class EntityGorgon extends EntityMob implements IAnimatedEntity, IVillagerFear, IAnimalFear, IHumanoid {

    public static Animation ANIMATION_SCARE;
    public static Animation ANIMATION_HIT;

    private int animationTick;
    private Animation currentAnimation;

    private GorgonAIStare aiStare;
    private EntityAIAttackOnCollide aiMelee;
    private int playerStatueCooldown;

    public EntityGorgon(World world) {
        super(world);
        this.setSize(0.8F, 1.99F);
        ANIMATION_SCARE = Animation.create(30);
        ANIMATION_HIT = Animation.create(10);
        initEntityAI();
    }

    public EntityGorgon(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v, v1, v2);
    }

    public static boolean isStoneMob(EntityLivingBase mob) {
        if (mob instanceof EntityLiving) {
            try {
                StoneEntityProperties properties = EntityPropertiesHandler.INSTANCE.getProperties(mob, StoneEntityProperties.class);
                return properties != null && properties.isStone;
            } catch (Exception e) { }
        }
        return false;
    }

    // ── IAnimatedEntity ───────────────────────────────────────────────

    @Override public int getAnimationTick() { return animationTick; }
    @Override public void setAnimationTick(int tick) { this.animationTick = tick; }
    @Override public Animation getAnimation() { return currentAnimation; }
    @Override public void setAnimation(Animation animation) { this.currentAnimation = animation; }
    @Override public Animation[] getAnimations() { return new Animation[]{ ANIMATION_SCARE, ANIMATION_HIT }; }

    public void updateAnimation() {
        if (this.currentAnimation != null) {
            setAnimationTick(getAnimationTick() + 1);
            if (getAnimationTick() >= this.currentAnimation.getDuration()) {
                setAnimation(null);
                setAnimationTick(0);
            }
        }
    }

    // ── AI ────────────────────────────────────────────────────────────

    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIRestrictSun(this));
        this.tasks.addTask(3, new EntityAIFleeSun(this, 1.0D));
        this.tasks.addTask(3, aiStare = new GorgonAIStare(this, 1.0D, 15.0F));
        this.tasks.addTask(3, aiMelee = new EntityAIAttackOnCollide(this, 1.0D, false));
        this.tasks.addTask(5, new EntityAIWander(this, 1.0D) {
            @Override public boolean shouldExecute() {
                return rand.nextInt(20) == 0 && super.shouldExecute();
            }
        });
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityLivingBase.class, 8.0F, 1.0F) {
            @Override public boolean continueExecuting() {
                if (this.closestEntity != null && (this.closestEntity instanceof EntityPlayer) &&
                        ((EntityPlayer) this.closestEntity).capabilities.isCreativeMode) return false;
                return super.continueExecuting();
            }
        });
        this.tasks.addTask(6, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 0, true, false, null));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, true, false, null));
        this.tasks.removeTask(aiMelee);
    }

    public void forcePreyToLook(EntityLiving mob) {
        mob.getLookHelper().setLookPosition(
                this.posX, this.posY + (double) this.getEyeHeight(), this.posZ, 10.0F, 10.0F);
    }

    // ── Update ────────────────────────────────────────────────────────

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (playerStatueCooldown > 0) playerStatueCooldown--;

        EntityLivingBase target = (EntityLivingBase) this.getEntityToAttack();
        if (target != null) {
            boolean blindness = this.isPotionActive(Potion.blindness) || target.isPotionActive(Potion.blindness);
            this.getLookHelper().setLookPosition(
                    target.posX, target.posY + (double) target.getEyeHeight(), target.posZ,
                    (float) this.getHorizontalFaceSpeed(), (float) this.getVerticalFaceSpeed());
            if (!blindness && target instanceof EntityLiving && !(target instanceof EntityPlayer)) {
                forcePreyToLook((EntityLiving) target);
            }
        }

        if (target != null
                && isEntityLookingAt(this, target, 0.4)
                && isEntityLookingAt(target, this, 0.4)
                && !isBlindfolded(target)) {

            boolean additionalBlindness = this.isPotionActive(Potion.blindness)
                    || target.isPotionActive(Potion.blindness)
                    || IsImmune.toStone(target);

            if (!additionalBlindness && this.deathTime == 0) {
                if (this.getAnimation() != ANIMATION_SCARE) {
                    this.playSound("examplemod:GORGON_ATTACK", 1.0F, 1.0F);
                    this.setAnimation(ANIMATION_SCARE);
                }

                if (this.getAnimation() == ANIMATION_SCARE && this.getAnimationTick() > 10) {
                    if (!this.worldObj.isRemote) {
                        if (target instanceof EntityPlayer) {
                            // Players: deal lethal damage; if they die, spawn statue
                            target.attackEntityFrom(DamageSource.causeMobDamage(this), Integer.MAX_VALUE);
                            if (!target.isEntityAlive() && playerStatueCooldown == 0) {
                                new StatueCreator(target);
                                playerStatueCooldown = 40;
                            }
                            this.setAttackTarget(null);
                        } else {
                            // Non-player mobs
                            if ((target instanceof EntityLiving && !(target instanceof IBlacklistedFromStatues))
                                    || (!IsImmune.toStone(target)
                                    && (target instanceof IBlacklistedFromStatues
                                    && ((IBlacklistedFromStatues) target).canBeTurnedToStone()))) {

                                StoneEntityProperties properties = EntityPropertiesHandler.INSTANCE
                                        .getProperties(target, StoneEntityProperties.class);
                                EntityLiving attackTarget = (EntityLiving) target;

                                if (properties != null && !properties.isStone) {
                                    properties.isStone = true;
                                    // Spawn EntityStoneStatue server-side; sync isStone to clients
                                    new StatueCreator(target);
                                    ExampleMod.NETWORK_WRAPPER.sendToAll(
                                            new MessageStoneStatue(attackTarget.getEntityId(), true));
                                    this.playSound("examplemod:GORGON_TURN_STONE", 1.0F, 1.0F);
                                    this.setAttackTarget(null);
                                }

                                if (attackTarget instanceof EntityDragonBase) {
                                    EntityDragonBase dragon = (EntityDragonBase) attackTarget;
                                    dragon.setFlying(false);
                                    dragon.setHovering(false);
                                }
                                if (attackTarget instanceof EntityHippogryph) {
                                    EntityHippogryph hippogryph = (EntityHippogryph) attackTarget;
                                    hippogryph.setFlying(false);
                                    hippogryph.setHovering(false);
                                    hippogryph.airTarget = null;
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimationHandler.INSTANCE.updateAnimations(this);
    }

    // ── Statics ───────────────────────────────────────────────────────

    public static boolean isEntityLookingAt(EntityLivingBase looker, EntityLivingBase seen, double degree) {
        degree *= 1 + (looker.getDistanceToEntity(seen) * 0.1);
        Vec3 lookVec = looker.getLookVec().normalize();
        Vec3 diff = Vec3.createVectorHelper(
                seen.posX - looker.posX,
                (seen.boundingBox.minY + (double) seen.getEyeHeight()) - (looker.posY + (double) looker.getEyeHeight()),
                seen.posZ - looker.posZ);
        double distance = diff.lengthVector();
        diff = diff.normalize();
        double dot = lookVec.dotProduct(diff);
        return dot > 1.0D - degree / distance && looker.canEntityBeSeen(seen);
    }

    public static boolean isBlindfolded(EntityLivingBase living) {
        return living != null &&
                ((living.getEquipmentInSlot(4) != null
                        && living.getEquipmentInSlot(4).getItem() == ExampleMod.blindfold)
                        || living.isPotionActive(Potion.blindness));
    }

    // ── Combat ────────────────────────────────────────────────────────

    public void attackEntityWithRangedAttack(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer) && entity instanceof EntityLiving) {
            forcePreyToLook((EntityLiving) entity);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (!(entity instanceof EntityPlayer) && entity instanceof EntityLiving) {
            forcePreyToLook((EntityLiving) entity);
        }
        boolean blindness = this.isPotionActive(Potion.blindness)
                || (this.getAttackTarget() != null && this.getAttackTarget().isPotionActive(Potion.blindness))
                || (this.getAttackTarget() != null && IsImmune.toStone(this.getAttackTarget()));
        if (blindness && this.deathTime == 0) {
            if (this.getAnimation() != ANIMATION_HIT) this.setAnimation(ANIMATION_HIT);
            if (entity instanceof EntityLivingBase) {
                ((EntityLivingBase) entity).addPotionEffect(new PotionEffect(Potion.poison.id, 100, 2));
            }
        }
        return super.attackEntityAsMob(entity);
    }

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        super.setAttackTarget(target);
        if (target != null && !this.worldObj.isRemote) {
            boolean blindness = this.isPotionActive(Potion.blindness)
                    || target.isPotionActive(Potion.blindness)
                    || IsImmune.toStone(target)
                    || (target instanceof IBlacklistedFromStatues
                    && !((IBlacklistedFromStatues) target).canBeTurnedToStone())
                    || isBlindfolded(target);
            if (blindness && this.deathTime == 0) {
                this.tasks.removeTask(aiStare);
                this.tasks.addTask(3, aiMelee);
            } else {
                this.tasks.removeTask(aiMelee);
                this.tasks.addTask(3, aiStare);
            }
        }
    }

    // ── Death ─────────────────────────────────────────────────────────

    @Override
    protected void onDeathUpdate() {
        ++this.deathTime;
        this.livingSoundTime = 20;
        if (this.worldObj.isRemote) {
            for (int k = 0; k < 5; ++k) {
                this.worldObj.spawnParticle("blood",
                        this.posX + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                        this.posY,
                        this.posZ + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                        0.4, 0.1, 0.1);
            }
        }
        if (this.deathTime >= 200) {
            if (!this.worldObj.isRemote && (this.isPlayer() || (this.recentlyHit > 0 && this.canDropLoot()))) {
                int i = this.getExperiencePoints(this.attackingPlayer);
                while (i > 0) {
                    int j = EntityXPOrb.getXPSplit(i);
                    i -= j;
                    this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, j));
                }
            }
            this.setDead();
            for (int k = 0; k < 20; ++k) {
                this.worldObj.spawnParticle("explode",
                        this.posX + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                        this.posY + (this.rand.nextFloat() * this.height),
                        this.posZ + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                        this.rand.nextGaussian() * 0.02D,
                        this.rand.nextGaussian() * 0.02D,
                        this.rand.nextGaussian() * 0.02D);
            }
        }
    }

    // ── Attributes / sounds / misc ────────────────────────────────────

    @Override
    protected int getExperiencePoints(EntityPlayer player) { return 30; }
    protected boolean canDropLoot() { return true; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        this.entityDropItem(new ItemStack(ExampleMod.gorgonHead), 0.0F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100D);
    }

    protected int getHorizontalFaceSpeed() { return 10; }

    @Override protected String getLivingSound() { return "examplemod:GORGON_IDLE"; }
    @Override protected String getHurtSound()   { return "examplemod:GORGON_HURT"; }
    @Override protected String getDeathSound()  { return "examplemod:GORGON_DIE"; }

    @Override public boolean isNoDespawnRequired() { return true; }
    @Override protected boolean canDespawn()        { return false; }
    @Override public boolean shouldAnimalsFear(Entity entity) { return true; }
}
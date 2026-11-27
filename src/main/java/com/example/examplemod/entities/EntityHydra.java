package com.example.examplemod.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.animation.Animation;

public class EntityHydra extends EntityMob implements IAnimatedEntity {
    public static final int HEADS = 9;

    // Data fields
    private int variant;
    private int headCount;
    private int severedHead;
    private int strikeCooldown;
    private int breathCooldown;
    private EntityHydraHead[] headBoxes;

    // Animation progress fields
    public boolean[] isStriking = new boolean[HEADS];
    public float[] strikingProgress = new float[HEADS];
    public float[] prevStrikeProgress = new float[HEADS];
    public boolean[] isBreathing = new boolean[HEADS];
    public float[] speakingProgress = new float[HEADS];
    public float[] prevSpeakingProgress = new float[HEADS];
    public float[] breathProgress = new float[HEADS];
    public float[] prevBreathProgress = new float[HEADS];

    // IAnimatedEntity fields
    private int animationTick;
    private Animation currentAnimation;

    public EntityHydra(World world) {
        super(world);
        this.setSize(2.8F, 1.39F);
        this.headCount = 3;
        this.severedHead = -1;
        this.strikeCooldown = 0;
        this.breathCooldown = 0;
        this.headBoxes = new EntityHydraHead[HEADS]; // Initialize parts as needed
        this.initAI();
    }

    public EntityHydra(World world, double v, float v1, double v2) {
        super(world);
        this.setPosition(v,v1,v2);
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
    }

    private void initAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, true));
        this.tasks.addTask(3, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(5, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();

        // Update animation progress for each head
        for (int i = 0; i < HEADS; i++) {
            prevStrikeProgress[i] = strikingProgress[i];
            prevSpeakingProgress[i] = speakingProgress[i];
            prevBreathProgress[i] = breathProgress[i];

            // Update striking progress
            if (isStriking[i]) {
                strikingProgress[i] += 2.5F;
                if (strikingProgress[i] > 10.0F) {
                    isStriking[i] = false;
                }
            } else if (strikingProgress[i] > 0.0F) {
                strikingProgress[i] -= 2.5F;
                if (strikingProgress[i] < 0.0F) {
                    strikingProgress[i] = 0.0F;
                }
            }

            // Update breathing progress
            if (isBreathing[i]) {
                if (breathProgress[i] < 10.0F) {
                    breathProgress[i] += 1.0F;
                }
            } else if (breathProgress[i] > 0.0F) {
                breathProgress[i] -= 1.0F;
                if (breathProgress[i] < 0.0F) {
                    breathProgress[i] = 0.0F;
                }
            }

            // Update speaking progress (decay over time)
            if (speakingProgress[i] > 0.0F) {
                speakingProgress[i] -= 0.1F;
                if (speakingProgress[i] < 0.0F) {
                    speakingProgress[i] = 0.0F;
                }
            }
        }

        // Example behavior: choose a head to strike or breathe based on target proximity.
        if (this.getAttackTarget() != null) {
            int index = this.rand.nextInt(this.headCount);
            if (this.getDistanceToEntity(this.getAttackTarget()) < 6.0D && strikeCooldown == 0) {
                isStriking[index] = true;
                strikeCooldown = 20;
                this.attackEntityAsMob(this.getAttackTarget());
            } else if (breathCooldown == 0) {
                isBreathing[index] = true;
                breathCooldown = 40;
            }
        }
        if (strikeCooldown > 0) {
            strikeCooldown--;
        }
        if (breathCooldown > 0) {
            breathCooldown--;
        }

        // Update animation tick if an animation is running
        if (this.currentAnimation != null) {
            animationTick++;
        }
    }

    public boolean attackEntityAsMob(Entity entity) {
        entity.attackEntityFrom(DamageSource.causeMobDamage(this),
                (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
        return true;
    }

    // Delegate damage from a head part to the main entity.
    public boolean attackEntityFromPart(Entity part, DamageSource source, float damage) {
        return this.attackEntityFrom(source, damage);
    }

    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Variant", this.variant);
        compound.setInteger("HeadCount", this.headCount);
        compound.setInteger("SeveredHead", this.severedHead);
    }

    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.variant = compound.getInteger("Variant");
        this.headCount = compound.getInteger("HeadCount");
        this.severedHead = compound.getInteger("SeveredHead");
    }

    public int getHeadCount() {
        return MathHelper.clamp_int(this.headCount, 1, HEADS);
    }

    public void setHeadCount(int count) {
        this.headCount = MathHelper.clamp_int(count, 1, HEADS);
    }

    public int getSeveredHead() {
        return this.severedHead;
    }

    public void setSeveredHead(int index) {
        this.severedHead = index;
    }

    // IAnimatedEntity implementation

    @Override
    public int getAnimationTick() {
        return animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        this.animationTick = tick;
    }

    @Override
    public Animation getAnimation() {
        return currentAnimation;
    }

    @Override
    public void setAnimation(Animation animation) {
        this.currentAnimation = animation;
    }

    @Override
    public Animation[] getAnimations() {
        return new Animation[0]; // Return an empty array or your custom animations if defined
    }

    public int getVariant() {
        return 0;
    }

    public void triggerHeadFlags(int extraData) {

    }
}

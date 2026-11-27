package com.example.examplemod.entities;

import com.example.examplemod.entities.IFChainBuffer;
import com.example.examplemod.enums.EnumSeaSerpent;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.entity.multipart.IMultipartEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class EntitySeaSerpent extends EntityAnimal
        implements IAnimatedEntity, IMultipartEntity, IVillagerFear, IAnimalFear {

    public static final Animation ANIMATION_BITE  = Animation.create(15);
    public static final Animation ANIMATION_SPEAK = Animation.create(15);
    public static final Animation ANIMATION_ROAR  = Animation.create(40);
    public static final int TIME_BETWEEN_JUMPS = 170;
    public static final int TIME_BETWEEN_ROARS = 300;
    private static final int DW_VARIANT   = 25;
    private static final int DW_SCALE     = 26;
    private static final int DW_JUMPING   = 27;
    private static final int DW_BREATHING = 28;
    private static final int DW_ANCIENT   = 29;
    public static final double SEA_SERPENT_BASE_HEALTH    = 20D;
    public static final double SEA_SERPENT_ATTACK_STRENGTH = 4D;
    public static final int    DRAGON_TARGET_SEARCH_LENGTH = 128;

    @SideOnly(Side.CLIENT) public IFChainBuffer roll_buffer;
    @SideOnly(Side.CLIENT) public IFChainBuffer tail_buffer;
    @SideOnly(Side.CLIENT) public IFChainBuffer head_buffer;
    @SideOnly(Side.CLIENT) public IFChainBuffer pitch_buffer;

    public int   swimCycle;
    public float orbitRadius    = 0.0F;
    public float jumpProgress   = 0.0F;
    public float wantJumpProgress = 0.0F;
    public float jumpRot        = 0.0F;
    public float breathProgress = 0.0F;
    public boolean attackDecision = false;
    @Nullable public astrotibs.villagenames.utility.BlockPos orbitPos = null;

    private EntityMultipart[] segments = new EntityMultipart[9];
    private float lastScale;
    private boolean segmentsDirty = true;
    private SwimBehavior swimBehavior    = SwimBehavior.WANDER;
    private boolean changedSwimBehavior  = false;
    private int     ticksCircling        = 0;
    private boolean isArcing             = false;
    private float   arcingYAdditive      = 0F;
    private int     ticksSinceJump       = 0;
    private int     ticksSinceRoar       = 0;
    private int     ticksJumping         = 0;
    private int       animationTick;
    private Animation currentAnimation;
    private boolean isBreathing;

    private double targetX, targetY, targetZ;
    private double targetSpeed;
    private boolean hasSwimTarget = false;

    // netSpeed lerps toward targetSpeed each tick — ComplexCreature.moveCreature() pattern.
    private double netSpeed = 0.0D;

    public EntitySeaSerpent(World world) {
        super(world);
        this.dataWatcher.addObject(DW_VARIANT,   0);
        this.dataWatcher.addObject(DW_SCALE,     0F);
        this.dataWatcher.addObject(DW_JUMPING,   (byte) 0);
        this.dataWatcher.addObject(DW_BREATHING, (byte) 0);
        this.dataWatcher.addObject(DW_ANCIENT,   (byte) 0);
        this.setSize(0.5F, 0.5F);
        this.ignoreFrustumCheck = true;
        if (FMLCommonHandler.instance().getSide().isClient()) {
            roll_buffer  = new IFChainBuffer();
            pitch_buffer = new IFChainBuffer();
            tail_buffer  = new IFChainBuffer();
            head_buffer  = new IFChainBuffer();
        }
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(
                Math.min(2048, DRAGON_TARGET_SEARCH_LENGTH));
    }

    private void updateAttributes() {
        float mod = getAncientModifier();
        float scale = getSeaSerpentScale();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .setBaseValue(Math.min(0.25D, 0.15D * scale * mod));
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .setBaseValue(Math.max(4, SEA_SERPENT_ATTACK_STRENGTH * scale * mod));
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
                .setBaseValue(Math.max(10, SEA_SERPENT_BASE_HEALTH * scale * mod));
    }

    private float getAncientModifier() { return isAncient() ? 1.5F : 1.0F; }

    protected void initEntityAI() {
        this.tasks.addTask(1, new AISwimBite());
        this.tasks.addTask(2, new AISwimWander());
        this.tasks.addTask(3, new AISwimCircle());
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(
                this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(
                this, net.minecraft.entity.passive.EntityVillager.class, 0, true));
    }

    public void setSwimTarget(double x, double y, double z, double speed) {
        this.targetX     = x;
        this.targetY     = y;
        this.targetZ     = z;
        this.targetSpeed = speed;
        this.hasSwimTarget = true;
    }

    public void clearSwimTarget() { this.hasSwimTarget = false; }

    /**
     * Drives movement toward the swim target each tick.
     * Exact port of ComplexCreature.moveCreature() / moveByPathing():
     *
     *   netSpeed += (desiredSpeed - netSpeed) * 0.1          // smooth acceleration
     *   getLookHelper().setLookPosition(target...)            // face target
     *   moveEntity(lookVec * netSpeed)                        // direct displacement
     *
     * Using moveEntity() directly (not motionX/Y/Z) is the critical difference:
     * vanilla water physics in moveEntityWithHeading() resets motionX/Y/Z to values
     * derived from getAIMoveSpeed() which is ~0 for this entity, so any motion we
     * write to motionX/Y/Z gets discarded. moveEntity() bypasses that entirely.
     */
    private void updateDriveMovement() {
        double desiredSpeed = 0.0D;

        if (hasSwimTarget) {
            double d0 = targetX - posX;
            double d1 = targetY - posY;
            double d2 = targetZ - posZ;
            double dist = MathHelper.sqrt_double(d0*d0 + d1*d1 + d2*d2);

            int stopDist = (swimBehavior == SwimBehavior.JUMP) ? 10 : 3;
            if (dist < stopDist) {
                hasSwimTarget = false;
                if (swimBehavior == SwimBehavior.JUMP) {
                    swimBehavior = SwimBehavior.WANDER;
                    ticksSinceJump = 0;
                    setJumpingOutOfWater(false);
                }
            } else {
                // Face the swim waypoint — ComplexCreature.moveByPathing() line 143
                getLookHelper().setLookPosition(targetX, targetY, targetZ, 10.0F, 85.0F);

                // Override yaw to face attack target (not waypoint) when attacking
                if (!isArcing && getAttackTarget() != null && swimBehavior != SwimBehavior.JUMP) {
                    double dx = getAttackTarget().posX - posX;
                    double dz = getAttackTarget().posZ - posZ;
                    rotationYaw = -(float)(Math.atan2(dx, dz) * (180D / Math.PI));
                    renderYawOffset = rotationYaw;
                }

                // ComplexCreature.getMovementSpeed() = movementSpeed * 1.8
                desiredSpeed = targetSpeed
                        * getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()
                        * 1.8D;
            }
        }

        // Smooth acceleration: ComplexCreature line 116
        netSpeed += (desiredSpeed - netSpeed) * 0.1D;

        // Direct displacement: ComplexCreature line 127
        if (netSpeed > 0.001D) {
            Vec3 look = getLookVec();
            moveEntity(look.xCoord * netSpeed, look.yCoord * netSpeed, look.zCoord * netSpeed);
        }
    }

    public void resetParts(float scale) {
        clearParts();
        segments = new EntityMultipart[9];
        for (int i = 0; i < segments.length; i++) {
            float radius, sizeX, sizeY;
            if (i > 3) {
                radius = (2F - ((i + 1) * 0.55F)) * scale;
                sizeX  = 0.5F * scale;
                sizeY  = 0.5F * scale;
            } else {
                radius = (1.8F - (i * 0.5F)) * scale;
                sizeX  = 0.45F * scale;
                sizeY  = 0.4F  * scale;
            }
            segments[i] = new EntityMultipart(this, radius, 0, 0, sizeX, sizeY, 1);
        }
        segmentsDirty = true;
    }

    private void clearParts() {
        if (segments == null) return;
        for (EntityMultipart p : segments) {
            if (p != null) {
                p.setDead();
                if (!worldObj.isRemote) worldObj.removePlayerEntityDangerously(p);
                else worldObj.removeEntity(p);
            }
        }
        segments = new EntityMultipart[9];
    }

    private void updateParts() {
        if (segments == null) return;
        for (EntityMultipart p : segments) {
            if (p != null && !p.isDead) p.onUpdate();
        }
    }

    @Override
    public Entity[] getParts() {
        if (segments == null) return new Entity[0];
        int count = 0;
        for (EntityMultipart seg : segments) if (seg != null) count++;
        if (count == 0) return new Entity[0];
        Entity[] result = new Entity[count];
        int i = 0;
        for (EntityMultipart seg : segments) if (seg != null) result[i++] = seg;
        return result;
    }

    @Override
    public void setDead() {
        clearParts();
        super.setDead();
    }

    @Override
    public void setScaleForAge(boolean par1) {
        float scale = getSeaSerpentScale();
        if (scale == 0) return;
        this.setScale(scale);
        if (scale != lastScale) {
            resetParts(scale);
            lastScale = scale;
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!worldObj.isRemote) {
            float scale = getSeaSerpentScale();
            if (scale > 0) {
                if (segments == null || segments[0] == null) {
                    resetParts(scale);
                }
                if (segmentsDirty) {
                    segmentsDirty = false;
                    for (EntityMultipart seg : segments) {
                        if (seg != null && !seg.addedToChunk) {
                            worldObj.spawnEntityInWorld(seg);
                        }
                    }
                }
            }
        }
        setScaleForAge(true);
        updateParts();
        if (worldObj.isRemote && isInWater()) {
            int count = (int) getSeaSerpentScale();
            spawnParticlesAroundEntity("bubble", this, count);
            for (EntityMultipart seg : segments) {
                if (seg != null) spawnParticlesAroundEntity("bubble", seg, count);
            }
        }
        if (!worldObj.isRemote && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
            setDead();
            return;
        }
        AnimationHandler.INSTANCE.updateAnimations(this);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!worldObj.isRemote) {
            if (isJumpingOutOfWater() && swimBehavior == SwimBehavior.WANDER
                    && shouldStopJumping()) {
                motionY -= 0.25D;
                if (isInWater()) {
                    setJumpingOutOfWater(false);
                    ticksSinceJump = 0;
                }
            }
            if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL
                    && getAttackTarget() instanceof EntityPlayer) {
                setAttackTarget(null);
            }
        }

        boolean breathing = isBreathing()
                && getAnimation() != ANIMATION_BITE
                && getAnimation() != ANIMATION_ROAR;
        boolean jumping   = !isInWater() && !onGround && motionY >= 0;
        boolean wantJumping = false;
        boolean prevJumping = isJumpingOutOfWater();

        ticksSinceRoar++;
        ticksSinceJump++;

        if (ticksSinceRoar > TIME_BETWEEN_ROARS && isAtSurface()
                && getAnimation() != ANIMATION_BITE
                && jumpProgress == 0 && !isJumpingOutOfWater()) {
            setAnimation(ANIMATION_ROAR);
            ticksSinceRoar = 0;
        }
        if (getAnimation() == ANIMATION_ROAR && getAnimationTick() == 1) {
            worldObj.playSoundAtEntity(this, "examplemod:sea_serpent_roar",
                    getSoundVolume() + 1, 1F);
        }
        if (getAnimation() == ANIMATION_BITE && getAnimationTick() == 5) {
            worldObj.playSoundAtEntity(this, "examplemod:sea_serpent_bite",
                    getSoundVolume(), 1F);
        }

        if (isJumpingOutOfWater()) ticksJumping++;
        else ticksJumping = 0;

        if (isJumpingOutOfWater()
                && isWaterBlock(worldObj, new astrotibs.villagenames.utility.BlockPos(this).up(2))) {
            setJumpingOutOfWater(false);
        }
        if (!isJumpingOutOfWater()
                && !isWaterBlock(worldObj, new astrotibs.villagenames.utility.BlockPos(this).up())
                && (ticksSinceJump > TIME_BETWEEN_JUMPS || getAttackTarget() != null)) {
            ticksSinceJump = 0;
            setJumpingOutOfWater(true);
        }

        if (swimCycle < 38) swimCycle += 2; else swimCycle = 0;

        if (breathing && breathProgress < 20F)    breathProgress += 0.5F;
        else if (!breathing && breathProgress > 0) breathProgress -= 0.5F;
        if (jumping && jumpProgress < 10F)        jumpProgress += 0.5F;
        else if (!jumping && jumpProgress > 0)    jumpProgress -= 0.5F;
        if (wantJumping && wantJumpProgress < 10F)     wantJumpProgress += 2F;
        else if (!wantJumping && wantJumpProgress > 0) wantJumpProgress -= 2F;
        if (isJumpingOutOfWater() && jumpRot < 1F)     jumpRot += 0.1F;
        else if (!isJumpingOutOfWater() && jumpRot > 0) jumpRot -= 0.1F;

        if (prevJumping && !isJumpingOutOfWater()) {
            worldObj.playSoundAtEntity(this, "examplemod:sea_serpent_splash", 5F, 0.75F);
            spawnSlamParticles("fireworksSpark");
            spawnSlamParticles("bubble");
            spawnSlamParticles("bubble");
            spawnSlamParticles("bubble");
            doSplashDamage();
        }

        renderYawOffset = rotationYaw;
        rotationPitch   = MathHelper.clamp_float((float)(motionY * 20F), -90F, 90F);

        if (worldObj.isRemote) {
            pitch_buffer.calculateChainWaveBuffer(90, 10, 10F, 0.5F, this);
            if (!jumping) {
                tail_buffer.calculateChainSwingBuffer(70, 20, 5F, this);
                head_buffer.calculateChainSwingBuffer(70, 20, 5F, this);
            }
        }

        if (!worldObj.isRemote) {
            if (changedSwimBehavior) changedSwimBehavior = false;

            if (attackDecision) setBreathing(false);

            EntityLivingBase target = getAttackTarget();
            if (target != null && getAnimation() != ANIMATION_ROAR) {
                if (!attackDecision) {
                    Vec3 thisPos   = Vec3.createVectorHelper(posX, posY, posZ);
                    Vec3 targetPos = Vec3.createVectorHelper(
                            target.posX, target.posY, target.posZ);
                    if (!target.isInWater()
                            || !isDirectPathBetweenPoints(thisPos, targetPos)
                            || getDistanceSqToEntity(target) < 60 * getSeaSerpentScale()) {
                        attackDecision = true;
                    }
                    if (!attackDecision) shoot(target);
                } else {
                    if (getDistanceSqToEntity(target) > 500 * getSeaSerpentScale()) {
                        attackDecision = false;
                    }
                }
            } else {
                setBreathing(false);
            }

            if (swimBehavior == SwimBehavior.CIRCLE) ticksCircling++;
            else ticksCircling = 0;

            if (target != null) {
                if (isInWater()) {
                    if (attackDecision) {
                        if (isPreyAtSurface() && getDistanceSqToEntity(target) < 200 * getSeaSerpentScale()) {
                            swimBehavior = SwimBehavior.JUMP;
                        } else {
                            swimBehavior = SwimBehavior.ATTACK;
                        }
                    } else {
                        swimBehavior = SwimBehavior.ATTACK;
                    }
                } else if (onGround) {
                    swimBehavior = SwimBehavior.ATTACK;
                } else {
                    swimBehavior = SwimBehavior.WANDER;
                }
            } else {
                if (swimBehavior == SwimBehavior.JUMP
                        && getDistanceSqToEntity(target != null ? target : this) > 200 * getSeaSerpentScale()) {
                    swimBehavior = SwimBehavior.WANDER;
                    ticksSinceJump = 0;
                    setJumpingOutOfWater(false);
                }
            }

            if (swimBehavior != SwimBehavior.JUMP
                    && swimBehavior != SwimBehavior.ATTACK
                    && ticksSinceJump > TIME_BETWEEN_JUMPS) {
                swimBehavior = SwimBehavior.JUMP;
            }

            if (swimBehavior != SwimBehavior.ATTACK) arcingYAdditive = 0;

            if (swimBehavior == SwimBehavior.JUMP && motionY < 0 && !isInWater()) {
                swimBehavior   = SwimBehavior.WANDER;
                ticksSinceJump = 0;
                setJumpingOutOfWater(false);
            }
            if (swimBehavior == SwimBehavior.ATTACK && target != null && !target.isInWater()) {
                swimBehavior = SwimBehavior.WANDER;
                faceEntity(target, 360, 360);
            }
            if (swimBehavior == SwimBehavior.ATTACK && (target == null
                    || !isDirectPathBetweenPoints(
                    Vec3.createVectorHelper(posX, posY, posZ),
                    Vec3.createVectorHelper(target.posX, target.posY, target.posZ)))) {
                swimBehavior = SwimBehavior.WANDER;
            }

            // Drive movement — ComplexCreature.moveCreature() pattern
            updateDriveMovement();

            // Buoyancy — counteracts gravity between moveEntity() calls
            if (isInWater()) motionY += 0.04D;
        }

        if (getAnimation() == ANIMATION_BITE && getAttackTarget() != null
                && (isTouchingMob(getAttackTarget())
                || getDistanceSqToEntity(getAttackTarget()) < 50)) {
            hurtMob(getAttackTarget());
        }

        if (!worldObj.isRemote) breakBlock();

        if (!worldObj.isRemote && isRiding() && ridingEntity instanceof EntityBoat) {
            EntityBoat boat = (EntityBoat) ridingEntity;
            mountEntity(null);
            boat.setDead();
        }
    }

    private void shoot(EntityLivingBase entity) {
        if (!isInWater()) {
            setBreathing(false);
            attackDecision = true;
            return;
        }
        if (isBreathing()) {
            if (ticksExisted % 40 == 0) {
                worldObj.playSoundAtEntity(this, "examplemod:sea_serpent_breath", 4F, 1F);
            }
            if (ticksExisted % 5 == 0 && !entity.isDead) {
                float headX = (float)(segments[0].posX + 0.3F * getSeaSerpentScale()
                        * Math.cos((rotationYaw + 90) * Math.PI / 180));
                float headZ = (float)(segments[0].posZ + 0.3F * getSeaSerpentScale()
                        * Math.sin((rotationYaw + 90) * Math.PI / 180));
                float headY = (float)(segments[0].posY + 0.2F * getSeaSerpentScale());
                double dx = entity.posX - headX;
                double dy = entity.posY - headY;
                double dz = entity.posZ - headZ;
                EntitySeaSerpentBubble bubble = new EntitySeaSerpentBubble(
                        worldObj, this, dx, dy, dz);
                bubble.setPosition(headX, headY, headZ);
                worldObj.spawnEntityInWorld(bubble);
            }
            if (entity.isDead) {
                setBreathing(false);
                attackDecision = getRNG().nextBoolean();
            }
        } else {
            setBreathing(true);
        }
        faceEntity(entity, 360, 360);
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (getAnimation() != ANIMATION_BITE) {
            setAnimation(ANIMATION_BITE);
            return true;
        }
        return false;
    }

    private void hurtMob(EntityLivingBase entity) {
        if (getAnimation() == ANIMATION_BITE && entity != null && getAnimationTick() > 6) {
            entity.attackEntityFrom(DamageSource.causeMobDamage(this),
                    (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
            attackDecision = getRNG().nextBoolean();
        }
    }

    private void doSplashDamage() {
        double r = 2D * getSeaSerpentScale();
        @SuppressWarnings("unchecked")
        List<Entity> list = worldObj.getEntitiesWithinAABBExcludingEntity(
                this, boundingBox.expand(r, r * 0.5D, r));
        for (Entity e : list) {
            if (e instanceof EntitySeaSerpent) continue;
            if (!(e instanceof EntityLivingBase)) continue;
            e.attackEntityFrom(DamageSource.causeMobDamage(this),
                    (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
            destroyBoat(e);
            double xRatio = posX - e.posX;
            double zRatio = posZ - e.posZ;
            float dist = MathHelper.sqrt_double(xRatio*xRatio + zRatio*zRatio);
            if (dist == 0) continue;
            float strength = 0.3F * getSeaSerpentScale();
            e.motionX /= 2D;
            e.motionZ /= 2D;
            e.motionX -= xRatio / dist * strength;
            e.motionZ -= zRatio / dist * strength;
            e.motionY += strength;
            if (motionY > 0.4D) motionY = 0.4D;
        }
    }

    public void destroyBoat(Entity sailor) {
        if (sailor.ridingEntity instanceof EntityBoat && !worldObj.isRemote) {
            EntityBoat boat = (EntityBoat) sailor.ridingEntity;
            boat.setDead();
            if (worldObj.getGameRules().getGameRuleBooleanValue("doEntityDrops")) {
                for (int i = 0; i < 3; i++)
                    boat.entityDropItem(new ItemStack(Item.getItemFromBlock(Blocks.planks), 1, 0), 0F);
                for (int i = 0; i < 2; i++)
                    boat.entityDropItem(new ItemStack(Items.stick, 1), 0F);
            }
        }
    }

    public static astrotibs.villagenames.utility.BlockPos getPositionRelativeToSeafloor(
            EntitySeaSerpent entity, World world, double x, double z, Random rand) {
        astrotibs.villagenames.utility.BlockPos topY    = new astrotibs.villagenames.utility.BlockPos(x, entity.posY, z);
        astrotibs.villagenames.utility.BlockPos bottomY = new astrotibs.villagenames.utility.BlockPos(x, entity.posY, z);
        while (isWaterBlock(world, topY) && topY.getY() < world.getHeight())
            topY = topY.up();
        while (isWaterBlock(world, bottomY) && bottomY.getY() > 0)
            bottomY = bottomY.down();
        if (entity.ticksSinceJump > TIME_BETWEEN_JUMPS)
            return topY.up((int) Math.ceil(3 * entity.getSeaSerpentScale()));
        if (entity.ticksSinceRoar > TIME_BETWEEN_ROARS || entity.getAnimation() == ANIMATION_ROAR)
            return topY.down();
        for (int i = 0; i < 5; i++) {
            int range = Math.max(1, topY.getY() - bottomY.getY() - 2);
            astrotibs.villagenames.utility.BlockPos pos =
                    new astrotibs.villagenames.utility.BlockPos(x, bottomY.getY() + 1 + rand.nextInt(range), z);
            if (isWaterBlock(world, pos)) return pos;
        }
        return new astrotibs.villagenames.utility.BlockPos(entity.posX, entity.posY, entity.posZ);
    }

    public static astrotibs.villagenames.utility.BlockPos getPositionInOrbit(
            EntitySeaSerpent entity, World world,
            astrotibs.villagenames.utility.BlockPos orbit, Random rand) {
        float possibleOrbitRadius = entity.orbitRadius + 10F;
        float radius = 5 * entity.getSeaSerpentScale();
        float angle  = 0.01745329251F * possibleOrbitRadius;
        double extraX = radius * MathHelper.sin((float)(Math.PI + angle));
        double extraZ = radius * MathHelper.cos(angle);
        entity.orbitRadius = possibleOrbitRadius;
        return new astrotibs.villagenames.utility.BlockPos(
                orbit.getX() + extraX, orbit.getY(), orbit.getZ() + extraZ);
    }

    public static astrotibs.villagenames.utility.BlockPos getPositionPreyArc(
            EntitySeaSerpent entity,
            astrotibs.villagenames.utility.BlockPos target, World world) {
        float radius = 10 * entity.getSeaSerpentScale();
        entity.renderYawOffset = entity.rotationYaw;
        float angle  = 0.01745329251F * entity.renderYawOffset;
        double extraX  = radius * MathHelper.sin((float)(Math.PI + angle));
        double extraZ  = radius * MathHelper.cos(angle);
        double signum  = Math.signum(target.getY() + 0.5F - entity.posY);
        entity.isArcing = true;
        astrotibs.villagenames.utility.BlockPos pos = new astrotibs.villagenames.utility.BlockPos(
                target.getX() + extraX,
                target.getY() + entity.rand.nextInt(5) * signum,
                target.getZ() + extraZ);
        return clampBlockPosToWater(entity, world, pos);
    }

    private static astrotibs.villagenames.utility.BlockPos clampBlockPosToWater(
            Entity entity, World world, astrotibs.villagenames.utility.BlockPos pos) {
        astrotibs.villagenames.utility.BlockPos topY    = new astrotibs.villagenames.utility.BlockPos(pos.getX(), entity.posY, pos.getZ());
        astrotibs.villagenames.utility.BlockPos bottomY = new astrotibs.villagenames.utility.BlockPos(pos.getX(), entity.posY, pos.getZ());
        while (isWaterBlock(world, topY) && topY.getY() < world.getHeight()) topY = topY.up();
        while (isWaterBlock(world, bottomY) && bottomY.getY() > 0)           bottomY = bottomY.down();
        return new astrotibs.villagenames.utility.BlockPos(
                pos.getX(),
                MathHelper.clamp_double(pos.getY(), bottomY.getY() + 1, topY.getY() - 1),
                pos.getZ());
    }

    public static boolean isWaterBlock(World world,
                                       astrotibs.villagenames.utility.BlockPos pos) {
        return world.getBlock(pos.getX(), pos.getY(), pos.getZ()).getMaterial() == Material.water;
    }

    public boolean isDirectPathBetweenPoints(Vec3 from, Vec3 to) {
        MovingObjectPosition mop = worldObj.func_147447_a(from,
                Vec3.createVectorHelper(to.xCoord, to.yCoord + height * 0.5D, to.zCoord),
                false, true, false);
        return mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
    }

    private boolean isTouchingMob(Entity entity) {
        float s = getSeaSerpentScale();
        if (boundingBox.expand(s*3, s*3, s*3).intersectsWith(entity.boundingBox)) return true;
        for (EntityMultipart seg : segments) {
            if (seg != null && seg.boundingBox.expand(s*2, s*2, s*2).intersectsWith(entity.boundingBox))
                return true;
        }
        return false;
    }

    private boolean isPreyAtSurface() {
        EntityLivingBase target = getAttackTarget();
        if (target == null) return false;
        astrotibs.villagenames.utility.BlockPos pos = new astrotibs.villagenames.utility.BlockPos(target);
        return !isWaterBlock(worldObj, pos.up((int) Math.ceil(target.height)));
    }

    public boolean isAtSurface() {
        astrotibs.villagenames.utility.BlockPos pos = new astrotibs.villagenames.utility.BlockPos(this);
        return isWaterBlock(worldObj, pos.down()) && !isWaterBlock(worldObj, pos.up());
    }

    private boolean shouldStopJumping() {
        int topY = worldObj.getTopSolidOrLiquidBlock((int) posX, (int) posZ);
        Block blockBelow = worldObj.getBlock((int) posX, topY - 1, (int) posZ);
        return ticksJumping > 30 || blockBelow.getMaterial() != Material.water;
    }

    public boolean wantsToJump() {
        return ticksSinceJump > TIME_BETWEEN_JUMPS && swimBehavior == SwimBehavior.JUMP;
    }

    public void breakBlock() {
        for (int a = (int) Math.round(boundingBox.minX) - 2;
             a <= (int) Math.round(boundingBox.maxX) + 2; a++) {
            for (int b = (int) Math.round(boundingBox.minY) - 1;
                 b <= (int) Math.round(boundingBox.maxY) + 2 && b <= 127; b++) {
                for (int c = (int) Math.round(boundingBox.minZ) - 2;
                     c <= (int) Math.round(boundingBox.maxZ) + 2; c++) {
                    Block block = worldObj.getBlock(a, b, c);
                    int meta = worldObj.getBlockMetadata(a, b, c);
                    Material mat = block.getMaterial();
                    if (mat != Material.air && !(block instanceof BlockLiquid)
                            && (mat == Material.plants || mat == Material.leaves)) {
                        if (!worldObj.isRemote) {
                            block.dropBlockAsItem(worldObj, a, b, c, meta, 0);
                            worldObj.setBlockToAir(a, b, c);
                        }
                    }
                }
            }
        }
    }

    private void spawnParticlesAroundEntity(String name, Entity entity, int count) {
        for (int i = 0; i < count; i++) {
            double x = entity.posX + (rand.nextFloat() * entity.width * 2F) - entity.width;
            double y = entity.posY + 0.5D + (rand.nextFloat() * entity.height);
            double z = entity.posZ + (rand.nextFloat() * entity.width * 2F) - entity.width;
            if (worldObj.getBlock(MathHelper.floor_double(x),
                    MathHelper.floor_double(y),
                    MathHelper.floor_double(z)).getMaterial() == Material.water) {
                worldObj.spawnParticle(name, x, y, z, 0, 0, 0);
            }
        }
    }

    private void spawnSlamParticles(String name) {
        for (int i = 0; i < getSeaSerpentScale() * 3; i++) {
            for (int i1 = 0; i1 < 20; i1++) {
                double mx = rand.nextGaussian() * 0.07D;
                double my = rand.nextGaussian() * 0.07D;
                double mz = rand.nextGaussian() * 0.07D;
                float radius = 1.25F * getSeaSerpentScale();
                float angle  = 0.01745329251F * renderYawOffset + i1;
                double extraX = radius * MathHelper.sin((float)(Math.PI + angle));
                double extraZ = radius * MathHelper.cos(angle);
                if (worldObj.isRemote)
                    worldObj.spawnParticle(name, posX + extraX, posY + 0.8F, posZ + extraZ, mx, my, mz);
            }
        }
    }

    public float getSeaSerpentScale() { return dataWatcher.getWatchableObjectFloat(DW_SCALE); }
    private void setSeaSerpentScale(float scale) { dataWatcher.updateObject(DW_SCALE, scale); updateAttributes(); }
    public int  getVariant()             { return dataWatcher.getWatchableObjectInt(DW_VARIANT); }
    public void setVariant(int v)        { dataWatcher.updateObject(DW_VARIANT, v); }
    public boolean isJumpingOutOfWater() { return dataWatcher.getWatchableObjectByte(DW_JUMPING) == 1; }
    public void setJumpingOutOfWater(boolean b) { dataWatcher.updateObject(DW_JUMPING, (byte)(b?1:0)); }
    public boolean isAncient()           { return dataWatcher.getWatchableObjectByte(DW_ANCIENT) == 1; }
    public void setAncient(boolean b)    { dataWatcher.updateObject(DW_ANCIENT, (byte)(b?1:0)); }
    public boolean isBreathing() {
        if (worldObj.isRemote) { isBreathing = dataWatcher.getWatchableObjectByte(DW_BREATHING) == 1; return isBreathing; }
        return isBreathing;
    }
    public void setBreathing(boolean b) {
        dataWatcher.updateObject(DW_BREATHING, (byte)(b?1:0));
        if (!worldObj.isRemote) isBreathing = b;
    }

    @Override public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Variant",           getVariant());
        tag.setInteger("TicksSinceRoar",    ticksSinceRoar);
        tag.setFloat("Scale",               getSeaSerpentScale());
        tag.setBoolean("JumpingOutOfWater", isJumpingOutOfWater());
        tag.setBoolean("AttackDecision",    attackDecision);
        tag.setBoolean("Breathing",         isBreathing());
        tag.setBoolean("Ancient",           isAncient());
    }

    @Override public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setVariant(tag.getInteger("Variant"));
        ticksSinceRoar = tag.getInteger("TicksSinceRoar");
        setSeaSerpentScale(tag.getFloat("Scale"));
        setJumpingOutOfWater(tag.getBoolean("JumpingOutOfWater"));
        attackDecision = tag.getBoolean("AttackDecision");
        setBreathing(tag.getBoolean("Breathing"));
        setAncient(tag.getBoolean("Ancient"));
    }

    @Override public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        setVariant(getRNG().nextInt(7));
        boolean ancient = getRNG().nextInt(16) == 1;
        if (ancient) { setAncient(true); setSeaSerpentScale(6F + getRNG().nextFloat() * 3F); }
        else          { setSeaSerpentScale(1.5F + getRNG().nextFloat() * 4F); }
        setHealth(getMaxHealth());
        return data;
    }

    @Override public boolean canBreatheUnderwater()          { return true; }
    @Override public boolean isInWater() { return super.isInWater() || isInsideOfMaterial(Material.water); }
    @Override protected void fall(float distance)            {}
    @Override public boolean isNoDespawnRequired()           { return true; }
    @Override protected boolean canDespawn()                 { return false; }
    @Override public boolean shouldAnimalsFear(Entity e)     { return true; }
    @Override public boolean shouldFear()                    { return true; }
    @Override public EntityAgeable createChild(EntityAgeable a) { return null; }
    @Override public void onKillEntity(EntityLivingBase e) { super.onKillEntity(e); attackDecision = getRNG().nextBoolean(); }
    public boolean isBlinking() { return ticksExisted % 50 > 43; }
    @Override protected int getExperiencePoints(EntityPlayer p) { return isAncient() ? 30 : 15; }
    @Override public boolean attackEntityFrom(DamageSource src, float dmg) {
        if (src.getEntity() instanceof EntitySeaSerpent) return false;
        return super.attackEntityFrom(src, dmg);
    }

    @Override protected String getLivingSound()  { return "examplemod:sea_serpent_idle"; }
    @Override protected String getHurtSound()    { return "examplemod:sea_serpent_hurt"; }
    @Override protected String getDeathSound()   { return "examplemod:sea_serpent_die"; }
    @Override public void playLivingSound() {
        if (getAnimation() == NO_ANIMATION) setAnimation(ANIMATION_SPEAK);
        super.playLivingSound();
    }

    @Override public int getAnimationTick()       { return animationTick; }
    @Override public void setAnimationTick(int t) { animationTick = t; }
    @Override public Animation getAnimation()     { return currentAnimation; }
    @Override public void setAnimation(Animation a){ currentAnimation = a; }
    @Override public Animation[] getAnimations()  {
        return new Animation[]{ ANIMATION_BITE, ANIMATION_ROAR, ANIMATION_SPEAK };
    }

    public EnumSeaSerpent getEnum() {
        switch (getVariant()) {
            case 1:  return EnumSeaSerpent.BRONZE;
            case 2:  return EnumSeaSerpent.DEEPBLUE;
            case 3:  return EnumSeaSerpent.GREEN;
            case 4:  return EnumSeaSerpent.PURPLE;
            case 5:  return EnumSeaSerpent.RED;
            case 6:  return EnumSeaSerpent.TEAL;
            default: return EnumSeaSerpent.BLUE;
        }
    }

    enum SwimBehavior { CIRCLE, WANDER, ATTACK, JUMP, NONE }

    class AISwimWander extends EntityAIBase {
        astrotibs.villagenames.utility.BlockPos target;
        public AISwimWander() { setMutexBits(1); }
        @Override public boolean shouldExecute() {
            if ((swimBehavior != SwimBehavior.WANDER && swimBehavior != SwimBehavior.JUMP)
                    || getAttackTarget() != null || !isInWater()) return false;
            astrotibs.villagenames.utility.BlockPos gen = generateTarget();
            if (gen != null) { target = gen; orbitPos = null; return true; }
            return false;
        }
        @Override public boolean continueExecuting() { return false; }
        @Override public void startExecuting() {
            if (target == null) target = generateTarget();
            if (target == null) return;
            if (isWaterBlock(worldObj, target) || swimBehavior == SwimBehavior.JUMP) {
                setSwimTarget(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 0.25);
                if (getAttackTarget() == null)
                    getLookHelper().setLookPosition(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 180F, 20F);
            }
        }
        private astrotibs.villagenames.utility.BlockPos generateTarget() {
            if (swimBehavior == SwimBehavior.JUMP) {
                astrotibs.villagenames.utility.BlockPos p = getPositionRelativeToSeafloor(
                        EntitySeaSerpent.this, worldObj, posX, posZ, rand);
                return p.up(3 * (int) Math.ceil(getSeaSerpentScale()));
            }
            for (int i = 0; i < 5; i++) {
                astrotibs.villagenames.utility.BlockPos pos = getPositionRelativeToSeafloor(
                        EntitySeaSerpent.this, worldObj,
                        posX + rand.nextInt(30) - 15,
                        posZ + rand.nextInt(30) - 15, rand);
                if (isWaterBlock(worldObj, pos)) return pos;
            }
            return null;
        }
    }

    class AISwimCircle extends EntityAIBase {
        astrotibs.villagenames.utility.BlockPos target;
        public AISwimCircle() { setMutexBits(1); }
        @Override public boolean shouldExecute() {
            if (swimBehavior != SwimBehavior.CIRCLE || !isInWater() || isJumpingOutOfWater()) {
                if (swimBehavior == SwimBehavior.CIRCLE) swimBehavior = SwimBehavior.WANDER;
                return false;
            }
            astrotibs.villagenames.utility.BlockPos gen = generateTarget();
            if (gen != null) {
                orbitPos = gen;
                target   = getPositionInOrbit(EntitySeaSerpent.this, worldObj, orbitPos, rand);
                return true;
            }
            swimBehavior = SwimBehavior.WANDER;
            return false;
        }
        @Override public boolean continueExecuting() {
            return getAttackTarget() == null && swimBehavior == SwimBehavior.CIRCLE;
        }
        @Override public void updateTask() {
            if (getDistance(target.getX(), target.getY(), target.getZ()) < 5)
                target = getPositionInOrbit(EntitySeaSerpent.this, worldObj, orbitPos, rand);
            if (isWaterBlock(worldObj, target)) {
                setSwimTarget(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 0.25);
                if (getAttackTarget() == null)
                    getLookHelper().setLookPosition(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 180F, 20F);
            }
        }
        private astrotibs.villagenames.utility.BlockPos generateTarget() {
            for (int i = 0; i < 5; i++) {
                astrotibs.villagenames.utility.BlockPos pos = getPositionRelativeToSeafloor(
                        EntitySeaSerpent.this, worldObj,
                        posX + rand.nextInt(30) - 15,
                        posZ + rand.nextInt(30) - 15, rand);
                if (isWaterBlock(worldObj, pos)) return pos;
            }
            return null;
        }
    }

    class AISwimBite extends EntityAIBase {
        private static final int MAX_DIST = 1000;
        astrotibs.villagenames.utility.BlockPos target;
        boolean secondPhase = false;
        boolean isOver      = false;
        public AISwimBite() { setMutexBits(1); }
        public void resetTask() {
            target = null; secondPhase = false; isOver = false;
            isArcing = false; arcingYAdditive = 0;
        }
        @Override public boolean shouldExecute() {
            if (!attackDecision && getAttackTarget() != null
                    && getDistanceSqToEntity(getAttackTarget()) < 300) return false;
            if ((swimBehavior != SwimBehavior.ATTACK && swimBehavior != SwimBehavior.JUMP)
                    || getAttackTarget() == null || !isInWater()) return false;
            target = new astrotibs.villagenames.utility.BlockPos(getAttackTarget());
            orbitPos = null; secondPhase = false; isArcing = false;
            return true;
        }
        @Override public boolean continueExecuting() {
            if (isOver) return false;
            if (!attackDecision && getAttackTarget() != null
                    && getDistanceSqToEntity(getAttackTarget()) < 300) { resetTask(); return false; }
            if (secondPhase) {
                if (getAttackTarget() == null
                        || getDistanceSq(target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5) > MAX_DIST
                        || isOver) { swimBehavior = SwimBehavior.WANDER; resetTask(); return false; }
                return true;
            }
            return getAttackTarget() != null;
        }
        @Override public void updateTask() {
            EntityLivingBase t = getAttackTarget();
            if (swimBehavior == SwimBehavior.JUMP) {
                if (t != null && isInWater())
                    target = new astrotibs.villagenames.utility.BlockPos(t)
                            .up((int) Math.ceil(3 * getSeaSerpentScale()));
            } else {
                if (t == null || t.isDead) { secondPhase = true; }
                else {
                    double d0 = t.posX - posX, d1 = t.posZ - posZ;
                    arcingYAdditive = (secondPhase ? 1 : -1) * (float) Math.sqrt(d0*d0 + d1*d1);
                }
                if (!secondPhase) {
                    target = new astrotibs.villagenames.utility.BlockPos(t);
                    if (!attackDecision) {
                        if (getDistanceSq(target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5) > 10 * getSeaSerpentScale())
                            setBreathing(true);
                        else attackDecision = true;
                    } else {
                        if (getDistanceSq(target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5) < 30 * getSeaSerpentScale()
                                || isTouchingMob(t)) setAnimation(ANIMATION_BITE);
                        if (getDistanceSq(target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5) < 30 * getSeaSerpentScale()) {
                            target = null; secondPhase = true;
                        }
                    }
                }
                if (secondPhase && t != null) {
                    if (getDistanceSqToEntity(t) > MAX_DIST
                            || (target != null && getDistanceSq(target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5) < 5))
                    { resetTask(); isOver = true; }
                    else target = getPositionPreyArc(EntitySeaSerpent.this,
                            new astrotibs.villagenames.utility.BlockPos(t), worldObj);
                }
            }
            if (target != null && (isWaterBlock(worldObj, target) || swimBehavior == SwimBehavior.JUMP)) {
                setSwimTarget(target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5, 0.5);
                if (getAttackTarget() == null)
                    getLookHelper().setLookPosition(target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5, 180F, 20F);
            }
        }
    }
}
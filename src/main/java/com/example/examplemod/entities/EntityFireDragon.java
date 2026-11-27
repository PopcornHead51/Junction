package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

public class EntityFireDragon extends EntityDragonBase {

    public static final float[] GROWTH_STAGE_1 = {1F,    3F};
    public static final float[] GROWTH_STAGE_2 = {3F,    7F};
    public static final float[] GROWTH_STAGE_3 = {7F,    12.5F};
    public static final float[] GROWTH_STAGE_4 = {12.5F, 20F};
    public static final float[] GROWTH_STAGE_5 = {20F,   30F};

    public EntityFireDragon(World world) {
        super(world, DragonType.FIRE, 1, 7, 0.5*750, 750, 0.15F, 0.4F);
        this.isImmuneToFire = true;

        ANIMATION_SPEAK      = Animation.create(20);
        ANIMATION_BITE       = Animation.create(35);
        ANIMATION_SHAKEPREY  = Animation.create(65);
        ANIMATION_TAILWHACK  = Animation.create(40);
        ANIMATION_FIRECHARGE = Animation.create(30);
        ANIMATION_WINGBLAST  = Animation.create(50);
        ANIMATION_ROAR       = Animation.create(40);
        ANIMATION_EPIC_ROAR  = Animation.create(60);

        this.growth_stages = new float[][]{
                GROWTH_STAGE_1, GROWTH_STAGE_2, GROWTH_STAGE_3, GROWTH_STAGE_4, GROWTH_STAGE_5
        };
        this.setSize(0.78F, 1.2F);
        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        super.initEntityAI();
        tasks.addTask(0, new EntityAISwimming(this));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Variant
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public String getVariantName(int variant) {
        switch (variant) {
            default: return "red_";
            case 1:  return "green_";
            case 2:  return "bronze_";
            case 3:  return "gray_";
        }
    }

    /**
     * Returns the correct scale item for this dragon's colour variant.
     * Mirrors I&F EntityFireDragon.getVariantScale().
     */
    @Override
    protected net.minecraft.item.Item getVariantScale(int variant) {
        switch (variant) {
            default: return ExampleMod.firedragonScales;        // red
            case 1:  return ExampleMod.firedragonScalesGreen;
            case 2:  return ExampleMod.firedragonScalesBronze;
            case 3:  return ExampleMod.firedragonScalesGray;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Spawn
    // ─────────────────────────────────────────────────────────────────────

    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        setGender(getRNG().nextBoolean());
        int age = getRNG().nextInt(80) + 1;
        growDragon(age);
        setVariant(new Random().nextInt(4));
        setSleeping(false);
        updateAttributes();
        heal((float)((maximumHealth - minimumHealth) / 125.0 * age + minimumHealth));
        usingGroundAttack = true;
        setHunger(50);
        return data;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Core behavior — F&A pattern: all in onLivingUpdate
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        // ── Fire breath particles — exact TF Hydra addMouthParticles() pattern ──
        // Called on BOTH sides (no isRemote guard), just like Hydra.
        // worldObj.spawnParticle is a client-only call in 1.7.10 — silent on server.
        // State checked via isBreathingFire() which reads DW_FLAGS1 (DataWatcher-synced).
        // dragonAttackState is NOT used here because it is server-only.
        addMouthParticles();

        if (worldObj.isRemote) return;
        if (isModelDead()) return;

        EntityLivingBase target = (EntityLivingBase) getEntityToAttack();

        // DEBUG: log targeting every 40 ticks
        if (ticksExisted % 40 == 0) {
        }

        // Clear dead / creative targets
        if (target != null && (!target.isEntityAlive() || target.isDead
                || (target instanceof EntityPlayer && ((EntityPlayer)target).capabilities.isCreativeMode))) {
            this.entityToAttack = null;
            target = null;
        }

        // Always advance attack state timer
        if (dragonAttackState != ATTACK_IDLE) {
            dragonAttackTicks++;
        }

        if (target != null) {
            getLookHelper().setLookPositionWithEntity(target, 30F, 30F);
            double dist    = getDistanceToEntity(target);
            boolean inMeleeRange  = getAttackBounds().intersectsWith(target.boundingBox);
            boolean inBreathRange = dist < 20 && dist > 1;

            switch (dragonAttackState) {

                case ATTACK_IDLE:
                    // Melee attacks — Cyclops pattern:
                    // attackEntityAsMob sets ANIMATION_BITE; damage fires at tick 12
                    if (inMeleeRange && getAnimation() == IAnimatedEntity.NO_ANIMATION
                            && rand.nextInt(15) == 0) {
                        attackEntityAsMob(target);
                    }
                    if (getAnimation() == ANIMATION_BITE && getAnimationTick() == 12) {
                        getLookHelper().setLookPositionWithEntity(target, 30F, 30F);
                        boolean hit = target.attackEntityFrom(
                                DamageSource.causeMobDamage(this),
                                (float) getEntityAttribute(SharedMonsterAttributes.attackDamage)
                                        .getAttributeValue());
                        if (hit) {
                            net.minecraft.enchantment.EnchantmentHelper.func_151384_a(this, target);
                            target.motionY += 0.2D;
                        }
                    }
                    if (inMeleeRange && rand.nextInt(25) == 0) performTailWhip(target);
                    if (inMeleeRange && target.width < width * 0.5F
                            && riddenByEntity == null && getDragonStage() > 1
                            && !(target instanceof EntityDragonBase)
                            && rand.nextInt(20) == 0) {
                        setAnimation(ANIMATION_SHAKEPREY);
                        target.mountEntity(this);
                    }
                    // Fire breath: preferred ranged attack within breath range
                    if (!inMeleeRange && inBreathRange && rand.nextInt(8) == 0) {
                        dragonAttackState = ATTACK_FLAME_START;
                        dragonAttackTicks = 0;
                    }
                    // Fireball: only at meaningful range where charge can actually fly
                    // Never use charges when target is closer than 12 blocks — use breath/melee instead
                    else if (dist > 12 && dist < 40 && rand.nextInt(20) == 0) {
                        // Only fire if we have a clear line-of-sight to the target
                        if (canPositionBeSeen(target.posX, target.posY + target.height * 0.5, target.posZ)) {
                            dragonAttackState = ATTACK_CHARGE_START;
                            dragonAttackTicks = 0;
                            setAnimation(ANIMATION_FIRECHARGE);
                        } else {
                            // No LOS — close the gap instead
                            getNavigator().tryMoveToEntityLiving(target, 1.0D);
                        }
                    }
                    // Gap-closing: target is far and out of breath range
                    else if (!inMeleeRange && !inBreathRange && dist < 64 && ticksExisted % 10 == 0) {
                        getNavigator().tryMoveToEntityLiving(target, 1.0D);
                    }
                    break;

                case ATTACK_FLAME_START:
                    // Start isBreathingFire at tick 1 so wind-up particles spawn immediately.
                    // (Previously set at tick 30 transition — particles missed entire wind-up.)
                    if (dragonAttackTicks == 1) {
                        setBreathingFire(true);
                        worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 3F, 1.2F);
                    }
                    if (dragonAttackTicks >= 30) {
                        dragonAttackState = ATTACK_FLAME_BREATH;
                        dragonAttackTicks = 0;
                    }
                    break;

                case ATTACK_FLAME_BREATH:
                    // 80-tick active breath — TF Hydra STATE_FLAME_BREATHING pattern
                    if (dragonAttackTicks == 1) {
                        setAnimation(ANIMATION_FIRECHARGE);
                    }
                    if (dragonAttackTicks % 5 == 0) {
                        worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 4F, 1F);
                    }
                    rotationYaw = renderYawOffset;
                    // Spawn breath projectiles every 2 ticks.
                    // Speed 0.7 * 14 ticks ≈ 10 blocks — matches the particle stream range.
                    // Two projectiles per spawn staggered by half a body-width give
                    // solid coverage without needing one per tick.
                    if (dragonAttackTicks % 2 == 0) {
                        net.minecraft.util.Vec3 head = getHeadPosition();
                        net.minecraft.util.Vec3 look = getLookVec();
                        float dmg = (float) getEntityAttribute(
                                net.minecraft.entity.SharedMonsterAttributes.attackDamage)
                                .getAttributeValue() * 0.5F;
                        EntityDragonBreath breath = new EntityDragonBreath(
                                worldObj, this,
                                head.xCoord, head.yCoord, head.zCoord,
                                look.xCoord * 0.7, look.yCoord * 0.7, look.zCoord * 0.7,
                                EntityDragonBreath.TYPE_FIRE, dmg);
                        worldObj.spawnEntityInWorld(breath);
                    }
                    if (dragonAttackTicks >= 80 || !target.isEntityAlive()) {
                        dragonAttackState = ATTACK_FLAME_END;
                        dragonAttackTicks = 0;
                        setBreathingFire(false);
                    }
                    break;

                case ATTACK_FLAME_END:
                    // 20-tick wind-down
                    if (dragonAttackTicks >= 20) {
                        dragonAttackState = ATTACK_COOLDOWN;
                        dragonAttackTicks = 0;
                        randomizeAttacks();
                    }
                    break;

                case ATTACK_CHARGE_START:
                    // 20-tick fireball wind-up (Hydra MORTAR_BEGINNING)
                    if (dragonAttackTicks >= 20) {
                        dragonAttackState = ATTACK_CHARGE_FIRE;
                        dragonAttackTicks = 0;
                    }
                    break;

                case ATTACK_CHARGE_FIRE:
                    // Only launch if target is in LOS and still outside melee range.
                    // If blocked or too close, close the gap or fall back to breath.
                    if (!canPositionBeSeen(target.posX, target.posY + target.height * 0.5, target.posZ)
                            || dist <= 12) {
                        // Can't see target or too close — pursue and switch to breath/melee
                        getNavigator().tryMoveToEntityLiving(target, 1.0D);
                        dragonAttackState = ATTACK_IDLE;
                        dragonAttackTicks = 0;
                        setBreathingFire(false);
                    } else {
                        Vec3 head = getHeadPosition();
                        double dx = target.posX - head.xCoord + rand.nextGaussian()*0.0075;
                        double dy = (target.posY + target.height*0.5) - head.yCoord + rand.nextGaussian()*0.0075;
                        double dz = target.posZ - head.zCoord + rand.nextGaussian()*0.0075;
                        worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 4F, 0.8F);
                        EntityDragonFireCharge fb = new EntityDragonFireCharge(worldObj, this, dx, dy, dz);
                        fb.setPosition(head.xCoord, head.yCoord, head.zCoord);
                        worldObj.spawnEntityInWorld(fb);
                        dragonAttackState = ATTACK_COOLDOWN;
                        dragonAttackTicks = 0;
                    }
                    break;

                case ATTACK_COOLDOWN:
                    // No cooldown — return to idle immediately so the next attack
                    // can begin as soon as a target is in range.
                    dragonAttackState = ATTACK_IDLE;
                    dragonAttackTicks = 0;
                    break;
            }

            // Wing blast knockback at tick 30
            if (getAnimation() == ANIMATION_WINGBLAST && getAnimationTick() == 30) {
                @SuppressWarnings("unchecked")
                java.util.List<EntityLivingBase> nearby = worldObj.getEntitiesWithinAABB(
                        EntityLivingBase.class, boundingBox.expand(5, 3, 5));
                for (EntityLivingBase e : nearby) {
                    if (e == this || isOwner(e)) continue;
                    e.attackEntityFrom(DamageSource.causeMobDamage(this),
                            (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
                    double dx = e.posX - posX, dz = e.posZ - posZ;
                    double d = MathHelper.sqrt_double(dx*dx + dz*dz);
                    if (d > 0) { e.motionX += dx/d*3; e.motionY += 0.5; e.motionZ += dz/d*3; }
                }
            }

        } else {
            // No target — reset attack state machine
            if (dragonAttackState != ATTACK_IDLE) {
                setBreathingFire(false);
                dragonAttackState = ATTACK_IDLE;
                dragonAttackTicks = 0;
            }
        }
    }


    // ─────────────────────────────────────────────────────────────────────
    // F&A Tyrannosaurus-style attackEntityAsMob — bounds + animation tick
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (isTackling() || isModelDead()) return false;
        if (!getAttackBounds().intersectsWith(entity.boundingBox)) return false;

        if (getAnimation() == IAnimatedEntity.NO_ANIMATION) {
            setAnimation(ANIMATION_BITE);
            return false;
        }
        if (getAnimation() == ANIMATION_BITE && getAnimationTick() == 12) {
            IAttributeInstance atk = getEntityAttribute(SharedMonsterAttributes.attackDamage);
            boolean hit = entity.attackEntityFrom(DamageSource.causeMobDamage(this), (float) atk.getAttributeValue());
            if (hit) {
                net.minecraft.enchantment.EnchantmentHelper.func_151384_a(this, entity);
            }
            return hit;
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Fire behaviors
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void tryScorchTarget() {
        EntityLivingBase target = (EntityLivingBase) getEntityToAttack();
        if (target == null) return;
        if (isBreathingFire()) {
            if (isActuallyBreathingFire()) {
                rotationYaw = renderYawOffset;
                if (ticksExisted % 5 == 0)
                    worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 4F, 1F);
            }
        } else {
            setBreathingFire(true);
        }
    }

    private void shootFireAtMob(EntityLivingBase target) {
        boolean useCharge = getRNG().nextInt(5) == 0;
        if (useCharge) {
            if (getAnimation() != ANIMATION_FIRECHARGE) {
                setAnimation(ANIMATION_FIRECHARGE);
            } else if (getAnimationTick() == 20) {
                Vec3 head = getHeadPosition();
                double dx = target.posX - head.xCoord + rand.nextGaussian()*0.0075;
                double dy = target.posY - head.yCoord + rand.nextGaussian()*0.0075;
                double dz = target.posZ - head.zCoord + rand.nextGaussian()*0.0075;
                worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 4F, 1F);
                spawnFireball(head.xCoord, head.yCoord, head.zCoord, dx, dy, dz);
                randomizeAttacks();
            }
        } else {
            if (isBreathingFire()) {
                if (isActuallyBreathingFire()) {
                    rotationYaw = renderYawOffset;
                    if (ticksExisted % 5 == 0)
                        worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 4F, 1F);
                    if (target.isDead) { setBreathingFire(false); randomizeAttacks(); }
                }
            } else {
                setBreathingFire(true);
            }
        }
        faceEntity(target, 360F, 360F);
    }

    private void spawnFireball(double x, double y, double z, double dx, double dy, double dz) {
        EntityDragonFireCharge fb = new EntityDragonFireCharge(worldObj, this, dx, dy, dz);
        fb.setPosition(x, y, z);
        if (!worldObj.isRemote) worldObj.spawnEntityInWorld(fb);
    }

    @Override
    public void riderShootFire(Entity controller) {
        if (getRNG().nextInt(5) == 0 && !isChild()) {
            if (getAnimation() != ANIMATION_FIRECHARGE) {
                setAnimation(ANIMATION_FIRECHARGE);
            } else if (getAnimationTick() == 20) {
                Vec3 head = getHeadPosition();
                Vec3 look  = controller.getLookVec();
                worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 4F, 1F);
                spawnFireball(head.xCoord, head.yCoord, head.zCoord,
                        look.xCoord + rand.nextGaussian()*0.0075,
                        look.yCoord + rand.nextGaussian()*0.0075,
                        look.zCoord + rand.nextGaussian()*0.0075);
            }
        } else {
            if (isBreathingFire() && isActuallyBreathingFire()) {
                rotationYaw = renderYawOffset;
                if (ticksExisted % 5 == 0)
                    worldObj.playSoundAtEntity(this, "examplemod:firedragon_breathe", 4F, 1F);
                Vec3 eyePos = Vec3.createVectorHelper(controller.posX, controller.posY + controller.getEyeHeight(), controller.posZ);
                Vec3 look   = controller.getLookVec();
                double dist = 10 * getDragonStage();
                Vec3 dest   = eyePos.addVector(look.xCoord*dist, look.yCoord*dist, look.zCoord*dist);
                net.minecraft.util.MovingObjectPosition mop = worldObj.rayTraceBlocks(eyePos, dest);
            } else {
                setBreathingFire(true);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    /**
     * Returns the mouth/head position for fire breath and fire charge origin.
     *
     * Mirrors I&F addMouthParticles() but uses a fixed neck-length factor
     * rather than renderSize-scaled offset (which overshoots on large dragons).
     * The forward offset is half the body width, which puts the origin at the
     * front edge of the hitbox — consistent with all sizes.
     */
    @Override
    public net.minecraft.util.Vec3 getHeadPosition() {

        return net.minecraft.util.Vec3.createVectorHelper(this.headPart.posX, this.headPart.posY, this.headPart.posZ);
    }


    // Fire breath particles — TF Hydra addMouthParticles() exact port
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Spawns fire breath particles from the dragon's mouth.
     * Direct port of HydraHeadContainer.addMouthParticles().
     *
     * Called on BOTH sides every tick with no isRemote guard — same as Hydra.
     * worldObj.spawnParticle() is a no-op on the server in 1.7.10, so particles
     * only appear on the client. State is read from isBreathingFire() which
     * is synced via DW_FLAGS1 DataWatcher, so the client sees the correct state.
     */
    protected void addMouthParticles() {
        if (!worldObj.isRemote) return;
        // Spawn directly at head position — no fixed offset that breaks at angles
        Vec3 head = getHeadPosition();
        double px = head.xCoord;
        double py = head.yCoord;
        double pz = head.zCoord;

        // Wind-up embers
        if (isBreathingFire() && !isActuallyBreathingFire()) {
            for (int i = 0; i < 3; i++) {
                worldObj.spawnParticle("flame",
                        px + rand.nextDouble() - 0.5,
                        py + rand.nextDouble() ,
                        pz + rand.nextDouble() - 0.5,
                        0, 0, 0);
            }
            worldObj.spawnParticle("smoke",
                    px + rand.nextDouble() - 0.5,
                    py + rand.nextDouble() ,
                    pz + rand.nextDouble() - 0.5,
                    0, 0, 0);
        }

        // Full breath stream — aim along look vector like ice dragon
        if (isActuallyBreathingFire()) {
            Vec3 look = getLookVec();
            for (int i = 0; i < 8; i++) {
                double spread   = 5 + rand.nextDouble() * 2.5;
                double velocity = 1.0 + rand.nextDouble();
                double dx = look.xCoord + rand.nextGaussian() * 0.007499999832361937D * spread;
                double dy = look.yCoord + rand.nextGaussian() * 0.007499999832361937D * spread;
                double dz = look.zCoord + rand.nextGaussian() * 0.007499999832361937D * spread;
                dx *= velocity; dy *= velocity; dz *= velocity;
                worldObj.spawnParticle("flame", px, py, pz, dx, dy, dz);
                if (i % 2 == 0) {
                    worldObj.spawnParticle("largesmoke", px, py, pz,
                            dx * 0.3, dy * 0.3, dz * 0.3);
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Loot drops — called from EntityDragonBase.interact() during death sequence
    // ─────────────────────────────────────────────────────────────────────

    /**
     * The skull dropped on the last right-click of the corpse.
     * Stores stage and age in NBT so EntityDragonSkull renders correctly.
     * Mirrors I&F EntityDragonBase.getSkull() / EntityFireDragon.getSkull().
     */
    /**
     * Mirrors I&F EntityFireDragon.getSkull() — returns the skull item.
     * Stage and DragonAge NBT is written by EntityDragonBase.interact() on the copy.
     * DragonType NBT uses 0=fire (matching ItemDragonSkull metadata).
     */
    /**
     * Mirrors I&F EntityDragonBase interact() skull drop.
     * NBT must contain Stage and DragonAge so ItemDragonSkull.onItemUse()
     * can correctly size and texture the placed EntityDragonSkull.
     */
    @Override
    protected ItemStack getSkull() {
        if (ExampleMod.itemFireDragonSkull == null) return null;
        ItemStack skull = new ItemStack(ExampleMod.itemFireDragonSkull, 1);
        net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
        tag.setInteger("Stage",     getDragonStage());
        tag.setInteger("DragonAge", getAgeInDays());
        skull.setTagCompound(tag);
        return skull;
    }

    /**
     * Called each time a player right-clicks the corpse.
     * Returns scales or bones, weighted by dragon stage.
     * Mirrors I&F getItemFromLootTable() which uses loot tables (unavailable in 1.7.10).
     */
    @Override
    protected ItemStack getRandomDrop() {
        int stage = getDragonStage();
        int count = 1 + rand.nextInt(stage); // more drops from larger dragons
        // 60% correct-variant scales, 40% bones
        if (rand.nextInt(10) < 6) {
            this.worldObj.playSoundAtEntity(this, "random.pop", 0.2F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            return new ItemStack(getVariantScale(getVariant()), count);
        } else {
            this.worldObj.playSoundAtEntity(this,"mob.skeleton.say",0.2F,(float)(Math.random() *2));
            return new ItemStack(ExampleMod.dragonBone, count);
        }
    }

    /**
     * Blood dropped when player first interacts with corpse (via interact() in EntityDragonBase).
     * Mirrors I&F getBloodItem() returning IafItemRegistry.fire_dragon_blood.
     */
    @Override
    protected net.minecraft.item.Item getBloodItem() {
        return ExampleMod.firedragonBlood;
    }

    /**
     * Heart dropped at the midpoint of the death-stage sequence.
     * Mirrors I&F getHeartItem() returning IafItemRegistry.fire_dragon_heart.
     */
    @Override
    protected net.minecraft.item.Item getHeartItem() {
        return ExampleMod.firedragonHeart;
    }

    /**
     * Egg variant for female adults (stages > 3).
     * Mirrors I&F getVariantEgg() — for now all fire dragons drop the same egg.
     * Wire up to an ItemFireDragonEgg when that is implemented.
     */
//    @Override
//    protected net.minecraft.item.Item getVariantEgg(int variant) {
//        // Mirrors I&F EntityFireDragon.getVariantEgg() — one item per colour
//        switch (variant) {
//            default: return ExampleMod.itemFireDragonEgg;        // dragonegg_red
//            case 1:  return ExampleMod.itemFireDragonEggGreen;
//            case 2:  return ExampleMod.itemFireDragonEggBronze;
//            case 3:  return ExampleMod.itemFireDragonEggGray;
//        }
//    }


    // ─────────────────────────────────────────────────────────────────────
    // Sounds
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public String getRoarSound() {
        return isAdult() ? "examplemod:firedragon_adult_roar"
                : isTeen() ? "examplemod:firedragon_teen_roar"
                : "examplemod:firedragon_child_roar";
    }

    // ── Age-based sounds — exact I&F EntityFireDragon.getAmbientSound() pattern ──

    @Override
    protected String getLivingSound() {
        if (isModelDead()) return null; // no idle sounds from a corpse
        return isAdult() ? "examplemod:firedragon_adult_idle"
                : isTeen() ? "examplemod:firedragon_teen_idle"
                : "examplemod:firedragon_child_idle";
    }

    @Override
    protected String getHurtSound() {
        return isAdult() ? "examplemod:firedragon_adult_hurt"
                : isTeen() ? "examplemod:firedragon_teen_hurt"
                : "examplemod:firedragon_child_hurt";
    }

    @Override
    protected String getDeathSound() {
        return isAdult() ? "examplemod:firedragon_adult_death"
                : isTeen() ? "examplemod:firedragon_teen_death"
                : "examplemod:firedragon_child_death";
    }

    // ─────────────────────────────────────────────────────────────────────
    // Drops / particles
    // ─────────────────────────────────────────────────────────────────────

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {}

    // ─────────────────────────────────────────────────────────────────────
    // Animations
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{
                IAnimatedEntity.NO_ANIMATION, ANIMATION_EAT, ANIMATION_SPEAK,
                ANIMATION_BITE, ANIMATION_SHAKEPREY, ANIMATION_TAILWHACK,
                ANIMATION_FIRECHARGE, ANIMATION_WINGBLAST, ANIMATION_ROAR, ANIMATION_EPIC_ROAR
        };
    }
    /**
     * When hit at close range: randomly flee to breath distance,
     * start fire breath, or continue meleeing.
     * Never launch a charge at close range.
     */
    @Override
    protected void onHitCloseRange(net.minecraft.entity.EntityLivingBase attacker) {
        if (dragonAttackState != ATTACK_IDLE) return; // mid-animation — don't interrupt
        int roll = rand.nextInt(3);
        if (roll == 0) {
            // Flee to breath range — navigate away then switch to breath
            double fleeX = posX + (posX - attacker.posX) * 4;
            double fleeZ = posZ + (posZ - attacker.posZ) * 4;
            int fleeY = worldObj.getTopSolidOrLiquidBlock(
                    net.minecraft.util.MathHelper.floor_double(fleeX),
                    net.minecraft.util.MathHelper.floor_double(fleeZ));
            getNavigator().tryMoveToXYZ(fleeX, fleeY, fleeZ, 1.5D);
        } else if (roll == 1) {
            // Immediate breath attack
            dragonAttackState = ATTACK_FLAME_START;
            dragonAttackTicks = 0;
        }
        // roll == 2: keep meleeing (no action)
    }

}
package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * 1.7.10 port of I&F EntityLightningDragon.
 *
 * Key lightning dragon features:
 *  - DragonType.LIGHTNING (dragonType index 2)
 *  - Immune to lightning damage (heals instead!)
 *  - Lightning breath: fires EntityDragonLightningCharge; when breathing at range,
 *    traces a beam and spawns EntityLightningBolt along it each tick
 *  - stimulateLightning: 1.7.10 equivalent of I&F stimulateFire for lightning
 *    — server side: spawn lightning bolt, destroy blocks, damage entities
 *    — client side: spawn 'witchMagic' + 'reddust' particles
 *  - Variants: electric, amethyst, copper, black
 *  - Can swim (EntityAISwimming)
 *  - isBreedingItem: lightning stew (ItemLightningStew)
 */
public class EntityLightningDragon extends EntityDragonBase
        implements cpw.mods.fml.common.registry.IEntityAdditionalSpawnData {

    // DataWatcher IDs for syncing lightning target to client

    // Client-side lightning target coords — populated via IEntityAdditionalSpawnData
    // NOT stored in DataWatcher to avoid ID conflicts with other mods
    private float _clientTargetX, _clientTargetY, _clientTargetZ;

    // No custom DataWatcher IDs — hasTarget stored in FLAGS1 bit 8, coords in client fields

    public EntityLightningDragon(World world) {
        super(world, DragonType.LIGHTNING, 2, 7, 0.5*750, 750, 0.15F, 0.4F);

        ANIMATION_SPEAK      = Animation.create(20);
        ANIMATION_BITE       = Animation.create(35);
        ANIMATION_SHAKEPREY  = Animation.create(65);
        ANIMATION_TAILWHACK  = Animation.create(40);
        ANIMATION_FIRECHARGE = Animation.create(30);
        ANIMATION_WINGBLAST  = Animation.create(50);
        ANIMATION_ROAR       = Animation.create(40);
        ANIMATION_EPIC_ROAR  = Animation.create(60);

        this.growth_stages = new float[][]{
                {1F,3F},{3F,7F},{7F,12.5F},{12.5F,20F},{20F,30F}
        };
        setSize(0.78F, 1.2F);
        updateAttributes();
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        // No new DataWatcher IDs — hasTarget in FLAGS1 bit 8, coords in client fields
    }

    @Override
    protected void initEntityAI() {
        super.initEntityAI();
        tasks.addTask(0, new EntityAISwimming(this));
    }

    // ── DataWatcher getters/setters ───────────────────────────────────────────
    public void setHasLightningTarget(boolean val) {
        int p = dataWatcher.getWatchableObjectInt(DW_FLAGS1);
        dataWatcher.updateObject(DW_FLAGS1,
                val ? (p | FLAG_LIGHTNING_TARGET) : (p & ~FLAG_LIGHTNING_TARGET));
    }
    public boolean hasLightningTarget() {
        return (dataWatcher.getWatchableObjectInt(DW_FLAGS1) & FLAG_LIGHTNING_TARGET) != 0;
    }
    public void setLightningTargetVec(float x, float y, float z) {
        _clientTargetX = x; _clientTargetY = y; _clientTargetZ = z;
        // Store target entity ID in DW_COMMAND for client-side lookup
        // (repurposed when breathing; restored to 0 when not breathing)
        if (!worldObj.isRemote && getEntityToAttack() != null) {
            dataWatcher.updateObject(DW_COMMAND, getEntityToAttack().getEntityId());
        }
    }
    public float getLightningTargetX() { return _clientTargetX; }
    public float getLightningTargetY() { return _clientTargetY; }
    public float getLightningTargetZ() { return _clientTargetZ; }

    // ── Variant ───────────────────────────────────────────────────────────────
    @Override public String getVariantName(int variant) {
        switch (variant) {
            default: return "electric_";
            case 1:  return "amethyst_";
            case 2:  return "copper_";
            case 3:  return "black_";
        }
    }
    @Override protected net.minecraft.item.Item getVariantScale(int variant) {
        switch (variant) {
            default: return ExampleMod.lightningdragonScales;
            case 1:  return ExampleMod.lightningdragonScalesAmethyst;
            case 2:  return ExampleMod.lightningdragonScalesCopper;
            case 3:  return ExampleMod.lightningdragonScalesBlack;
        }
    }
//    @Override protected net.minecraft.item.Item getVariantEgg(int variant) {
//        switch (variant) {
//            default: return ExampleMod.itemLightningDragonEgg;
//            case 1:  return ExampleMod.itemLightningDragonEggAmethyst;
//            case 2:  return ExampleMod.itemLightningDragonEggCopper;
//            case 3:  return ExampleMod.itemLightningDragonEggBlack;
//        }
//    }

    // ── Lightning immunity — heals instead of taking damage ──────────────────
    @Override
    public boolean attackEntityFrom(DamageSource dmg, float amount) {
        // Heal from magic/lightning damage (no separate lightningBolt DamageSource in 1.7.10)
        if (dmg == DamageSource.magic || "lightningBolt".equals(dmg.getDamageType())) {
            heal(amount);
            return false;
        }
        return super.attackEntityFrom(dmg, amount);
    }

    // ── Spawn ─────────────────────────────────────────────────────────────────
    @Override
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

    // ── Main update ───────────────────────────────────────────────────────────
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!isBreathingFire()) {
            setHasLightningTarget(false);
            dataWatcher.updateObject(DW_COMMAND, 0);
        }
        // Client: update target coords each tick from synced entity ID
        if (worldObj.isRemote && hasLightningTarget()) {
            int targetId = dataWatcher.getWatchableObjectInt(DW_COMMAND);
            if (targetId != 0) {
                net.minecraft.entity.Entity t = worldObj.getEntityByID(targetId);
                if (t != null) {
                    _clientTargetX = (float)(t.posX);
                    _clientTargetY = (float)(t.posY + t.height * 0.5);
                    _clientTargetZ = (float)(t.posZ);
                }
            }
        }

        if (worldObj.isRemote || isModelDead()) return;

        EntityLivingBase target = (EntityLivingBase) getEntityToAttack();
        if (target != null && (!target.isEntityAlive() || target.isDead
                || (target instanceof net.minecraft.entity.player.EntityPlayer
                && ((net.minecraft.entity.player.EntityPlayer)target).capabilities.isCreativeMode))) {
            entityToAttack = null; target = null;
        }

        if (target != null) {
            getLookHelper().setLookPositionWithEntity(target, 30F, 30F);
            double dist = getDistanceToEntity(target);

            // I&F exact: melee bounding-box intersection check
            float meleeGrow = 2.5F + getRenderSize() * 0.33F;
            boolean inMeleeRange = boundingBox.expand(meleeGrow, meleeGrow, meleeGrow)
                    .intersectsWith(target.boundingBox);
            // Cyclops pattern: attackEntityAsMob starts animation; damage fires at tick 12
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
                if (hit) net.minecraft.enchantment.EnchantmentHelper.func_151384_a(this, target);
            }

            // Always available: use lightning breath/charge,
            // but only every 60 ticks (3 sec) to avoid constant use.
            if (ticksExisted % 60 == 0 || isBreathingFire()) {
                shootLightningAtMob(target);
            }

            // Navigation: close the gap when far away
            if (dist > 20 && ticksExisted % 10 == 0) {
                getNavigator().tryMoveToEntityLiving(target, 1.0D);
            }

            // Wing blast
            if (getAnimation() == ANIMATION_WINGBLAST && getAnimationTick() == 30) {
                @SuppressWarnings("unchecked")
                java.util.List<EntityLivingBase> nearby = worldObj.getEntitiesWithinAABB(
                        EntityLivingBase.class, boundingBox.expand(5, 3, 5));
                for (EntityLivingBase e : nearby) {
                    if (e == this || isOwner(e)) continue;
                    e.attackEntityFrom(DamageSource.causeMobDamage(this),
                            (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
                    double ddx = e.posX - posX, ddz = e.posZ - posZ;
                    double d = MathHelper.sqrt_double(ddx*ddx + ddz*ddz);
                    if (d > 0) { e.motionX += ddx/d*3; e.motionY += 0.5; e.motionZ += ddz/d*3; }
                }
            }
        } else {
            setBreathingFire(false);
            setHasLightningTarget(false);
        }
    }

    /**
     * Lightning breath impact — server side.
     * Traces from head toward burnX/Y/Z; at each step along the beam:
     *  - If LOS clear: set lightning target for client beam rendering
     *  - If blocked: destroy the blocking block first
     * When fireTicks reaches 40, spawn lightning bolt at target.
     * Mirrors I&F EntityLightningDragon.stimulateFire().
     */


    @Override
    public void riderShootFire(Entity controller) {
        if (getRNG().nextInt(5) == 0 && !isChild()) {
            if (getAnimation() != ANIMATION_FIRECHARGE) {
                setAnimation(ANIMATION_FIRECHARGE);
            } else if (getAnimationTick() == 20) {
                Vec3 head = getHeadPosition();
                Vec3 look = controller.getLookVec();
                worldObj.playSoundAtEntity(this, "examplemod:lightningdragon_breath_crackle", 4F, 1F);
                EntityDragonLightningCharge charge = new EntityDragonLightningCharge(
                        worldObj, this,
                        look.xCoord + rand.nextGaussian()*0.0075,
                        look.yCoord + rand.nextGaussian()*0.0075,
                        look.zCoord + rand.nextGaussian()*0.0075);
                charge.setPosition(head.xCoord, head.yCoord, head.zCoord);
                if (!worldObj.isRemote) worldObj.spawnEntityInWorld(charge);
            }
        } else {
            if (isBreathingFire() && isActuallyBreathingFire()) {
                rotationYaw = renderYawOffset;
                if (ticksExisted % 7 == 0)
                    worldObj.playSoundAtEntity(this, "examplemod:lightningdragon_breath", 4F, 1F);
                net.minecraft.util.MovingObjectPosition mop =
                        worldObj.rayTraceBlocks(
                                getHeadPosition(),
                                getHeadPosition().addVector(
                                        controller.getLookVec().xCoord * 10 * getDragonStage(),
                                        controller.getLookVec().yCoord * 10 * getDragonStage(),
                                        controller.getLookVec().zCoord * 10 * getDragonStage()));
                if (mop != null) stimulateLightning(mop.blockX, mop.blockY, mop.blockZ);
            } else {
                setBreathingFire(true);
            }
        }
    }

    @Override
    protected void onHitCloseRange(EntityLivingBase attacker) {
        if (dragonAttackState != ATTACK_IDLE) return;
        int roll = rand.nextInt(3);
        if (roll == 0) {
            double fleeX = posX + (posX - attacker.posX) * 4;
            double fleeZ = posZ + (posZ - attacker.posZ) * 4;
            int fleeY = worldObj.getTopSolidOrLiquidBlock(
                    MathHelper.floor_double(fleeX), MathHelper.floor_double(fleeZ));
            getNavigator().tryMoveToXYZ(fleeX, fleeY, fleeZ, 1.5D);
        } else if (roll == 1) {
            dragonAttackState = ATTACK_FLAME_START;
            dragonAttackTicks = 0;
        }
    }

    // ── Melee ─────────────────────────────────────────────────────────────────
    // attackEntityAsMob is handled by EntityDragonBase (just sets ANIMATION_BITE)

    // ── Drops ─────────────────────────────────────────────────────────────────
    @Override protected ItemStack getSkull() {
        if (ExampleMod.itemLightningDragonSkull == null) return null;
        ItemStack skull = new ItemStack(ExampleMod.itemLightningDragonSkull, 1);
        net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
        tag.setInteger("Stage",     getDragonStage());
        tag.setInteger("DragonAge", getAgeInDays());
        skull.setTagCompound(tag);
        return skull;
    }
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
    @Override protected net.minecraft.item.Item getBloodItem() { return ExampleMod.lightningdragonBlood; }
    @Override protected net.minecraft.item.Item getHeartItem() { return ExampleMod.lightningdragonHeart; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {}

    // ── Sounds ────────────────────────────────────────────────────────────────
    @Override public String getRoarSound() {
        return isAdult() ? "examplemod:lightningdragon_adult_roar"
                : isTeen() ? "examplemod:lightningdragon_teen_roar"
                : "examplemod:lightningdragon_child_roar";
    }
    @Override protected String getLivingSound() {
        if (isModelDead()) return null;
        return isAdult() ? "examplemod:lightningdragon_adult_idle"
                : isTeen() ? "examplemod:lightningdragon_teen_idle"
                : "examplemod:lightningdragon_child_idle";
    }
    @Override protected String getHurtSound() {
        return isAdult() ? "examplemod:lightningdragon_adult_hurt"
                : isTeen() ? "examplemod:lightningdragon_teen_hurt"
                : "examplemod:lightningdragon_child_hurt";
    }
    @Override protected String getDeathSound() {
        return isAdult() ? "examplemod:lightningdragon_adult_death"
                : isTeen() ? "examplemod:lightningdragon_teen_death"
                : "examplemod:lightningdragon_child_death";
    }

    // ── IAnimatedEntity ───────────────────────────────────────────────────────
    @Override public Animation[] getAnimations() {
        return new Animation[]{
                IAnimatedEntity.NO_ANIMATION, ANIMATION_EAT, ANIMATION_SPEAK,
                ANIMATION_BITE, ANIMATION_SHAKEPREY, ANIMATION_TAILWHACK,
                ANIMATION_FIRECHARGE, ANIMATION_WINGBLAST, ANIMATION_ROAR, ANIMATION_EPIC_ROAR
        };
    }
    @Override public void dropArmor() {}
    @Override public net.minecraft.entity.EntityAgeable createChild(EntityAgeable a) { return null; }
    @Override public boolean shouldAnimalsFear(Entity e) { return false; }
    @Override public int  getAnimationTick()  { return animationTick; }
    @Override public void setAnimationTick(int t) { animationTick = t; }
    /**
     * I&F-faithful shootLightningAtMob.
     * 20% chance: fire an EntityDragonLightningCharge projectile (FIRECHARGE animation).
     * 80% chance: use breath beam (stimulateLightning).
     */
    private void shootLightningAtMob(EntityLivingBase entity) {
        if (entity == null || !entity.isEntityAlive()) return;
        faceEntity(entity, 360F, 360F);

        // I&F exact: 20% roll decides CHARGE vs BREATH only when not already mid-attack.
        // Once committed (isBreathingFire OR mid-FIRECHARGE animation), stay on that path.
        if (usingGroundAttack && getRNG().nextInt(5) == 0) {
            // Charge projectile path
            if (getAnimation() != ANIMATION_FIRECHARGE) {
                setAnimation(ANIMATION_FIRECHARGE);
            } else if (getAnimationTick() == 20) {
                rotationYaw = renderYawOffset;
                Vec3 head = getHeadPosition();
                double dx = entity.posX - head.xCoord + rand.nextGaussian() * 0.0075;
                double dy = entity.posY  - head.yCoord + rand.nextGaussian() * 0.0075;
                double dz = entity.posZ  - head.zCoord + rand.nextGaussian() * 0.0075;
                worldObj.playSoundAtEntity(this, "examplemod:lightningdragon_breath", 4F, 1F);
                EntityDragonLightningCharge charge = new EntityDragonLightningCharge(worldObj, this, dx, dy, dz);
                charge.setPosition(head.xCoord, head.yCoord, head.zCoord);
                if (!worldObj.isRemote) worldObj.spawnEntityInWorld(charge);
                if (entity.isDead) setBreathingFire(false);
                randomizeAttacks();
            }
        } else {
            // Breath beam path — runs every tick the roll fails (80%)
            if (isBreathingFire()) {
                if (isActuallyBreathingFire()) {
                    rotationYaw = renderYawOffset;
                    if (fireTicks % 7 == 0)
                        worldObj.playSoundAtEntity(this, "examplemod:lightningdragon_breath", 4F, 1F);
                    // Beam visual + block damage via stimulateLightning
                    stimulateLightning(entity.posX, entity.posY, entity.posZ);
                    // Entity damage via breath projectile (same pattern as fire/ice)
                    if (fireTicks % 2 == 0) {
                        net.minecraft.util.Vec3 head = getHeadPosition();
                        net.minecraft.util.Vec3 look = getLookVec();
                        float dmg = (float) getEntityAttribute(
                                net.minecraft.entity.SharedMonsterAttributes.attackDamage)
                                .getAttributeValue() * 0.5F;
                        EntityDragonBreath breath = new EntityDragonBreath(
                                worldObj, this,
                                head.xCoord, head.yCoord, head.zCoord,
                                look.xCoord * 0.7, look.yCoord * 0.7, look.zCoord * 0.7,
                                EntityDragonBreath.TYPE_LIGHTNING, dmg);
                        worldObj.spawnEntityInWorld(breath);
                    }
                    if (entity.isDead || fireTicks >= 80) {
                        setBreathingFire(false);
                        setHasLightningTarget(false);
                        randomizeAttacks();
                    }
                }
            } else {
                setBreathingFire(true);
            }
        }
    }

    /**
     * I&F-faithful stimulateLightning.
     *
     * Traces the beam from head toward (burnX, burnY, burnZ):
     *  - Sets hasLightningTarget + target coords for client beam rendering.
     *  - If beam is blocked, destroys the blocking block first.
     *  - When fireTicks >= 40 AND LOS clear, calls destroyAreaLightning at target
     *    (block/entity damage). Does NOT spawn EntityLightningBolt — that only
     *    comes from EntityDragonLightningCharge impacts.
     */
    public void stimulateLightning(double burnX, double burnY, double burnZ) {
        this.burnParticleX = burnX;
        this.burnParticleY = burnY;
        this.burnParticleZ = burnZ;

        Vec3 headPos = getHeadPosition();
        double d2 = burnX - headPos.xCoord;
        double d3 = burnY - headPos.yCoord;
        double d4 = burnZ - headPos.zCoord;
        double distance = Math.max(2.5F * getDistance(burnX, burnY, burnZ), 0);
        double conqueredDistance = fireTicks / 40D * distance;
        int increment = Math.max(1, (int) Math.ceil(conqueredDistance / 100.0));

        for (int i = 0; i < (int) conqueredDistance; i += increment) {
            double progressX = headPos.xCoord + d2 * (i / (float) distance);
            double progressY = headPos.yCoord + d3 * (i / (float) distance);
            double progressZ = headPos.zCoord + d4 * (i / (float) distance);

            if (canPositionBeSeen(progressX, progressY, progressZ)) {
                setHasLightningTarget(true);
                setLightningTargetVec((float)burnX, (float)burnY, (float)burnZ);
            } else {
                if (!worldObj.isRemote) {
                    net.minecraft.util.MovingObjectPosition result = worldObj.rayTraceBlocks(
                            net.minecraft.util.Vec3.createVectorHelper(posX, posY + getEyeHeight(), posZ),
                            net.minecraft.util.Vec3.createVectorHelper(progressX, progressY, progressZ));
                    if (result == null) return;
                    DragonDestructionManager.destroyAreaLightning(
                            worldObj, result.blockX, result.blockY, result.blockZ, this);
                    setHasLightningTarget(true);
                    setLightningTargetVec(result.blockX, result.blockY, result.blockZ);
                }
                return;
            }
        }

        // Beam fully extended to target — deal damage to blocks/entities at target
        if (fireTicks >= 40 && canPositionBeSeen(burnX, burnY, burnZ)) {
            double spawnX = burnX + (rand.nextFloat() * 3.0) - 1.5;
            double spawnY = burnY + (rand.nextFloat() * 3.0) - 1.5;
            double spawnZ = burnZ + (rand.nextFloat() * 3.0) - 1.5;
            setHasLightningTarget(true);
            setLightningTargetVec((float)spawnX, (float)spawnY, (float)spawnZ);
            if (!worldObj.isRemote) {
                DragonDestructionManager.destroyAreaLightning(
                        worldObj,
                        net.minecraft.util.MathHelper.floor_double(spawnX),
                        net.minecraft.util.MathHelper.floor_double(spawnY),
                        net.minecraft.util.MathHelper.floor_double(spawnZ), this);
            }
        }
    }

    @Override
    public void tryScorchTarget() {
        EntityLivingBase target = (EntityLivingBase) getEntityToAttack();
        if (target == null) return;
        if (isBreathingFire()) {
            if (isActuallyBreathingFire()) {
                rotationYaw = renderYawOffset;
                if (fireTicks % 7 == 0)
                    worldObj.playSoundAtEntity(this, "examplemod:lightningdragon_breath", 4F, 1F);
                stimulateLightning(target.posX, target.posY, target.posZ);
                if (target.isDead || fireTicks >= 80) {
                    setBreathingFire(false);
                    setHasLightningTarget(false);
                    randomizeAttacks();
                }
            }
        } else {
            setBreathingFire(true);
        }
    }

    /**
     * I&F EntityLightningDragon.getHeadPosition() — overrides base with lightning-specific
     * xzMod formula. Key difference: uses (0.58F - ...) multiplier and
     * Math.cos(dragonPitch) for XZ, plus renderYawOffset instead of rotationYaw.
     */
    @Override
    public net.minecraft.util.Vec3 getHeadPosition() {

        return net.minecraft.util.Vec3.createVectorHelper(this.headPart.posX, this.headPart.posY, this.headPart.posZ);
    }


    // ── IEntityAdditionalSpawnData ─────────────────────────────────────────────
    @Override
    public void writeSpawnData(io.netty.buffer.ByteBuf buffer) {
        buffer.writeFloat((float) burnParticleX);
        buffer.writeFloat((float) burnParticleY);
        buffer.writeFloat((float) burnParticleZ);
    }

    @Override
    public void readSpawnData(io.netty.buffer.ByteBuf buffer) {
        _clientTargetX = buffer.readFloat();
        _clientTargetY = buffer.readFloat();
        _clientTargetZ = buffer.readFloat();
    }


}
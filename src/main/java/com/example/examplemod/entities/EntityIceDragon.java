package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.entity.IEntityLivingData;

import java.util.Random;

/**
 * 1.7.10 port of I&F EntityIceDragon.
 *
 * Key differences from EntityFireDragon:
 *  - DragonType.ICE, immune to cold (not fire)
 *  - Ice breath freezes/damages instead of fire breath
 *  - Spawns EntityDragonIceCharge instead of EntityDragonFireCharge
 *  - transformBlockIce instead of transformBlockFire
 *  - Can swim (isSwimming state, swimProgress, swimCycle)
 *  - Variants: blue, white, sapphire, silver
 *  - Ice particle effects instead of flame/smoke
 *  - Biome: COLD + SNOWY instead of warm
 */
public class EntityIceDragon extends EntityDragonBase {

    public static final float[] GROWTH_STAGE_1 = {1F,    3F};
    public static final float[] GROWTH_STAGE_2 = {3F,    7F};
    public static final float[] GROWTH_STAGE_3 = {7F,    12.5F};
    public static final float[] GROWTH_STAGE_4 = {12.5F, 20F};
    public static final float[] GROWTH_STAGE_5 = {20F,   30F};

    // Swimming state — mirrors I&F EntityIceDragon.isSwimming / swimProgress
    public boolean isSwimming;
    public float   swimProgress;
    public int     swimCycle;
    public int     ticksSwimming;

    public EntityIceDragon(World world) {
        super(world, DragonType.ICE, 1, 7, 0.5*750, 750, 0.15F, 0.4F);

        ANIMATION_SPEAK      = Animation.create(20);
        ANIMATION_BITE       = Animation.create(35);
        ANIMATION_SHAKEPREY  = Animation.create(65);
        ANIMATION_TAILWHACK  = Animation.create(40);
        ANIMATION_FIRECHARGE = Animation.create(25); // ice charge wind-up (shorter than fire)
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
            default: return "blue_";
            case 1:  return "white_";
            case 2:  return "sapphire_";
            case 3:  return "silver_";
        }
    }

    @Override
    protected net.minecraft.item.Item getVariantScale(int variant) {
        switch (variant) {
            default: return ExampleMod.icedragonScales;       // blue
            case 1:  return ExampleMod.icedragonScalesWhite;
            case 2:  return ExampleMod.icedragonScalesSapphire;
            case 3:  return ExampleMod.icedragonScalesSilver;
        }
    }

//    @Override
//    protected net.minecraft.item.Item getVariantEgg(int variant) {
//        switch (variant) {
//            default: return ExampleMod.itemIceDragonEgg;
//            case 1:  return ExampleMod.itemIceDragonEggWhite;
//            case 2:  return ExampleMod.itemIceDragonEggSapphire;
//            case 3:  return ExampleMod.itemIceDragonEggSilver;
//        }
//    }

    // ─────────────────────────────────────────────────────────────────────
    // Spawn
    // ─────────────────────────────────────────────────────────────────────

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

    // ─────────────────────────────────────────────────────────────────────
    // Core behaviour
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        // Ice breath particles — analogous to fire dragon addMouthParticles()
        addMouthParticles();

        // Swimming state machine — mirrors I&F EntityIceDragon.onLivingUpdate()
        if (!worldObj.isRemote) {
            boolean inWater = isInWater();
            if (inWater && !isSwimming && !isFlying() && !isHovering()) {
                isSwimming = true;
                ticksSwimming = 0;
            }
            if (!inWater && isSwimming) {
                isSwimming = false;
                ticksSwimming = 0;
            }
            if (isSwimming && !isModelDead()) {
                ticksSwimming++;
                // After 4000 ticks in water, leap out like I&F
                if (ticksSwimming > 4000 && !isChild() && !isHovering() && !isFlying()) {
                    setHovering(true);
                    motionY += 0.8D;
                    isSwimming = false;
                }
            }
            // Fly out of lava (same as fire dragon)
            if (isInsideOfMaterial(net.minecraft.block.material.Material.lava) && isAllowedToTriggerFlight() && !isModelDead()) {
                setHovering(true);
                setSleeping(false);
                setSitting(false);
            }
        }

        boolean swimming = isSwimming && !isHovering() && !isFlying();
        if (swimming && swimProgress < 20F) swimProgress += 0.5F;
        else if (!swimming && swimProgress > 0F) swimProgress -= 0.5F;

        if (swimCycle < 48) swimCycle += 2; else swimCycle = 0;
        if (isModelDead()) swimCycle = 0;

        if (worldObj.isRemote) return;
        if (isModelDead()) return;

        EntityLivingBase target = (EntityLivingBase) getEntityToAttack();

        // Clear dead/creative targets
        if (target != null && (!target.isEntityAlive() || target.isDead
                || (target instanceof EntityPlayer
                && ((EntityPlayer) target).capabilities.isCreativeMode))) {
            this.entityToAttack = null;
            target = null;
        }

        if (dragonAttackState != ATTACK_IDLE) dragonAttackTicks++;

        if (target != null) {
            getLookHelper().setLookPositionWithEntity(target, 30F, 30F);
            double dist = getDistanceToEntity(target);
            boolean inMeleeRange  = getAttackBounds().intersectsWith(target.boundingBox);
            boolean inBreathRange = dist < 20 && dist > 1;

            switch (dragonAttackState) {

                case ATTACK_IDLE:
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
                    if (!inMeleeRange && inBreathRange && rand.nextInt(8) == 0) {
                        dragonAttackState = ATTACK_FLAME_START;
                        dragonAttackTicks = 0;
                    }
                    // Ice charge: never within 12 blocks; require LOS
                    else if (dist > 12 && dist < 40 && rand.nextInt(20) == 0) {
                        if (canPositionBeSeen(target.posX, target.posY + target.height * 0.5, target.posZ)) {
                            dragonAttackState = ATTACK_CHARGE_START;
                            dragonAttackTicks = 0;
                            setAnimation(ANIMATION_FIRECHARGE);
                        } else {
                            getNavigator().tryMoveToEntityLiving(target, 1.0D);
                        }
                    }
                    // Gap-closing when target is out of range
                    else if (!inMeleeRange && !inBreathRange && dist < 64 && ticksExisted % 10 == 0) {
                        getNavigator().tryMoveToEntityLiving(target, 1.0D);
                    }
                    break;

                case ATTACK_FLAME_START:
                    if (dragonAttackTicks == 1) {
                        setBreathingFire(true);
                        worldObj.playSoundAtEntity(this, "examplemod:icedragon_breathe", 3F, 1.2F);
                    }
                    if (dragonAttackTicks >= 30) {
                        dragonAttackState = ATTACK_FLAME_BREATH;
                        dragonAttackTicks = 0;
                    }
                    break;

                case ATTACK_FLAME_BREATH:
                    if (dragonAttackTicks == 1) setAnimation(ANIMATION_FIRECHARGE);
                    if (dragonAttackTicks % 5 == 0)
                        worldObj.playSoundAtEntity(this, "examplemod:icedragon_breathe", 4F, 1F);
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
                                EntityDragonBreath.TYPE_ICE, dmg);
                        worldObj.spawnEntityInWorld(breath);
                    }
                    if (dragonAttackTicks >= 80 || !target.isEntityAlive()) {
                        dragonAttackState = ATTACK_FLAME_END;
                        dragonAttackTicks = 0;
                        setBreathingFire(false);
                    }
                    break;

                case ATTACK_FLAME_END:
                    if (dragonAttackTicks >= 20) {
                        dragonAttackState = ATTACK_COOLDOWN;
                        dragonAttackTicks = 0;
                        randomizeAttacks();
                    }
                    break;

                case ATTACK_CHARGE_START:
                    if (dragonAttackTicks >= 20) {
                        dragonAttackState = ATTACK_CHARGE_FIRE;
                        dragonAttackTicks = 0;
                    }
                    break;

                case ATTACK_CHARGE_FIRE: {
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
                        worldObj.playSoundAtEntity(this, "examplemod:icedragon_breathe", 4F, 0.8F);
                        spawnIceCharge(head.xCoord, head.yCoord, head.zCoord, dx, dy, dz);
                        dragonAttackState = ATTACK_COOLDOWN;
                        dragonAttackTicks = 0;
                    }
                    break;
                }

                case ATTACK_COOLDOWN:
                    dragonAttackState = ATTACK_IDLE;
                    dragonAttackTicks = 0;
                    break;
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
            if (dragonAttackState != ATTACK_IDLE) {
                setBreathingFire(false);
                dragonAttackState = ATTACK_IDLE;
                dragonAttackTicks = 0;
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Melee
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
            if (hit) net.minecraft.enchantment.EnchantmentHelper.func_151384_a(this, entity);
            return hit;
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Ice breath helpers
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void tryScorchTarget() {
        EntityLivingBase target = (EntityLivingBase) getEntityToAttack();
        if (target == null) return;
        if (isBreathingFire()) {
            if (isActuallyBreathingFire()) {
                rotationYaw = renderYawOffset;
                if (ticksExisted % 5 == 0)
                    worldObj.playSoundAtEntity(this, "examplemod:icedragon_breathe", 4F, 1F);
            }
        } else {
            setBreathingFire(true);
        }
    }

    private void spawnIceCharge(double x, double y, double z, double dx, double dy, double dz) {
        EntityDragonIceCharge charge = new EntityDragonIceCharge(worldObj, this, dx, dy, dz);
        charge.setPosition(x, y, z);
        if (!worldObj.isRemote) worldObj.spawnEntityInWorld(charge);
    }

    @Override
    public void riderShootFire(Entity controller) {
        if (getRNG().nextInt(5) == 0 && !isChild()) {
            if (getAnimation() != ANIMATION_FIRECHARGE) {
                setAnimation(ANIMATION_FIRECHARGE);
            } else if (getAnimationTick() == 15) {
                Vec3 head = getHeadPosition();
                Vec3 look = controller.getLookVec();
                worldObj.playSoundAtEntity(this, "examplemod:icedragon_breathe", 4F, 1F);
                spawnIceCharge(head.xCoord, head.yCoord, head.zCoord,
                        look.xCoord + rand.nextGaussian()*0.0075,
                        look.yCoord + rand.nextGaussian()*0.0075,
                        look.zCoord + rand.nextGaussian()*0.0075);
            }
        } else {
            if (isBreathingFire() && isActuallyBreathingFire()) {
                rotationYaw = renderYawOffset;
                if (ticksExisted % 5 == 0)
                    worldObj.playSoundAtEntity(this, "examplemod:icedragon_breathe", 4F, 1F);
            } else {
                setBreathingFire(true);
            }
        }
    }

    /**
     * Transforms blocks to frozen equivalents — mirrors I&F transformBlockIce.
     * grass→frozen_grass, dirt→frozen_dirt, gravel→frozen_gravel,
     * cobblestone→frozen_cobblestone, stone→frozen_stone,
     * wood→frozen_splinters, leaves/plants→air.
     * meta=1 = REVERTS flag so blocks revert after random tick.
     */
    protected void transformBlockIce(int x, int y, int z, Block b) {
        if (ExampleMod.blockFrozenGrass == null) return;
        net.minecraft.block.material.Material mat = b.getMaterial();
        Block result = null;

        if (mat == net.minecraft.block.material.Material.grass) {
            result = ExampleMod.blockFrozenGrass;
        } else if (b == net.minecraft.init.Blocks.dirt) {
            result = ExampleMod.blockFrozenDirt;
        } else if (b == net.minecraft.init.Blocks.gravel) {
            result = ExampleMod.blockFrozenGravel;
        } else if (b == net.minecraft.init.Blocks.cobblestone
                || b == net.minecraft.init.Blocks.mossy_cobblestone) {
            result = ExampleMod.blockFrozenCobblestone;
        } else if (mat == net.minecraft.block.material.Material.rock
                && b != ExampleMod.blockFrozenCobblestone
                && b != ExampleMod.blockFrozenStone) {
            result = ExampleMod.blockFrozenStone;
        } else if (mat == net.minecraft.block.material.Material.wood) {
            result = ExampleMod.blockFrozenSplinters;
        } else if (mat == net.minecraft.block.material.Material.leaves
                || mat == net.minecraft.block.material.Material.plants
                || mat == net.minecraft.block.material.Material.vine) {
            worldObj.setBlock(x, y, z, net.minecraft.init.Blocks.air, 0, 2);
            return;
        }

        if (result != null) {
            worldObj.setBlock(x, y, z, result, 1, 2); // meta 1 = REVERTS
            // Place ice spikes on top of solid frozen surfaces — mirrors I&F generateSpikes()
            if (result != ExampleMod.blockFrozenGravel
                    && result != ExampleMod.blockFrozenSplinters
                    && rand.nextInt(9) == 0
                    && worldObj.isAirBlock(x, y + 1, z)) {
                worldObj.setBlock(x, y + 1, z, ExampleMod.blockIceSpikes, 0, 2);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Ice breath particles — mirror of fire dragon but using snow/ice
    // ─────────────────────────────────────────────────────────────────────

    protected void addMouthParticles() {
        if (!worldObj.isRemote) return;

        Vec3 head = getHeadPosition();
        double px = head.xCoord;
        double py = head.yCoord;
        double pz = head.zCoord;

        // Wind-up: frost puffs at mouth with slight random spread
        if (isBreathingFire() && !isActuallyBreathingFire()) {
            for (int i = 0; i < 3; i++) {
                spawnFrostParticle(px, py, pz,
                        rand.nextGaussian() * 0.05,
                        rand.nextGaussian() * 0.05,
                        rand.nextGaussian() * 0.05);
            }
        }

        // Full breath: fire particles from head toward actual target using look vector,
        // same approach as fire dragon but with frost particles.
        if (isActuallyBreathingFire()) {
            Vec3 look = getLookVec();
            for (int i = 0; i < 8; i++) {
                double spread   = 5 + rand.nextDouble() * 2.5;
                double velocity = 1.0 + rand.nextDouble();
                double dx = look.xCoord + rand.nextGaussian() * 0.007499999832361937D * spread;
                double dy = look.yCoord + rand.nextGaussian() * 0.007499999832361937D * spread;
                double dz = look.zCoord + rand.nextGaussian() * 0.007499999832361937D * spread;
                dx *= velocity; dy *= velocity; dz *= velocity;
                spawnFrostParticle(px, py, pz, dx, dy, dz);
            }
        }
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    private void spawnFrostParticle(double x, double y, double z,
                                    double mx, double my, double mz) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        float size = net.minecraft.util.MathHelper.clamp_float(
                getRenderSize() * 0.08F, 0.55F, 3F);
        com.example.examplemod.particle.ParticleDragonFrost p =
                new com.example.examplemod.particle.ParticleDragonFrost(
                        worldObj, x, y, z, mx, my, mz, size);
        mc.effectRenderer.addEffect(p);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Loot drops
    // ─────────────────────────────────────────────────────────────────────

    @Override
    protected ItemStack getSkull() {
        if (ExampleMod.itemIceDragonSkull == null) return null;
        ItemStack skull = new ItemStack(ExampleMod.itemIceDragonSkull, 1);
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

    @Override
    protected net.minecraft.item.Item getBloodItem() {
        return ExampleMod.icedragonBlood;
    }

    @Override
    protected net.minecraft.item.Item getHeartItem() {
        return ExampleMod.icedragonHeart;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {}

    // ─────────────────────────────────────────────────────────────────────
    // Sounds
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public String getRoarSound() {
        return isAdult() ? "examplemod:icedragon_adult_roar"
                : isTeen() ? "examplemod:icedragon_teen_roar"
                : "examplemod:icedragon_child_roar";
    }

    @Override
    protected String getLivingSound() {
        if (isModelDead()) return null;
        return isAdult() ? "examplemod:icedragon_adult_idle"
                : isTeen() ? "examplemod:icedragon_teen_idle"
                : "examplemod:icedragon_child_idle";
    }

    @Override
    protected String getHurtSound() {
        return isAdult() ? "examplemod:icedragon_adult_hurt"
                : isTeen() ? "examplemod:icedragon_teen_hurt"
                : "examplemod:icedragon_child_hurt";
    }

    @Override
    protected String getDeathSound() {
        return isAdult() ? "examplemod:icedragon_adult_death"
                : isTeen() ? "examplemod:icedragon_teen_death"
                : "examplemod:icedragon_child_death";
    }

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
    @Override
    public void dropArmor() {}
    @Override
    public net.minecraft.entity.EntityAgeable createChild(net.minecraft.entity.EntityAgeable a) { return null; }
    @Override
    public boolean shouldAnimalsFear(Entity entity) { return false; }
    @Override public void setAnimationTick(int t) { animationTick = t; }

    @Override
    protected void onHitCloseRange(net.minecraft.entity.EntityLivingBase attacker) {
        if (dragonAttackState != ATTACK_IDLE) return;
        int roll = rand.nextInt(3);
        if (roll == 0) {
            // Flee away from attacker
            double fleeX = posX + (posX - attacker.posX) * 4;
            double fleeZ = posZ + (posZ - attacker.posZ) * 4;
            int fleeY = worldObj.getTopSolidOrLiquidBlock(
                    net.minecraft.util.MathHelper.floor_double(fleeX),
                    net.minecraft.util.MathHelper.floor_double(fleeZ));
            getNavigator().tryMoveToXYZ(fleeX, fleeY, fleeZ, 1.5D);
        } else if (roll == 1) {
            // Immediate ice breath
            dragonAttackState = ATTACK_FLAME_START;
            dragonAttackTicks = 0;
        }
        // roll == 2: continue meleeing
    }

}
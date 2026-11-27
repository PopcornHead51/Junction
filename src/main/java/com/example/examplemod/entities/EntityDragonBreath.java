package com.example.examplemod.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Breath attack projectile for fire, ice, and lightning dragons.
 *
 * Design goals:
 *  - Replaces the dot-product + LOS cone check which was too strict and delayed damage.
 *  - Slow-moving (0.5 blocks/tick), large hitbox (3×3×3 at stage 5) so one entity
 *    covers a wide breath area without needing many spawned per tick.
 *  - Short lifetime (12 ticks) — travels ~6 blocks before despawning, matching
 *    the visual range of the breath particles.
 *  - No knockback.
 *  - Damages anything it overlaps except the shooter and its tamed pets.
 *  - Does NOT use EntityFireball — no acceleration/gravity, just constant velocity.
 *  - Spawned server-side only; invisible (no renderer registered).
 *    The particles from addMouthParticles() provide the visual effect.
 *
 * DragonType is passed as an int enum so we can apply the right damage source
 * and secondary effects without a full switch on class type:
 *   0 = FIRE  → DamageSource.inFire, setFire(3), block transform fire
 *   1 = ICE   → DamageSource.generic, slow effect, block transform ice
 *   2 = LIGHTNING → DamageSource.magic, block transform lightning
 */
public class EntityDragonBreath extends Entity {

    public static final int TYPE_FIRE      = 0;
    public static final int TYPE_ICE       = 1;
    public static final int TYPE_LIGHTNING = 2;

    /** The dragon that fired this breath. May be null if shooter died. */
    private EntityDragonBase shooter;
    /** Shooter's entity ID — used to re-resolve shooter after NBT load. */
    private int shooterEntityId = -1;

    /** Breath type — determines damage source and secondary effects. */
    private int breathType;

    /** Damage dealt per hit (set from shooter's attack damage attribute). */
    private float damage;

    /** Ticks this entity has been alive. Dies at MAX_AGE. */
    private int age;
    private static final int MAX_AGE = 38; // 14 ticks * 0.7 blocks/tick ≈ 10 blocks — matches particle stream range

    // ─────────────────────────────────────────────────────────────────────
    // Constructors
    // ─────────────────────────────────────────────────────────────────────

    /** Required no-arg constructor for EntityList deserialization. */
    public EntityDragonBreath(World world) {
        super(world);
        this.setSize(12.5F, 1.5F);
        this.noClip = true;
        this.isImmuneToFire = true;
        this.ignoreFrustumCheck = true;
    }

    /**
     * Spawn constructor.
     *
     * @param shooter   the dragon firing this breath
     * @param x/y/z     spawn position (head position)
     * @param vx/vy/vz  velocity — should be look vector * speed (e.g. * 0.5)
     * @param breathType TYPE_FIRE / TYPE_ICE / TYPE_LIGHTNING
     * @param damage    damage per entity hit
     */
    public EntityDragonBreath(World world, EntityDragonBase shooter,
                              double x, double y, double z,
                              double vx, double vy, double vz,
                              int breathType, float damage) {
        this(world);
        this.shooter      = shooter;
        this.shooterEntityId = shooter.getEntityId();
        this.breathType   = breathType;
        this.damage       = damage;

        // Scale hitbox to dragon stage: 1.0 at stage 1 up to 3.0 at stage 5
        float hitboxSize = 0.5F + (shooter.getDragonStage() * 0.5F); // 1.0 – 3.0
        this.setSize(hitboxSize, hitboxSize);

        this.setPosition(x, y, z);
        this.motionX = vx;
        this.motionY = vy;
        this.motionZ = vz;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Entity boilerplate
    // ─────────────────────────────────────────────────────────────────────

    @Override protected void entityInit() {}

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound tag) {
        tag.setInteger("BreathType",     breathType);
        tag.setFloat(  "BreathDamage",   damage);
        tag.setInteger("ShooterEntityId", shooterEntityId);
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound tag) {
        breathType       = tag.getInteger("BreathType");
        damage           = tag.getFloat("BreathDamage");
        shooterEntityId  = tag.getInteger("ShooterEntityId");
    }

    @Override public boolean canBeCollidedWith()    { return false; }
    @Override public boolean canBePushed()          { return false; }
    @Override public boolean attackEntityFrom(DamageSource src, float amt) { return false; }

    // ─────────────────────────────────────────────────────────────────────
    // Update
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) return; // server-side only logic

        // Re-resolve shooter from entity ID if needed (after chunk reload)
        if (shooter == null && shooterEntityId >= 0) {
            Entity e = worldObj.getEntityByID(shooterEntityId);
            if (e instanceof EntityDragonBase) shooter = (EntityDragonBase) e;
        }

        // Die if shooter has stopped breathing or is dead
        if (shooter == null || !shooter.isEntityAlive()
                || !shooter.isBreathingFire() || shooter.isModelDead()) {
            setDead();
            return;
        }

        // Die after max age
        if (++age >= MAX_AGE) {
            setDead();
            return;
        }

        // Move
        posX += motionX;
        posY += motionY;
        posZ += motionZ;
        setPosition(posX, posY, posZ);

        // Damage all living entities overlapping our bounding box
        AxisAlignedBB hitBox = boundingBox.expand(0.3, 0.3, 0.3);
        @SuppressWarnings("unchecked")
        List<EntityLivingBase> hits = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, hitBox);

        for (EntityLivingBase entity : hits) {
            if (!shouldDamage(entity)) continue;
            applyBreathDamage(entity);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Damage helpers
    // ─────────────────────────────────────────────────────────────────────

    private boolean shouldDamage(EntityLivingBase entity) {
        if (entity.isDead) return false;
        // Never damage the shooter itself
        if (entity == shooter) return false;
        // Never damage multiparts belonging to the shooter
        if (shooter != null && shooter.isEntityEqual(entity)) return false;
        // Never damage the shooter's tamed pets
        if (shooter != null && entity instanceof EntityTameable) {
            EntityTameable pet = (EntityTameable) entity;
            if (shooter.getOwner() != null && pet.getOwner() != null
                    && shooter.getOwner().equals(pet.getOwner())) return false;
        }
        return true;
    }

    private void applyBreathDamage(EntityLivingBase entity) {
        switch (breathType) {
            case TYPE_FIRE:
                if (!entity.isImmuneToFire()) {
                    entity.attackEntityFrom(DamageSource.inFire, damage);
                    entity.setFire(3);
                    applyFireBlockTransform(entity);
                }
                break;

            case TYPE_ICE:
                entity.attackEntityFrom(DamageSource.generic, damage);
                // Slow the target
                entity.motionX *= 0.5;
                entity.motionZ *= 0.5;
                entity.addPotionEffect(new net.minecraft.potion.PotionEffect(
                        net.minecraft.potion.Potion.moveSlowdown.id, 60, 1));
                applyIceBlockTransform(entity);
                break;

            case TYPE_LIGHTNING:
                entity.attackEntityFrom(DamageSource.magic, damage);
                applyLightningBlockTransform(entity);
                break;
        }
        // Apply enchantment effects (thorns, etc.) — no knockback added
        if (shooter != null) {
            net.minecraft.enchantment.EnchantmentHelper.func_151384_a(shooter, entity);
        }
    }

    private void applyFireBlockTransform(EntityLivingBase target) {
        if (shooter == null) return;
        int fx = MathHelper.floor_double(target.posX);
        int fy = MathHelper.floor_double(target.posY) - 1;
        int fz = MathHelper.floor_double(target.posZ);
        net.minecraft.util.MovingObjectPosition hit = worldObj.rayTraceBlocks(
                net.minecraft.util.Vec3.createVectorHelper(target.posX, target.posY - 0.5, target.posZ),
                net.minecraft.util.Vec3.createVectorHelper(target.posX, target.posY - 3.0, target.posZ));
        if (hit != null) { fx = hit.blockX; fy = hit.blockY; fz = hit.blockZ; }
        int r = shooter.getDragonStage() <= 2 ? 0 : shooter.getDragonStage() <= 3 ? 1 : 2;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (!shooter.worldObj.rand.nextBoolean()) continue;
                net.minecraft.block.Block b = worldObj.getBlock(fx+dx, fy, fz+dz);
                if (b != null && b != net.minecraft.init.Blocks.air
                        && !(b instanceof net.minecraft.block.BlockContainer))
                    shooter.transformBlockFire(fx+dx, fy, fz+dz, b);
            }
        }
    }

    private void applyIceBlockTransform(EntityLivingBase target) {
        if (!(shooter instanceof EntityIceDragon)) return;
        EntityIceDragon ice = (EntityIceDragon) shooter;
        int fx = MathHelper.floor_double(target.posX);
        int fy = MathHelper.floor_double(target.posY) - 1;
        int fz = MathHelper.floor_double(target.posZ);
        net.minecraft.util.MovingObjectPosition hit = worldObj.rayTraceBlocks(
                net.minecraft.util.Vec3.createVectorHelper(target.posX, target.posY - 0.5, target.posZ),
                net.minecraft.util.Vec3.createVectorHelper(target.posX, target.posY - 3.0, target.posZ));
        if (hit != null) { fx = hit.blockX; fy = hit.blockY; fz = hit.blockZ; }
        int r = shooter.getDragonStage() <= 2 ? 0 : shooter.getDragonStage() <= 3 ? 1 : 2;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (!worldObj.rand.nextBoolean()) continue;
                net.minecraft.block.Block b = worldObj.getBlock(fx+dx, fy, fz+dz);
                if (b != null && b != net.minecraft.init.Blocks.air
                        && !(b instanceof net.minecraft.block.BlockContainer))
                    ice.transformBlockIce(fx+dx, fy, fz+dz, b);
            }
        }
    }

    private void applyLightningBlockTransform(EntityLivingBase target) {
        if (shooter == null) return;
        int x = MathHelper.floor_double(target.posX);
        int y = MathHelper.floor_double(target.posY);
        int z = MathHelper.floor_double(target.posZ);
        DragonDestructionManager.destroyAreaLightning(worldObj, x, y, z, shooter);
    }
}
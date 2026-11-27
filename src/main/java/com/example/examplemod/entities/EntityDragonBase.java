package com.example.examplemod.entities;

import com.example.examplemod.entities.StoneEntityProperties;
import com.example.examplemod.packed.ExampleMod;
import com.google.common.base.Predicate;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.client.model.tools.ChainBuffer;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.ilexiconn.llibrary.server.entity.multipart.IMultipartEntity;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * EntityDragonBase - ported from I&F 1.12.2 to 1.7.10.
 *
 * Behaviors are now driven inline in onLivingUpdate following F&A patterns:
 *  - Targeting uses getAttackTarget()/setAttackTarget() (same as F&A) with vanilla
 *    EntityAINearestAttackableTarget for discovery
 *  - Melee bite/grab/tailwhip checked directly in onLivingUpdate against getAttackBounds()
 *    (F&A EntityTyrannosaurus/EntityAnkylosaurus pattern)
 *  - Flight uses currentTarget (ChunkCoordinates) + flyTowardsTarget() motion math
 *    (F&A EntityPrehistoricFlying pattern)
 *  - Multipart hitboxes use EntityMultipart array matching sea serpent / death worm pattern
 */
public abstract class EntityDragonBase extends EntityTameable
        implements ISyncMount, IMultipartEntity, IAnimatedEntity, IDeadMob, IVillagerFear, IAnimalFear, IDropArmor {

    // ── DataWatcher keys ──────────────────────────────────────────────────
    // Parent classes use: 0-4 (Entity), 6-10 (EntityLivingBase), 16-17 (EntityTameable)
    // We pack all booleans into two int slots to stay inside the 0-31 limit.
    protected static final int DW_FLAGS1        = 20; // bits: gender|sleeping|firebreath|hovering|flying|modeldead|tackle|agingdisabled
    protected static final int DW_FLAGS2        = 21; // bits: crystalbound
    protected static final int DW_HUNGER        = 22;
    protected static final int DW_AGE_TICKS     = 23;
    protected static final int DW_VARIANT       = 24;
    protected static final int DW_DEATH_STAGE   = 25;
    protected static final int DW_CONTROL       = 26; // rider control bitmask
    protected static final int DW_COMMAND       = 27;
    protected static final int DW_DRAGON_PITCH  = 28; // float bits
    // Keys 29-31 reserved for subclasses

    protected static final int FLAG_GENDER         = 1;
    protected static final int FLAG_SLEEPING       = 1 << 1;
    protected static final int FLAG_FIREBREATH     = 1 << 2;
    protected static final int FLAG_HOVERING       = 1 << 3;
    protected static final int FLAG_FLYING         = 1 << 4;
    protected static final int FLAG_MODEL_DEAD     = 1 << 5;
    protected static final int FLAG_TACKLE         = 1 << 6;
    protected static final int FLAG_AGING_DISABLED   = 1 << 7;
    // Bit 8 used by EntityLightningDragon only — piggybacked on FLAGS1 to avoid new DW IDs
    public    static final int FLAG_LIGHTNING_TARGET = 1 << 8;
    protected static final int FLAG_CRYSTAL_BOUND  = 1;

    // Key 16 = tamed/sitting byte in EntityTameable (1.7.10)
    protected static final int DW_TAMED = 16;

    // ── Animations ────────────────────────────────────────────────────────
    public static Animation ANIMATION_EAT;
    public static Animation ANIMATION_SPEAK;
    public static Animation ANIMATION_BITE;
    public static Animation ANIMATION_SHAKEPREY;
    public static Animation ANIMATION_WINGBLAST;
    public static Animation ANIMATION_ROAR;
    public static Animation ANIMATION_EPIC_ROAR;
    public static Animation ANIMATION_TAILWHACK;
    public static Animation ANIMATION_FIRECHARGE;

    // ── Public state ──────────────────────────────────────────────────────
    public DragonType dragonType;
    public double minimumDamage, maximumDamage;
    public double minimumHealth, maximumHealth;
    public double minimumSpeed, maximumSpeed;
    public double minimumArmor = 1D, maximumArmor = 20D;
    public float sitProgress, sleepProgress, hoverProgress, flyProgress;
    public float fireBreathProgress, diveProgress, prevDiveProgress, prevFireBreathProgress;
    public int fireStopTicks, flyTicks, hoverTicks;
    public float modelDeadProgress, ridingProgress, tackleProgress;
    // Yaw snapshot taken when dragon first dies — used to lock corpse facing
    private float deathYaw = Float.NaN;
    // Set by interact() on final death stage; actual setDead() fires next tick
    // to avoid NPE in WorldServer entity tracking (1.7.10 limitation)
    private boolean pendingDeath = false;
    // Deferred dismount — never call mountEntity(null) during a dragon tick;
    // the world may have the player queued as a passenger to tick in the same frame.
    private boolean pendingDismount = false;
    // Deferred mount — never call target.mountEntity(this) during a dragon tick;
    // same race as dismount: player may tick in the same frame and find
    // ridingEntity in a partially-initialised state, causing NPE in updateRidden.
    private EntityLivingBase pendingGrabTarget = null;
    private float deathRenderYaw = Float.NaN;
    public boolean isSwimming;
    public float swimProgress;
    public int ticksSwimming, swimCycle, flightCycle, walkCycle;
    public boolean isDaytime;
    public float prevDragonPitch;
    public int spacebarTicks;
    public float[][] growth_stages;
    public DragonAIAttacks.Air airAttack;
    public DragonAIAttacks.Ground groundAttack;
    public boolean usingGroundAttack = true;
    public boolean lookingForRoostAIFlag = false;
    public InventoryBasic dragonInventory;
    public int tacklingTicks, ticksStill;
    public int[] homePos = null;
    public boolean hasHomePosition = false;
    public String prevArmorResLoc = "0|0|0|0";
    public String armorResLoc = "0|0|0|0";

    // ── F&A-style flight target (ChunkCoordinates, like EntityPrehistoricFlying) ──
    public ChunkCoordinates currentTarget;
    private int ticksFlying = 0;

    // ── TF Hydra-style attack state machine ──────────────────────────────
    // States match HydraHeadContainer pattern: IDLE -> FLAME_START -> BREATHING -> FLAME_END -> COOLDOWN
    public static final int ATTACK_IDLE          = 0;
    public static final int ATTACK_FLAME_START   = 1;  // wind-up: 30 ticks
    public static final int ATTACK_FLAME_BREATH  = 2;  // active breath: 80 ticks
    public static final int ATTACK_FLAME_END     = 3;  // wind-down: 20 ticks
    public static final int ATTACK_CHARGE_START  = 4;  // fireball charge: 20 ticks
    public static final int ATTACK_CHARGE_FIRE   = 5;  // fire and done
    public static final int ATTACK_COOLDOWN      = 6;  // cooldown: 60 ticks
    public int dragonAttackState  = ATTACK_IDLE;
    public int dragonAttackTicks  = 0;

    // ── Multipart hitboxes ────────────────────────────────────────────────
    // 10 parts: head, neck, body, 4 tail segments, 2 wing upper+lower each side
    // Mirrors I&F EntityDragonBase.resetParts() geometry
    // Main body part tracks the dragon's actual bounding box center — scales with getRenderSize()
    public EntityMultipart bodyPart;
    public EntityMultipart headPart;
    public EntityMultipart neckPart;
    public EntityMultipart rightWingUpperPart;
    public EntityMultipart rightWingLowerPart;
    public EntityMultipart leftWingUpperPart;
    public EntityMultipart leftWingLowerPart;
    public EntityMultipart tail1Part;
    public EntityMultipart tail2Part;
    public EntityMultipart tail3Part;
    public EntityMultipart tail4Part;

    @SideOnly(Side.CLIENT)
    public ChainBuffer tail_buffer;
    // Leg IK solver — drives LegArticulator on the client when standing (flyProgress==0)
    // Initialised in constructor with same params as I&F EntityDragonBase:
    //   new LegSolverQuadruped(0.3F, 0.35F, 0.2F, 1.45F, 1.0F)
    public com.example.examplemod.Rendering.Entity.util.LegSolverQuadruped legSolver;

    protected int fireTicks;
    protected int blockBreakCounter;

    private boolean isModelDeadLocal;
    // Baby shoulder riding — tracked by UUID, not mount system (avoids updateRidden NPE)
    public java.util.UUID shoulderPlayerUUID = null;
    private int shoulderUpdateCooldown = 0;
    protected int animationTick;
    /** Mouth particle target position — updated by ice/fire breath each tick. */
    public double burnParticleX, burnParticleY, burnParticleZ;

    private Animation currentAnimation;
    private float lastScale;
    private boolean isOverAir;
    private boolean isSittingLocal;

    // ─────────────────────────────────────────────────────────────────────
    // Constructor
    // ─────────────────────────────────────────────────────────────────────

    public EntityDragonBase(World world, DragonType type,
                            double minDmg, double maxDmg,
                            double minHp, double maxHp,
                            double minSpd, double maxSpd) {
        super(world);
        this.dragonType = type;
        this.minimumDamage = minDmg; this.maximumDamage = maxDmg;
        this.minimumHealth = minHp;  this.maximumHealth = maxHp;
        this.minimumSpeed  = minSpd; this.maximumSpeed  = maxSpd;
        ANIMATION_EAT = Animation.create(20);
        initInventory();
        if (FMLCommonHandler.instance().getSide().isClient()) {
            tail_buffer = new ChainBuffer();
            legSolver = new com.example.examplemod.Rendering.Entity.util.LegSolverQuadruped(
                    0.3F, 0.35F, 0.2F, 1.45F, 1.0F);
        }
        this.ignoreFrustumCheck = true;
        randomizeAttacks();
        updateAttributes();
    }

    // ─────────────────────────────────────────────────────────────────────
    // DataWatcher
    // ─────────────────────────────────────────────────────────────────────

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(DW_FLAGS1,       0);
        dataWatcher.addObject(DW_FLAGS2,       0);
        dataWatcher.addObject(DW_HUNGER,       0);
        dataWatcher.addObject(DW_AGE_TICKS,    0);
        dataWatcher.addObject(DW_VARIANT,      0);
        dataWatcher.addObject(DW_DEATH_STAGE,  0);
        dataWatcher.addObject(DW_CONTROL,      0);
        dataWatcher.addObject(DW_COMMAND,      0);
        dataWatcher.addObject(DW_DRAGON_PITCH, 0);
    }

    private boolean getFlag1(int mask) { return (dataWatcher.getWatchableObjectInt(DW_FLAGS1) & mask) != 0; }
    private void setFlag1(int mask, boolean v) {
        int p = dataWatcher.getWatchableObjectInt(DW_FLAGS1);
        dataWatcher.updateObject(DW_FLAGS1, v ? (p | mask) : (p & ~mask));
    }
    private boolean getFlag2(int mask) { return (dataWatcher.getWatchableObjectInt(DW_FLAGS2) & mask) != 0; }
    private void setFlag2(int mask, boolean v) {
        int p = dataWatcher.getWatchableObjectInt(DW_FLAGS2);
        dataWatcher.updateObject(DW_FLAGS2, v ? (p | mask) : (p & ~mask));
    }

    // ── Accessors ─────────────────────────────────────────────────────────
    public int  getHunger()       { return dataWatcher.getWatchableObjectInt(DW_HUNGER); }
    public void setHunger(int h)  { dataWatcher.updateObject(DW_HUNGER, MathHelper.clamp_int(h, 0, 100)); }

    public int  getAgeInTicks()    { return dataWatcher.getWatchableObjectInt(DW_AGE_TICKS); }
    public void setAgeInTicks(int t){ dataWatcher.updateObject(DW_AGE_TICKS, t); }
    public int  getAgeInDays()     { return getAgeInTicks() / 24000; }
    public void setAgeInDays(int d){ setAgeInTicks(d * 24000); }

    public int  getVariant()      { return dataWatcher.getWatchableObjectInt(DW_VARIANT); }
    public void setVariant(int v) { dataWatcher.updateObject(DW_VARIANT, v); }

    public boolean isMale()            { return getFlag1(FLAG_GENDER); }
    public void    setGender(boolean m){ setFlag1(FLAG_GENDER, m); }

    public boolean isSleeping()           { return getFlag1(FLAG_SLEEPING); }
    public void    setSleeping(boolean b) { setFlag1(FLAG_SLEEPING, b); }

    public boolean isBreathingFire()           { return getFlag1(FLAG_FIREBREATH); }
    public void    setBreathingFire(boolean b) { setFlag1(FLAG_FIREBREATH, b); }

    public boolean isHovering()           { return getFlag1(FLAG_HOVERING); }
    public void    setHovering(boolean b) { setFlag1(FLAG_HOVERING, b); }

    public boolean isFlying()           { return getFlag1(FLAG_FLYING); }
    public void    setFlying(boolean b) { setFlag1(FLAG_FLYING, b); }

    public boolean isModelDead() {
        if (worldObj.isRemote) isModelDeadLocal = getFlag1(FLAG_MODEL_DEAD);
        return isModelDeadLocal;
    }
    public void setModelDead(boolean b) {
        setFlag1(FLAG_MODEL_DEAD, b);
        if (!worldObj.isRemote) isModelDeadLocal = b;
    }

    public boolean isTackling()           { return getFlag1(FLAG_TACKLE); }
    public void    setTackling(boolean b) { setFlag1(FLAG_TACKLE, b); }

    public boolean isAgingDisabled()           { return getFlag1(FLAG_AGING_DISABLED); }
    public void    setAgingDisabled(boolean b) { setFlag1(FLAG_AGING_DISABLED, b); }

    public boolean isBoundToCrystal()        { return getFlag2(FLAG_CRYSTAL_BOUND); }
    public void    setCrystalBound(boolean b){ setFlag2(FLAG_CRYSTAL_BOUND, b); }

    public int  getDeathStage()      { return dataWatcher.getWatchableObjectInt(DW_DEATH_STAGE); }
    public void setDeathStage(int s) { dataWatcher.updateObject(DW_DEATH_STAGE, s); }

    public byte getControlState()       { return (byte)(dataWatcher.getWatchableObjectInt(DW_CONTROL) & 0xFF); }
    public void setControlState(byte s) { dataWatcher.updateObject(DW_CONTROL, (int)(s & 0xFF)); }
    public boolean up()       { return (getControlState() & 1) == 1; }
    public boolean down()     { return (getControlState() >> 1 & 1) == 1; }
    public boolean attack()   { return (getControlState() >> 2 & 1) == 1; }
    public boolean strike()   { return (getControlState() >> 3 & 1) == 1; }
    public boolean dismount() { return (getControlState() >> 4 & 1) == 1; }
    private void setStateField(int i, boolean v) {
        byte p = getControlState();
        setControlState(v ? (byte)(p|(1<<i)) : (byte)(p&~(1<<i)));
    }
    public void up(boolean v)       { setStateField(0, v); }
    public void down(boolean v)     { setStateField(1, v); }
    public void attack(boolean v)   { setStateField(2, v); }
    public void strike(boolean v)   { setStateField(3, v); }
    public void dismount(boolean v) { setStateField(4, v); }

    public int  getCommand()      { return dataWatcher.getWatchableObjectInt(DW_COMMAND); }
    public void setCommand(int c) { dataWatcher.updateObject(DW_COMMAND, c); setSitting(c == 1); }

    public float getDragonPitch()        { return Float.intBitsToFloat(dataWatcher.getWatchableObjectInt(DW_DRAGON_PITCH)); }
    public void  setDragonPitch(float p) { dataWatcher.updateObject(DW_DRAGON_PITCH, Float.floatToIntBits(p)); }
    public void  incrementDragonPitch(float p){ setDragonPitch(getDragonPitch() + p); }
    public void  decrementDragonPitch(float p){ setDragonPitch(getDragonPitch() - p); }

    // Shadows EntityTameable.isSitting() — key 16 is the tamed byte
    public boolean isSitting() {
        if (worldObj.isRemote) isSittingLocal = (dataWatcher.getWatchableObjectByte(DW_TAMED) & 1) != 0;
        return isSittingLocal;
    }
    public void setSitting(boolean s) {
        if (!worldObj.isRemote) isSittingLocal = s;
        byte b0 = dataWatcher.getWatchableObjectByte(DW_TAMED);
        dataWatcher.updateObject(DW_TAMED, s ? (byte)(b0|1) : (byte)(b0&-2));
    }

    // ─────────────────────────────────────────────────────────────────────
    // AI — minimal setup; behaviors driven directly in onLivingUpdate (F&A style)
    // ─────────────────────────────────────────────────────────────────────

    protected void initEntityAI() {
        // Task ordering mirrors EntityTroll: swimming, sit, attack-on-collide, wander, watch, look
        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, aiSit = new EntityAISit(this));
        // NOTE: No EntityAIAttackOnCollide - combat is handled inline in EntityFireDragon.onLivingUpdate
        // using getEntityToAttack() (set by EntityAINearestAttackableTarget via targetTasks).
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 100F, 1.0F));
        tasks.addTask(5, new EntityAILookIdle(this));
        // Only hurt-by-target for reactive defense. Proactive targeting is done inline
        // in updateDragonServer(). EntityAINearestAttackableTarget is NOT used because its
        // resetTask() clears entityToAttack every tick when sight-checks fail, which breaks
        // the attack state machine in EntityFireDragon.
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
        // Target players first (non-creative, untamed dragon)
        targetTasks.addTask(4, new EntityAINearestAttackableTarget(
                this, net.minecraft.entity.player.EntityPlayer.class, 0, false));
        // Target passive/neutral mobs (animals, villagers) but NOT hostile mobs
        targetTasks.addTask(5, new EntityAINearestAttackableTarget(
                this, net.minecraft.entity.passive.EntityAnimal.class, 0, false));
        targetTasks.addTask(6, new EntityAINearestAttackableTarget(
                this, net.minecraft.entity.passive.EntityVillager.class, 0, false));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Attributes
    // ─────────────────────────────────────────────────────────────────────

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(64.0D);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0D);
    }

    protected void updateAttributes() {
        prevArmorResLoc = armorResLoc;
        armorResLoc = dragonType.getName() + "|0|0|0|0";
        double healthStep = (maximumHealth - minimumHealth) / 125.0;
        double attackStep = (maximumDamage - minimumDamage) / 125.0;
        double speedStep  = (maximumSpeed  - minimumSpeed)  / 125.0;
        int age = Math.min(getAgeInDays(), 125);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(Math.round(minimumHealth + healthStep * age));
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(Math.round(minimumDamage + attackStep * age));
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(minimumSpeed + speedStep * age);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Multipart hitboxes — mirrors I&F resetParts() geometry, adapted to
    // EntityMultipart (radius, angleYaw, offsetY, sizeX, sizeY, damageMultiplier)
    // ─────────────────────────────────────────────────────────────────────

    public void resetParts(float scale) {
        if (worldObj == null || worldObj.getChunkProvider() == null) return;
        removeParts();
        // Body: at the dragon's actual center, scales exactly with getRenderSize()/3
        // sizeX = width*2, sizeY = height*2 so it covers the full bounding box
        bodyPart          = spawnPart( 0,                0,  0,            scale * 0.78F, scale * 0.6F, 1.0F);
        // Head: forward of center, slightly elevated, large hitbox, 1.5x damage
        headPart          = spawnPart( 1.55F * scale,   0,  0.6F * scale, 0.5F * scale, 0.35F * scale, 1.5F);
        // Neck: between head and body
        neckPart          = spawnPart( 0.85F * scale,   0,  0.7F * scale, 0.5F * scale, 0.2F  * scale, 1.0F);
        // Wings: side-offset, lower damage
        rightWingUpperPart = spawnPart( scale,          90,  0.5F * scale, 0.85F * scale, 0.3F * scale, 0.5F);
        rightWingLowerPart = spawnPart( 1.4F  * scale, 100,  0.3F * scale, 0.85F * scale, 0.2F * scale, 0.5F);
        leftWingUpperPart  = spawnPart( scale,         -90,  0.5F * scale, 0.85F * scale, 0.3F * scale, 0.5F);
        leftWingLowerPart  = spawnPart( 1.4F  * scale, -100, 0.3F * scale, 0.85F * scale, 0.2F * scale, 0.5F);
        // Tail segments: behind center, tail whip = 1.5x at end
        tail1Part          = spawnPart(-0.75F * scale,   0,  0.6F * scale, 0.35F * scale, 0.35F * scale, 1.0F);
        tail2Part          = spawnPart(-1.15F * scale,   0,  0.45F * scale, 0.35F * scale, 0.35F * scale, 1.0F);
        tail3Part          = spawnPart(-1.5F  * scale,   0,  0.35F * scale, 0.35F * scale, 0.35F * scale, 1.0F);
        tail4Part          = spawnPart(-1.95F * scale,   0,  0.25F * scale, 0.45F * scale, 0.3F  * scale, 1.5F);
    }

    private EntityMultipart spawnPart(float radius, float yaw, float offsetY,
                                      float sizeX, float sizeY, float damageMult) {
        // Guard: Schematica and other tools deserialize entities into fake worlds
        // that have no chunk provider. Never attempt to spawn parts in such worlds.
        if (worldObj == null || worldObj.getChunkProvider() == null) return null;

        EntityMultipart part = new EntityMultipart(this, radius, yaw, offsetY, sizeX, sizeY, damageMult);
        worldObj.spawnEntityInWorld(part);
        return part;
    }

    /**
     * Remove all multipart hitboxes.
     * Mirrors EntityDeathWorm.clearSegments() — the only reliable pattern:
     * call setDead() first (stops the part from processing), then
     * removePlayerEntityDangerously() (removes it from the world entity list).
     * Both are required: setDead alone leaves the entity in the list;
     * removePlayerEntityDangerously alone leaves the entity running.
     */
    public void removeParts() {
        EntityMultipart[] all = {headPart, neckPart,
                rightWingUpperPart, rightWingLowerPart,
                leftWingUpperPart,  leftWingLowerPart,
                tail1Part, tail2Part, tail3Part, tail4Part, bodyPart};
        for (EntityMultipart p : all) {
            if (p != null) {
                p.setDead();
                if (!worldObj.isRemote) {
                    worldObj.removePlayerEntityDangerously(p);
                } else {
                    worldObj.removeEntity(p);
                }
            }
        }
        headPart = neckPart = rightWingUpperPart = rightWingLowerPart =
                leftWingUpperPart = leftWingLowerPart =
                        tail1Part = tail2Part = tail3Part = tail4Part = bodyPart = null;
    }

    /**
     * Breaks blocks within the dragon's bounding box when it physically walks/flies
     * through them. Mirrors I&F EntityDragonBase.breakBlock() exactly:
     * - Stage 3+, untamed, mobGriefing on
     * - Hardness ≤ 2.0F for stages ≤3, ≤ 5.0F for stages 4-5
     * - Calls destroyBlock (drops items) — no fire, no transformation
     * Transformation of blocks to chared variants happens only from fire breath
     * (stimulateFire / ATTACK_FLAME), not from physical collision.
     */
    public void breakBlock() {
        if (blockBreakCounter > 0) { --blockBreakCounter; return; }
        blockBreakCounter = 20;

        if (!worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) return;
        if (isTamed()) return; // mirrors I&F: tamed dragons don't break blocks by default

        float hardness = getDragonStage() <= 3 ? 2.0F : 5.0F;
        net.minecraft.util.AxisAlignedBB bb = boundingBox;
        int minX = net.minecraft.util.MathHelper.floor_double(bb.minX) - 1;
        int maxX = net.minecraft.util.MathHelper.floor_double(bb.maxX) + 1;
        int minY = net.minecraft.util.MathHelper.floor_double(bb.minY) + 1;
        int maxY = net.minecraft.util.MathHelper.floor_double(bb.maxY) + 2;
        int minZ = net.minecraft.util.MathHelper.floor_double(bb.minZ) - 1;
        int maxZ = net.minecraft.util.MathHelper.floor_double(bb.maxZ) + 1;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    net.minecraft.block.Block b = worldObj.getBlock(x, y, z);
                    if (b == null || b == net.minecraft.init.Blocks.air) continue;
                    float bh = b.getBlockHardness(worldObj, x, y, z);
                    if (bh < 0 || bh > hardness) continue;
                    if (!b.getMaterial().blocksMovement()) continue;
                    motionX *= 0.6;
                    motionZ *= 0.6;
                    // destroyBlock with random drop chance (mirrors I&F dragonBlockBreakingDropChance)
                    worldObj.func_147480_a(x, y, z, rand.nextFloat() <= 0.25F);
                }
            }
        }
    }

    /**
     * Faithful port of I&F IafDragonDestructionManager.transformBlockFire.
     * meta=1 sets the REVERTS flag in BlockCharedGround.updateTick() so the block
     * reverts to its vanilla equivalent after a random tick (3-in-1 chance per tick).
     */
    protected void transformBlockFire(int x, int y, int z, net.minecraft.block.Block b) {
        // Guard: skip if chared blocks aren't registered yet
        if (com.example.examplemod.packed.ExampleMod.blockCharedGrass == null) return;

        net.minecraft.block.material.Material mat = b.getMaterial();
        net.minecraft.block.Block result = null;

        if (mat == net.minecraft.block.material.Material.grass) {
            result = com.example.examplemod.packed.ExampleMod.blockCharedGrass;
        } else if (b == net.minecraft.init.Blocks.dirt) {
            result = com.example.examplemod.packed.ExampleMod.blockCharedDirt;
        } else if (b == net.minecraft.init.Blocks.gravel) {
            result = com.example.examplemod.packed.ExampleMod.blockCharedGravel;
        } else if (b == net.minecraft.init.Blocks.cobblestone
                || b == net.minecraft.init.Blocks.mossy_cobblestone) {
            result = com.example.examplemod.packed.ExampleMod.blockCharedCobblestone;
        } else if (mat == net.minecraft.block.material.Material.rock
                && b != com.example.examplemod.packed.ExampleMod.blockCharedCobblestone
                && b != com.example.examplemod.packed.ExampleMod.blockCharedStone
                // Exclude sand-adjacent blocks that Et Futurum / other mods convert to glass
                && b != net.minecraft.init.Blocks.sand
                && b != net.minecraft.init.Blocks.sandstone
                && b != net.minecraft.init.Blocks.glass
                && b != net.minecraft.init.Blocks.obsidian) {
            result = com.example.examplemod.packed.ExampleMod.blockCharedStone;
        } else if (mat == net.minecraft.block.material.Material.wood) {
            result = com.example.examplemod.packed.ExampleMod.blockAsh;
        } else if (mat == net.minecraft.block.material.Material.leaves
                || mat == net.minecraft.block.material.Material.plants
                || mat == net.minecraft.block.material.Material.vine) {
            worldObj.setBlock(x, y, z, net.minecraft.init.Blocks.air, 0, 2);
            return;
        }
        // Sand, glass, and anything else not matched: leave untouched

        if (result != null) {
            worldObj.setBlock(x, y, z, result, 1, 2); // meta 1 = REVERTS
            // Place fire on top of newly chared solid surface — mirrors I&F
            if (result != com.example.examplemod.packed.ExampleMod.blockCharedGravel
                    && result != com.example.examplemod.packed.ExampleMod.blockAsh
                    && rand.nextBoolean()
                    && worldObj.isAirBlock(x, y + 1, z)) {
                worldObj.setBlock(x, y + 1, z, net.minecraft.init.Blocks.fire, 0, 2);
            }
        }
    }

    /**
     * Called when the dragon enters its corpse/death-animation state.
     * Removes all non-body parts immediately — the body part is resized to
     * match the full dragon bounding box so clicking still works.
     * Mirrors I&F's approach: only the base hitbox persists during death.
     */
    /**
     * Remove all non-body parts on death (same pattern as removeParts).
     * Body part is kept and resized to cover the full hitbox for interact() clicks.
     */
    public void removeNonBodyParts() {
        EntityMultipart[] nonBody = {headPart, neckPart,
                rightWingUpperPart, rightWingLowerPart,
                leftWingUpperPart,  leftWingLowerPart,
                tail1Part, tail2Part, tail3Part, tail4Part};
        for (EntityMultipart p : nonBody) {
            if (p != null) {
                p.setDead();
                if (!worldObj.isRemote) {
                    worldObj.removePlayerEntityDangerously(p);
                } else {
                    worldObj.removeEntity(p);
                }
            }
        }
        headPart = neckPart = rightWingUpperPart = rightWingLowerPart =
                leftWingUpperPart = leftWingLowerPart =
                        tail1Part = tail2Part = tail3Part = tail4Part = null;
        // Resize body part to cover the full dragon hitbox during death animation
        if (bodyPart != null) {
            float s = getRenderSize() / 3F;
            bodyPart.resize(s * 1.2F, s * 1.0F);
        }
    }

    public void updateParts() {
        if (isDead) return;

        float scale      = getRenderSize() / 3F;
        float yawRad     = (float) Math.toRadians(renderYawOffset);
        // Forward vector (direction dragon faces): (-sinYaw, 0, cosYaw)
        float cosYaw     = (float) Math.cos(yawRad);   // right X component
        float sinYaw     = (float) Math.sin(yawRad);   // right Z component
        // Forward components for head/neck/tail offsets along facing direction
        float fwdX       = -(float) Math.sin(yawRad);  // -sinYaw
        float fwdZ       =  (float) Math.cos(yawRad);  //  cosYaw

        // When model is dead, collapse all parts to ground (Y offset = 0 or small)
        // so parts lie flat with the corpse instead of floating at standing height.
        // When alive, use animated Y offsets that reflect current pose.
        float flyBlend   = isModelDead() ? 0F : Math.max(flyProgress / 20F, hoverProgress / 20F);
        float groundBlend = 1F - flyBlend;

        // Base Y: posY is the entity's feet. Parts sit relative to that.
        double by = posY;

        // Helper: place a part at (forward, side, up) in dragon-local space
        // forward: + = toward head, - = toward tail
        // side: + = dragon's right, - = dragon's left
        // up: height above posY
        //
        // In dragon-local space, forward = (fwdX, 0, fwdZ), right = (cosYaw, 0, sinYaw)
        // (because renderYawOffset=0 faces -Z in MC coords)

        placePart(bodyPart,
                posX,
                by + (isModelDead() ? 0.1F : scale * 0.3F),
                posZ,
                scale * 0.78F, scale * 0.60F);

        // Head — forward of body along facing direction
        float headFwd   = scale * 1.55F;
        float headUp    = isModelDead() ? 0.05F : scale * (0.6F * groundBlend + 1.0F * flyBlend);
        placePart(headPart,
                posX + headFwd * fwdX,
                by + headUp,
                posZ + headFwd * fwdZ,
                scale * 0.5F, scale * 0.35F);

        float neckFwd   = scale * 0.85F;
        float neckUp    = isModelDead() ? 0.05F : scale * (0.7F * groundBlend + 0.9F * flyBlend);
        placePart(neckPart,
                posX + neckFwd * fwdX,
                by + neckUp,
                posZ + neckFwd * fwdZ,
                scale * 0.5F, scale * 0.20F);

        // Wings — lateral, elevated in flight, folded near body when grounded
        // Right vector (perpendicular to forward, pointing dragon's right): (cosYaw, 0, sinYaw)
        // where yawRad = renderYawOffset in radians
        float wingUp    = isModelDead() ? 0.05F : scale * (0.5F * groundBlend + 1.2F * flyBlend);
        float wU = scale * 1.0F;   // lateral distance for upper wing
        float wL = scale * 1.4F;   // lateral distance for lower wing

        placePart(rightWingUpperPart,
                posX + cosYaw * wU, by + wingUp, posZ + sinYaw * wU,
                scale * 0.85F, scale * 0.30F);
        placePart(rightWingLowerPart,
                posX + cosYaw * wL, by + wingUp * 0.8F, posZ + sinYaw * wL,
                scale * 0.85F, scale * 0.20F);
        placePart(leftWingUpperPart,
                posX - cosYaw * wU, by + wingUp, posZ - sinYaw * wU,
                scale * 0.85F, scale * 0.30F);
        placePart(leftWingLowerPart,
                posX - cosYaw * wL, by + wingUp * 0.8F, posZ - sinYaw * wL,
                scale * 0.85F, scale * 0.20F);

        // Tail segments — behind body, descend toward ground
        float[] tailFwds = { -0.75F, -1.15F, -1.50F, -1.95F };
        float[] tailUps  = {  0.60F,  0.45F,  0.35F,  0.25F };
        EntityMultipart[] tails = { tail1Part, tail2Part, tail3Part, tail4Part };
        float[] tailSizes = { 0.35F, 0.35F, 0.35F, 0.45F };
        float[] tailSizesY = { 0.35F, 0.35F, 0.35F, 0.30F };
        for (int i = 0; i < tails.length; i++) {
            float tf = tailFwds[i] * scale;
            float tu = isModelDead() ? 0.05F : tailUps[i] * scale * groundBlend;
            placePart(tails[i],
                    posX + tf * fwdX,
                    by + tu,
                    posZ + tf * fwdZ,
                    tailSizes[i] * scale, tailSizesY[i] * scale);
        }
    }

    /** Move a part to (x, y, z) and resize it, if non-null and alive. */
    private void placePart(EntityMultipart p, double x, double y, double z, float sizeX, float sizeY) {
        if (p == null || p.isDead) return;
        p.resize(sizeX, sizeY);
        p.setLocationAndAngles(x, y, z, rotationYaw, 0F);
        // Run collision immediately with the updated position so it fires this tick
        // even if the world hasn't ticked this part entity yet
        if (!worldObj.isRemote) p.collideWithNearbyEntities();
    }

    @Override
    public net.ilexiconn.llibrary.server.entity.multipart.PartEntity[] getParts() {
        return bodyPart == null ? new net.ilexiconn.llibrary.server.entity.multipart.PartEntity[0]
                : new net.ilexiconn.llibrary.server.entity.multipart.PartEntity[]{
                bodyPart, headPart, neckPart,
                rightWingUpperPart, rightWingLowerPart,
                leftWingUpperPart,  leftWingLowerPart,
                tail1Part, tail2Part, tail3Part, tail4Part};
    }

    /** Attack bounding box — mirrors F&A EntityPrehistoric.getAttackBounds() */
    public AxisAlignedBB getAttackBounds() {
        return boundingBox.expand(getRenderSize() * 0.6F, getRenderSize() * 0.3F, getRenderSize() * 0.6F);
    }

    /** Tail-whip bounding box — behind and to the sides */
    public AxisAlignedBB getTailBounds() {
        float sz = getRenderSize() * 0.8F;
        return boundingBox.expand(sz, sz * 0.4F, sz);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void setDead() {
        removeParts();
        super.setDead();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        prevDragonPitch = getDragonPitch();
        setScaleForAge(true);

        // Ensure parts exist — both sides (mirrors sea serpent segments pattern)
        if (headPart == null && isEntityAlive()) {
            resetParts(getRenderSize() / 3.0F);
        }
        updateParts();

        isOverAir = worldObj.isAirBlock(MathHelper.floor_double(posX),
                MathHelper.floor_double(boundingBox.minY) - 1,
                MathHelper.floor_double(posZ));

        if (isModelDead()) {
            setBreathingFire(false);
            // No gravity or motion on a dead dragon — zeroed in onLivingUpdate before super
        }

        // ── Adult player-controlled flight (hippocampus pattern, inline) ──────
        // Must run server-side only; client sends moveForward/moveStrafing via
        // the standard EntityPlayerSP input packet every tick.
        if (!worldObj.isRemote && riddenByEntity instanceof EntityLivingBase && riddenByEntity.worldObj != null
                && getControllingPassenger() != null && isAdult() && !isModelDead()) {
            EntityLivingBase rider = (EntityLivingBase) riddenByEntity;
            float fwd    = rider.moveForward;
            float strafe = rider.moveStrafing;

            // Match dragon yaw to rider facing — same as hippocampus
            this.rotationYaw     = rider.rotationYaw;
            this.renderYawOffset = rider.rotationYaw;
            this.prevRotationYaw = this.rotationYaw;

            float speed = getFlightSpeedModifier() * 0.35F;

            // Apply horizontal motion from forward/strafe (hippocampus formula)
            float yawRad = this.rotationYaw * (float) Math.PI / 180.0F;
            this.motionX = (-MathHelper.sin(yawRad) * fwd
                    + MathHelper.cos(yawRad) * strafe) * speed;
            this.motionZ = ( MathHelper.cos(yawRad) * fwd
                    + MathHelper.sin(yawRad) * strafe) * speed;

            // Vertical from spacebar (up) / sneak (down)
            if (up())   this.motionY =  0.35D;
            else if (down()) this.motionY = -0.35D;
            else if (isFlying() || isHovering()) this.motionY *= 0.85D;

            // Apply and damp
            moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.9D;
            this.motionZ *= 0.9D;
        }


        // ── Player priority: switch from passive target to nearby player ──────
        if (!worldObj.isRemote && !isTamed() && !isModelDead()) {
            net.minecraft.entity.Entity currentTarget = getEntityToAttack();
            boolean targetingPassive = currentTarget != null
                    && !(currentTarget instanceof net.minecraft.entity.player.EntityPlayer)
                    && !(currentTarget instanceof net.minecraft.entity.monster.IMob);
            if (targetingPassive) {
                @SuppressWarnings("unchecked")
                java.util.List<net.minecraft.entity.player.EntityPlayer> nearbyPlayers =
                        worldObj.getEntitiesWithinAABB(
                                net.minecraft.entity.player.EntityPlayer.class,
                                boundingBox.expand(64.0, 8, 64.0));
                for (net.minecraft.entity.player.EntityPlayer p : nearbyPlayers) {
                    if (!p.capabilities.isCreativeMode && p.isEntityAlive()) {
                        setAttackTarget(p);
                        break;
                    }
                }
            }
        }

        AnimationHandler.INSTANCE.updateAnimations(this);
        if (animationTick > getAnimation().getDuration() && !worldObj.isRemote) animationTick = 0;

        // Baby shoulder riding — purely positional, no mount relationship
        if (getDragonStage() < 2 && shoulderPlayerUUID != null) {
            EntityPlayer sp = worldObj.func_152378_a(shoulderPlayerUUID); // getPlayerByUUID
            if (sp == null || sp.isDead) {
                shoulderPlayerUUID = null;
            } else {
                float angle  = (float)Math.toRadians(sp.renderYawOffset) - (float)Math.PI / 2F;
                double extraX = 0.4 * MathHelper.sin((float)(Math.PI + angle));
                double extraZ = 0.4 * MathHelper.cos(angle);
                double extraY = sp.isSneaking() ? 0.9D : 1.1D;
                setPosition(sp.posX + extraX, sp.posY + extraY, sp.posZ + extraZ);
                rotationYaw = sp.rotationYaw;
                rotationYawHead = sp.rotationYawHead;
                prevRotationYaw = sp.rotationYawHead;
                renderYawOffset = sp.renderYawOffset;
                setSitting(true);
                this.entityToAttack = null;
                setBreathingFire(false);
                motionX = 0; motionY = 0; motionZ = 0;
            }
        }

        // Block destruction — mirrors I&F breakBlock() called each tick server-side
        if (!worldObj.isRemote && !isModelDead() && getDragonStage() >= 3) {
            breakBlock();
        }

        // ── Yaw facing ──────────────────────────────────────────────────────
        // During flight: always face the direction of travel
        if (isFlying() && (Math.abs(motionX) > 0.02 || Math.abs(motionZ) > 0.02)) {
            float motionYaw = (float)(Math.atan2(motionZ, motionX) * 180.0 / Math.PI) - 90.0F;
            float delta = MathHelper.wrapAngleTo180_float(motionYaw - rotationYaw);
            rotationYaw     += delta * 0.15F;
            renderYawOffset  = rotationYaw;
        }
        // When breathing fire: instantly face the target
        if (isBreathingFire() && getEntityToAttack() != null && !worldObj.isRemote) {
            double dx = getEntityToAttack().posX - posX;
            double dz = getEntityToAttack().posZ - posZ;
            float targetYaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            rotationYaw     = targetYaw;
            renderYawOffset = rotationYaw;
        }
    }

    @Override
    public void onLivingUpdate() {
        // Zero horizontal motion so the corpse doesn't slide, but allow gravity
        // (negative motionY) so it falls to the ground rather than hovering.
        if (isModelDead()) {
            motionX = 0;
            motionZ = 0;
            if (motionY > 0) motionY = 0; // prevent upward motion; gravity still applies downward
        }
        super.onLivingUpdate();
        stepHeight = getDragonStage() > 1 ? 1.5F : 1F;

        if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL
                && getEntityToAttack() instanceof EntityPlayer) {
            this.entityToAttack = null;
        }
        if (riddenByEntity != null && isModelDead()) pendingDismount = true;
        // ── F&A skeleton pattern: if model-dead zero ALL motion and return early ──
        // modelDeadProgress must update BEFORE the return so the death pose animates on client.
        if (worldObj.isRemote && isModelDead()) {
            modelDeadProgress = Math.min(modelDeadProgress + 1F, 20F);
            if (Float.isNaN(deathYaw)) {
                deathYaw       = rotationYaw;
                deathRenderYaw = renderYawOffset;
            }
        }
        // Fire deferred setDead() here — safe because onLivingUpdate runs before
        // WorldServer.func_72847_b (entity tracking), not from within interact().
        if (pendingDismount && !worldObj.isRemote) {
            pendingDismount = false;
            if (riddenByEntity != null) riddenByEntity.mountEntity(null);
        }
        if (pendingGrabTarget != null && !worldObj.isRemote) {
            EntityLivingBase grabTarget = pendingGrabTarget;
            pendingGrabTarget = null;
            if (grabTarget.isEntityAlive() && !grabTarget.isDead
                    && grabTarget.ridingEntity == null
                    && riddenByEntity == null) {
                grabTarget.mountEntity(this);
            }
        }
        if (pendingDeath && !worldObj.isRemote) {
            setDead();
            return;
        }
        if (isModelDead()) {
            setHovering(false);
            setFlying(false);
            // Ensure motion stays zero after super (belt-and-suspenders) and suppress velocity packets
            motionX = 0;
            motionY = 0;
            motionZ = 0;
            velocityChanged = false;
            // Decay flyProgress and hoverProgress so the dead pose overrides the flying pose.
            // Without this, a dragon killed in flight keeps flyProgress=20 which fully applies
            // FLYING_POSE (overriding the DEAD pose and freezing wings mid-flap).
            if (worldObj.isRemote) {
                flyProgress   = Math.max(flyProgress   - 1F, 0F);
                hoverProgress = Math.max(hoverProgress - 1F, 0F);
            }
            // Lock facing using snapshotted death yaw so AI/look helpers can't rotate corpse.
            // deathYaw is set in onDeathUpdate at the moment isModelDead() becomes true.
            if (!Float.isNaN(deathYaw)) {
                rotationYaw     = deathYaw;
                renderYawOffset = deathRenderYaw;
                rotationYawHead = deathYaw;
                rotationPitch   = 0F;
            }
            AnimationHandler.INSTANCE.updateAnimations(this);
            return;
        }

        // ── Client: interpolate progress floats ──────────────────────────
        if (worldObj.isRemote) {
            // Progress floats go 0->20 to match transitionTo(cube, target, progress, maxProgress=20).
            // At progress=20/maxProgress=20 the pose is 100% applied.
            sleepProgress      = isSleeping()      ? Math.min(sleepProgress      + 1F, 20F) : Math.max(sleepProgress      - 1F, 0F);
            sitProgress        = isSitting()       ? Math.min(sitProgress        + 1F, 20F) : Math.max(sitProgress        - 1F, 0F);
            hoverProgress      = isHovering()      ? Math.min(hoverProgress      + 1F, 20F) : Math.max(hoverProgress      - 1F, 0F);
            flyProgress        = isFlying()        ? Math.min(flyProgress        + 1F, 20F) : Math.max(flyProgress        - 1F, 0F);
            prevFireBreathProgress = fireBreathProgress;
            fireBreathProgress = isBreathingFire() ? Math.min(fireBreathProgress + 0.5F, 10F) : Math.max(fireBreathProgress - 0.5F, 0F);
            // modelDeadProgress: slower, stays 0->20 for a gradual fall
            modelDeadProgress  = isModelDead()     ? Math.min(modelDeadProgress  + 1F, 20F) : Math.max(modelDeadProgress  - 1F, 0F);
            // fireTicks drives isActuallyBreathingFire() — mirror server logic client-side
            if (isBreathingFire()) { if (fireTicks < 40) fireTicks++; }
            else { if (fireTicks > 0) fireTicks--; }
            // Update leg IK solver so getHeight() returns current terrain offsets
            if (legSolver != null) {
                legSolver.update(this, getRenderSize() * 0.33F);
            }
            updateClientControls();
        }

        // ── Flight gravity counteraction (F&A EntityPrehistoricFlying) ───
        if (!onGround && motionY < 0.0D && (isFlying() || isHovering())) {
            motionY *= 0.6D;
        }
        // ── Fall → flight trigger: if falling several blocks and adult, start flying ──
        if (!worldObj.isRemote && !isFlying() && !isHovering() && !onGround
                && fallDistance > 3.0F && isAdult() && riddenByEntity == null && !isModelDead()) {
            setFlying(true);
            setSleeping(false);
        }

        // ── Walk/flight cycle counters — run both sides (sea serpent pattern) ──
        if (onGround && !isFlying() && !isHovering()) {
            if (walkCycle < 39) walkCycle++; else walkCycle = 0;
        }
        if (isFlying() || isHovering()) {
            if (flightCycle < 58) flightCycle += 2; else flightCycle = 0;
        } else if (isModelDead()) {
            flightCycle = 0;
        }

        // ── Server update ─────────────────────────────────────────────────
        if (!worldObj.isRemote && !isModelDead()) {
            updateDragonServer();
        }

        // ── Flight — exact F&A EntityPrehistoricFlying.onLivingUpdate ────
        if (!worldObj.isRemote) {
            // Gravity counteraction (F&A: motionY * 0.6 when airborne and falling)
            if (!onGround && motionY < 0.0D) {
                motionY *= 0.6D;
            }
            // Random takeoff (F&A: rand.nextInt(400) == 0 && isAdult && onGround)
            if (!isFlying() && !isMovementBlocked() && rand.nextInt(400) == 0
                    && isAdult() && riddenByEntity == null && onGround) {
                setFlying(true);
                setSleeping(false);
            }
            // Auto-land after flying too long on ground (F&A: ticksFlying > 80 && onGround)
            if (ticksFlying > 80 && onGround) {
                setFlying(false);
            }
            // If not flying but has a currentTarget and not on ground -> re-set flying
            if (!isFlying() && currentTarget != null && !onGround) {
                setFlying(true);
            }
            // Steering (F&A: getEntityToAttack()==null -> flyAround, else flyTowardsTarget)
            if (isFlying() && getEntityToAttack() == null) {
                flyAround();
                ticksFlying++;
            } else if (getEntityToAttack() != null) {
                flyTowardsTarget();
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // F&A-style flight (EntityPrehistoricFlying pattern)
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Steers toward currentTarget using direct motion manipulation.
     * Exact math from F&A EntityPrehistoricFlying.flyTowardsTarget().
     */
    /**
     * Steers toward currentTarget — exact copy of F&A EntityPrehistoricFlying.flyTowardsTarget().
     * When attack target is set, currentTarget is updated to track it each tick.
     */
    public void flyTowardsTarget() {
        // Always refresh currentTarget from attack target (F&A DinoAIFindAirTarget sets it,
        // here we do it inline since we have no separate AI task for this)
        if (getEntityToAttack() instanceof EntityLivingBase) {
            EntityLivingBase atk = (EntityLivingBase) getEntityToAttack();
            currentTarget = new ChunkCoordinates(
                    MathHelper.floor_double(atk.posX),
                    MathHelper.floor_double(atk.posY),
                    MathHelper.floor_double(atk.posZ));
        }
        if (currentTarget != null && isTargetInAir()
                && isFlying()
                && getDistanceSquaredVec(Vec3.createVectorHelper(currentTarget.posX, posY, currentTarget.posZ)) > 3) {
            double tx = currentTarget.posX + 0.5D - posX;
            double ty = Math.min(currentTarget.posY, 250) + 1D - posY;
            double tz = currentTarget.posZ + 0.5D - posZ;
            double flySpeed = getFlySpeed();
            motionX += (Math.signum(tx) * 0.5D - motionX) * 0.100000000372529D * flySpeed;
            motionY += (Math.signum(ty) * 0.5D - motionY) * 0.100000000372529D * flySpeed;
            motionZ += (Math.signum(tz) * 0.5D - motionZ) * 0.100000000372529D * flySpeed;
            float angle    = (float)(Math.atan2(motionZ, motionX) * 180.0D / Math.PI) - 90.0F;
            float rotation = MathHelper.wrapAngleTo180_float(angle - rotationYaw);
            moveForward    = 0.5F;
            rotationYaw   += rotation;
            renderYawOffset = rotationYaw;
            isAirBorne = true;
        } else if (getEntityToAttack() == null) {
            currentTarget = null;
        }
    }

    /** Wanders in air when no attack target — F&A flyAround() pattern */
    public void flyAround() {
        if (currentTarget != null) {
            if (!isTargetInAir()
                    || getDistance(currentTarget.posX, currentTarget.posY, currentTarget.posZ) < 3F
                    || ticksFlying > 6000) {
                currentTarget = null;
            }
            flyTowardsTarget();
        }
        // Land when we've been flying too long (F&A: ticksFlying > 80 && onGround)
        if (ticksFlying > 80 && onGround) {
            setFlying(false);
            ticksFlying = 0;
        }
    }

    private boolean isTargetInAir() {
        return currentTarget != null
                && worldObj.getBlock(currentTarget.posX, currentTarget.posY, currentTarget.posZ).getMaterial() == Material.air
                && worldObj.getBlock(currentTarget.posX, currentTarget.posY + 1, currentTarget.posZ).getMaterial() == Material.air;
    }

    private float getDistanceSquaredVec(Vec3 vec) {
        float fx = (float)(posX - vec.xCoord), fy = (float)(posY - vec.yCoord), fz = (float)(posZ - vec.zCoord);
        return fx*fx + fy*fy + fz*fz;
    }

    protected double getFlySpeed() { return 1.5D * (getDragonStage() / 3.0D); }

    // ─────────────────────────────────────────────────────────────────────
    // Server update — inlined from I&F IafDragonLogic, using F&A style
    // ─────────────────────────────────────────────────────────────────────

    protected void updateDragonServer() {
        EntityPlayer ridingPlayer = getRidingPlayer();

        // ── Rider controls ────────────────────────────────────────────────
        if (ridingPlayer != null) {
            if (up()) {
                if (isFlying() || isHovering() || !onGround) motionY += 0.04D;
                else spacebarTicks += 2;
            }
            if (down()) motionY -= 0.04D;
            else if (isFlying() || isHovering()) {
                if (motionY < 0) { motionY *= 0.6D; if (motionY > -0.02D) motionY = 0; }
            }
            if (attack() && getDragonStage() > 1) {
                setBreathingFire(true);
                riderShootFire(ridingPlayer);
                fireStopTicks = 10;
            }
            if (ridingPlayer.isSneaking()) pendingDismount = true;
        }

        if (spacebarTicks > 0) spacebarTicks--;
        if (spacebarTicks > 4 && ridingPlayer != null && !isFlying() && !isHovering()) {
            setHovering(true); setSleeping(false); flyTicks = 0;
        }
        if (dismount() && ridingPlayer != null && (isFlying() || isHovering())) {
            motionY -= 0.4D; setFlying(false); setHovering(false);
        }

        // ── Dragon pitch ──────────────────────────────────────────────────
        if (isOverAir && !isRiding()) {
            double yd = prevPosY - posY;
            float pd = (float)((Math.abs(motionX) + Math.abs(motionZ)) * 6F);
            if (!isHovering()) incrementDragonPitch((float) yd * 10);
            setDragonPitch(MathHelper.clamp_float(getDragonPitch(), -60F, 40F));
            if (getDragonPitch() >  2F) decrementDragonPitch(pd * Math.abs(getDragonPitch()) / 90F);
            if (getDragonPitch() < -2F) incrementDragonPitch(pd * Math.abs(getDragonPitch()) / 90F);
            if (getDragonPitch() >  2F) decrementDragonPitch(1F);
            else if (getDragonPitch() < -2F) incrementDragonPitch(1F);
        } else {
            setDragonPitch(0F);
        }

        // ── Auto sleep ────────────────────────────────────────────────────
        if (!isSleeping() && !worldObj.isDaytime() && getPassengers().isEmpty()
                && !isInWater() && onGround && !isFlying() && !isHovering()
                && getEntityToAttack() == null && !lookingForRoostAIFlag) {
            setSleeping(true);
        }
        if (isSleeping() && (isFlying() || isHovering() || isInWater() || worldObj.isDaytime()
                || getEntityToAttack() != null || !getPassengers().isEmpty())) {
            setSleeping(false);
        }
        if (isSitting() && ridingPlayer != null) setSitting(false);

        // ── Hover / fly transition (F&A EntityPrehistoricFlying.onLivingUpdate) ──
        if (isFlying()) {
            flyTicks++; ticksFlying++;
        } else {
            if (flyTicks > 0) flyTicks--;
            ticksFlying = 0;
        }

        // Hover -> fly escalation (F&A: 40 ticks hover then fly)
        if (isHovering()) {
            hoverTicks++;
            setSleeping(false);
            if (!onGround && motionY < 0) { motionY *= 0.6D; }
            if (hoverTicks > 40 && !isChild()) {
                setFlying(true); setHovering(false); hoverTicks = 0; flyTicks = 0;
            }
        } else {
            hoverTicks = 0;
        }

        // Land trigger
        if (!isOverAir && (isFlying() || isHovering()) && doesWantToLand()) {
            setFlying(false); setHovering(false);
        }

        // Auto-trigger flight to reach a target above us
        if (!isOverAir && getNavigator().noPath()
                && getEntityToAttack() != null
                && getEntityToAttack().posY - 3 > posY
                && rand.nextInt(15) == 0
                && canMove() && !isHovering() && !isFlying()) {
            setHovering(true); setSleeping(false); flyTicks = 0;
        }

        // Random flight when idle (F&A: rand.nextInt(400))
        if (!isFlying() && !isMovementBlocked() && rand.nextInt(400) == 0
                && isAdult() && riddenByEntity == null && onGround) {
            setFlying(true); setSleeping(false);
        }

        // When flying with a target, set flight target to attack entity
        if (isFlying() && getEntityToAttack() != null && currentTarget == null) {
            EntityLivingBase t = (EntityLivingBase) getEntityToAttack();
            currentTarget = new ChunkCoordinates(
                    MathHelper.floor_double(t.posX),
                    MathHelper.floor_double(t.posY + 2),
                    MathHelper.floor_double(t.posZ));
        }

        // ── Fire ticks ────────────────────────────────────────────────────
        if (fireStopTicks > 0) { fireStopTicks--; if (fireStopTicks == 0) setBreathingFire(false); }
        if (isBreathingFire()) fireTicks++; else if (fireTicks > 0) fireTicks--;

        // ── Wing flap sound — I&F EntityHippogryph / EntityDragonBase pattern ──
        // Every 20 ticks while flying or hovering over air.
        // Uses vanilla ender dragon wings sound (1.7.10 equivalent of SoundEvents.ENTITY_ENDERDRAGON_FLAP).
        // Volume scales with dragon stage; pitch is randomised slightly for variation.
        if ((isFlying() || isHovering()) && ticksExisted % 20 == 0 && isOverAir) {
            float flapVolume = getSoundVolume() * (getDragonStage() * 0.5F);
            float flapPitch  = 0.6F + rand.nextFloat() * 0.6F * getSoundPitch();
            worldObj.playSoundAtEntity(this, "mob.enderdragon.wings", flapVolume, flapPitch);
        }

        updateBurnTarget();
        checkPlayerTooClose();

        // ── Inline targeting — DeathWorm pattern, no AI class ─────────────
        // Run every 20 ticks; only search if we have no current target
        if (ticksExisted % 20 == 0 && getEntityToAttack() == null && !isSleeping() && !isSitting()) {
            double searchRange = getEntityAttribute(SharedMonsterAttributes.followRange).getAttributeValue();
            // Use full followRange on Y axis so flying dragon spots players below/above
            AxisAlignedBB searchBox = boundingBox.expand(searchRange, searchRange, searchRange);

            @SuppressWarnings("unchecked")
            java.util.List<EntityLivingBase> candidates =
                    worldObj.getEntitiesWithinAABB(EntityLivingBase.class, searchBox);

            double closestPlayerDist = Double.MAX_VALUE;
            double closestOtherDist  = Double.MAX_VALUE;
            EntityLivingBase closestPlayer = null;
            EntityLivingBase closestOther  = null;

            for (EntityLivingBase candidate : candidates) {
                if (candidate == this || candidate.isDead) continue;
                if (candidate.getClass() == this.getClass()) continue;

                if (candidate instanceof EntityPlayer) {
                    EntityPlayer p = (EntityPlayer) candidate;
                    if (p.capabilities.isCreativeMode) continue;
                    if (isTamed()) continue;  // tamed: owner-hurt tasks handle player targeting
                    double dist = getDistanceSqToEntity(p);
                    // Only target if direct LOS exists (no wall between dragon and player)
                    if (dist < closestPlayerDist
                            && canEntityBeSeen(p)) {
                        closestPlayerDist = dist; closestPlayer = p;
                    }
                } else {
                    if (isOwner(candidate)) continue;
                    if (candidate instanceof net.minecraft.entity.passive.EntityTameable) {
                        net.minecraft.entity.passive.EntityTameable pet =
                                (net.minecraft.entity.passive.EntityTameable) candidate;
                        if (getOwner() != null && pet.getOwner() != null
                                && getOwner().equals(pet.getOwner())) continue;
                    }
                    if (isTamed() && getCommand() == 1) continue;
                    if (candidate.width > width * 1.5F) continue;
                    double dist = getDistanceSqToEntity(candidate);
                    if (dist < closestOtherDist
                            && canEntityBeSeen(candidate)) {
                        closestOtherDist = dist; closestOther = candidate;
                    }
                }
            }
            // Players always take priority over mobs
            EntityLivingBase closest = closestPlayer != null ? closestPlayer : closestOther;

            if (closest != null) {

                this.entityToAttack = closest;
            }
        }

        // Clear stale target (dead or gone)
        if (getEntityToAttack() != null && (!getEntityToAttack().isEntityAlive() || getEntityToAttack().isDead)) {
            this.entityToAttack = null;
        }
    }

    protected void updateBurnTarget() {}

    private void checkPlayerTooClose() {
        double r = boundingBox.getAverageEdgeLength() * 3;
        EntityPlayer player = worldObj.getClosestPlayerToEntity(this, r);
        if (isSleeping() && player != null && !isOwner(player) && !player.capabilities.isCreativeMode) {
            setSleeping(false); setSitting(false); this.entityToAttack = player;
        }
    }

    @Override
    protected boolean isMovementBlocked() {
        StoneEntityProperties p = EntityPropertiesHandler.INSTANCE.getProperties(this, StoneEntityProperties.class);
        return p != null && p.isStone;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Block breaking
    // ─────────────────────────────────────────────────────────────────────

    // ─────────────────────────────────────────────────────────────────────
    // Combat — F&A style: check getAttackBounds().intersectsWith() inline
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Primary melee attack. Called by DinoAIAttackOnCollide equivalent in updateDragonServer,
     * and also directly from subclasses in onLivingUpdate.
     *
     * Pattern: F&A EntityTyrannosaurus.attackEntityAsMob()
     *  - If bounds intersect and no animation playing -> start ATTACK_ANIMATION
     *  - At tick 12 of attack animation -> deal damage
     */
    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (isTackling() || isModelDead()) return false;
        if (!getAttackBounds().intersectsWith(entity.boundingBox)) return false;

        if (getAnimation() == IAnimatedEntity.NO_ANIMATION || getAnimation() == null) {
            setAnimation(ANIMATION_BITE);
            return false;
        }
        if (getAnimation() == ANIMATION_BITE && getAnimationTick() == 12) {
            getLookHelper().setLookPositionWithEntity((EntityLivingBase) entity, 30F, 30F);
            boolean hit = entity.attackEntityFrom(DamageSource.causeMobDamage(this),
                    (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
            if (hit) {
                net.minecraft.enchantment.EnchantmentHelper.func_151384_a(this, entity);
                entity.motionY += 0.2D;
            }
            return hit;
        }
        return false;
    }

    /** Tail whip — F&A EntityAnkylosaurus pattern, used when facing away from target */
    protected boolean performTailWhip(Entity entity) {
        if (!getTailBounds().intersectsWith(entity.boundingBox)) return false;
        if (getAnimation() == IAnimatedEntity.NO_ANIMATION || getAnimation() == null) {
            setAnimation(ANIMATION_TAILWHACK);
            return false;
        }
        if (getAnimation() == ANIMATION_TAILWHACK && getAnimationTick() > 15) {
            boolean hit = entity.attackEntityFrom(DamageSource.causeMobDamage(this),
                    (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue() * 1.5F);
            if (hit) { entity.motionY += 0.4D; knockbackEntity(entity, 2F, 0.1F); }
            return hit;
        }
        return false;
    }

    /**
     * Attempt to grab and shake a small target.
     * All grab conditions consolidated here so subclasses just call tryGrabPrey().
     * Guards:
     *  - target must be narrower than half the dragon's width
     *  - dragon must not already have a rider
     *  - dragon must be at least stage 2 (too small to grab as a hatchling)
     *  - target must not be another dragon
     *  - no animation must be playing (don't interrupt a bite or tailwhip)
     * Called from ATTACK_IDLE in subclasses; rand check belongs at the call site.
     */
    protected void tryGrabPrey(EntityLivingBase target) {
        if (this.bodyPart != null &&   target.width >= this.bodyPart.width * 0.5F) return;
        if (riddenByEntity != null) return;
        if (getDragonStage() < 2) return;
        if (target instanceof EntityDragonBase) return;
        if (getAnimation() != IAnimatedEntity.NO_ANIMATION && getAnimation() != null) return;
        setAnimation(ANIMATION_SHAKEPREY);
        pendingGrabTarget = target;
    }

    private void knockbackEntity(Entity entity, float strength, float angle) {
        double dx = entity.posX - posX, dz = entity.posZ - posZ;
        double dist = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (dist > 0) {
            entity.motionX += (dx / dist) * strength;
            entity.motionZ += (dz / dist) * strength;
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource dmg, float damage) {
        if (isModelDead()) return false;
        // Fire dragon is immune to all fire and lava damage (isImmuneToFire=true in ctor
        // handles setFire, but DamageSource.inFire/lava/hotFloor must be blocked explicitly)
        if (isFireImmune(dmg)) return false;
        if (dmg.getDamageType().contains("arrow")) return false;
        if (dmg == DamageSource.inWall || dmg == DamageSource.fallingBlock) return false;
        if (isBeingRidden() && dmg.getEntity() != null && getControllingPassenger() != null
                && dmg.getEntity() == getControllingPassenger()) return false;
        if (damage > 0 && isSleeping()) {
            setSleeping(false);
            if (!isTamed() && dmg.getEntity() instanceof EntityPlayer) this.entityToAttack = dmg.getEntity();
        }
        // Retaliate against any attacker, including hostile mobs
        if (!worldObj.isRemote && !isTamed() && damage > 0
                && dmg.getEntity() instanceof EntityLivingBase
                && dmg.getEntity() != getEntityToAttack()) {
            EntityLivingBase attacker = (EntityLivingBase) dmg.getEntity();
            if (!isOwner(attacker)) {
                this.entityToAttack = attacker;
            }
        }
        // Flee-or-retaliate when hit at close range
        if (!worldObj.isRemote && !isTamed() && damage > 0 && !isModelDead()) {
            EntityLivingBase attacker = dmg.getEntity() instanceof EntityLivingBase
                    ? (EntityLivingBase) dmg.getEntity() : null;
            boolean hitCloseRange = attacker != null
                    && getDistanceToEntity(attacker) < 6 + getRenderSize();
            if (hitCloseRange) {
                onHitCloseRange(attacker);
            }
        }
        if (!worldObj.isRemote && dmg.getEntity() != null && getRNG().nextInt(4) == 0) roar();
        return super.attackEntityFrom(dmg, damage);
    }


    /**
     * Called server-side when hit by an entity within melee range.
     * Subclasses override to flee/switch to breath/melee.
     * Default: no special behaviour.
     */
    protected void onHitCloseRange(EntityLivingBase attacker) {}

    // ─────────────────────────────────────────────────────────────────────
    // Roar
    // ─────────────────────────────────────────────────────────────────────

    public void roar() {
        if (EntityGorgon.isStoneMob(this)) return;
        Animation roarAnim = rand.nextBoolean() ? ANIMATION_EPIC_ROAR : ANIMATION_ROAR;
        if (getAnimation() != roarAnim) {
            setAnimation(roarAnim);
            worldObj.playSoundAtEntity(this, getRoarSound(), getSoundVolume() + 2, getSoundPitch());
        }
        if (getDragonStage() > 3) {
            int size = (getDragonStage()-3)*30;
            @SuppressWarnings("unchecked")
            List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(size,size,size));
            for (Entity entity : entities) {
                if (entity instanceof EntityLivingBase) {
                    EntityLivingBase living = (EntityLivingBase) entity;
                    int dur = size * (roarAnim == ANIMATION_EPIC_ROAR ? 50 : 30);
                    if (isOwner(living))
                        living.addPotionEffect(new PotionEffect(Potion.damageBoost.id, dur));
                    else living.addPotionEffect(new PotionEffect(Potion.weakness.id, dur));
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Death update
    // ─────────────────────────────────────────────────────────────────────

    @Override
    /**
     * I&F death pattern adapted for 1.7.10:
     * - Immediately set isModelDead and spawn XP on first tick
     * - Keep deathTime=0 to prevent vanilla from calling setDead (we manage death ourselves)
     * - Entity stays ticking so modelDeadProgress animates (the dragon falls and lies still)
     * - Player right-clicks the corpse to advance deathStage and loot drops (interact() handles this)
     * - When deathStage reaches ageInDays/5 the entity finally calls setDead()
     * - If the dragon is young (ageInDays/5 == 0) just die immediately
     */
    protected void onDeathUpdate() {
        // Keep deathTime=0 so vanilla EntityLivingBase.onDeathUpdate never fires setDead for us
        deathTime = 0;
        if (!isModelDead()) {
            // First death tick: drop XP, set model dead flag
            if (!worldObj.isRemote && recentlyHit > 0) {
                int xp = getExperiencePoints(attackingPlayer);
                while (xp > 0) {
                    int split = EntityXPOrb.getXPSplit(xp); xp -= split;
                    worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj, posX, posY, posZ, split));
                }
            }
            setModelDead(true);
            // Snapshot yaw at the moment of death so corpse stays facing that direction
            deathYaw       = rotationYaw;
            deathRenderYaw = renderYawOffset;
            // Spawn death explosion particles
            if (worldObj.isRemote) {
                for (int k = 0; k < 20; k++) {
                    worldObj.spawnParticle("largeexplode",
                            posX + (rand.nextFloat() * width * 2F) - width,
                            posY + rand.nextFloat() * height,
                            posZ + (rand.nextFloat() * width * 2F) - width,
                            rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02);
                }
            }
        }
        // Fall to ground while dead — small gravity nudge so corpse settles
        if (!onGround && !worldObj.isRemote) {
            motionY -= 0.05D;
        }
        // No deathStage advancement here — player right-clicks the corpse in interact()
        // Stage 0 with ageInDays==0 means instant death (baby dragon, no loot)
        int lastDeathStage = getAgeInDays() / 5;
        if (lastDeathStage == 0) {
            setDead();
        }
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        switch (getDragonStage()) {
            case 2: return 20; case 3: return 150; case 4: return 300; case 5: return 650;
            default: return 5;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scale / growth
    // ─────────────────────────────────────────────────────────────────────

    public void setScaleForAge(boolean par1) {
        float renderSize = getRenderSize();
        float scale = Math.min(renderSize * 0.35F, 7F);
        float prev = width;
        setSize(scale * 0.78F, scale * 1.2F);
        if (width > prev && !worldObj.isRemote) setPosition(posX, posY, posZ);
        // Re-create parts only when scale actually changes (mirrors sea serpent pattern)
        if (renderSize != lastScale) {
            lastScale = renderSize;
            resetParts(renderSize / 3.0F);
        }
    }

    public float getRenderSize() {
        if (growth_stages == null) return 3F;
        int stage = getDragonStage();
        float[] r = growth_stages[stage-1];
        float step = (r[1]-r[0]) / 25F;
        int af = stage > 1 ? getAgeInDays() - (25*(stage-1)) : getAgeInDays();
        return r[0] + step * MathHelper.clamp_int(af, 0, 25);
    }

    public int getDragonStage() {
        int a = getAgeInDays();
        if (a >= 100) return 5; if (a >= 75) return 4;
        if (a >= 50)  return 3; if (a >= 25) return 2; return 1;
    }

    public boolean isAdult() { return getDragonStage() >= 4; }
    public boolean isTeen()  { return getDragonStage() == 3; }
    @Override
    public boolean isChild() { return getDragonStage() < 2; }

    public void growDragon(int days) {
        if (isAgingDisabled()) return;
        setAgeInDays(getAgeInDays() + days);
        setScaleForAge(false);
        updateAttributes();
    }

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
        setSleeping(false); updateAttributes();
        heal((float)(minimumHealth + (maximumHealth-minimumHealth)/125.0 * age));
        usingGroundAttack = true; setHunger(50);
        return data;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Fall
    // ─────────────────────────────────────────────────────────────────────

    @Override
    protected void fall(float distance) {
        if (getDragonStage() <= 2) super.fall(distance);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Movement helpers
    // ─────────────────────────────────────────────────────────────────────

    public boolean doesWantToLand() {
        return flyTicks > 6000 || down() || (flyTicks > 40 && flyProgress == 0);
    }

    /**
     * Prey held in the dragon's mouth should not render in sitting pose.
     * Mirrors I&F EntityDragonBase — returns false when ANIMATION_SHAKEPREY is playing.
     */
    @Override
    public boolean shouldRiderSit() {
        return getAnimation() != ANIMATION_SHAKEPREY;
    }

    public boolean canMove() {
        if (isMovementBlocked()) return false;
        return !isSitting() && !isSleeping() && getControllingPassenger() == null
                && !isModelDead() && sleepProgress == 0 && getAnimation() != ANIMATION_SHAKEPREY;
    }

    public boolean isActuallyBreathingFire() { return fireTicks > 5 && isBreathingFire(); }

    public boolean isPlayingAttackAnimation() {
        return getAnimation() == ANIMATION_BITE || getAnimation() == ANIMATION_SHAKEPREY
                || getAnimation() == ANIMATION_WINGBLAST || getAnimation() == ANIMATION_TAILWHACK;
    }

    public void randomizeAttacks() {
        airAttack    = DragonAIAttacks.Air.values()[getRNG().nextInt(DragonAIAttacks.Air.values().length)];
        groundAttack = DragonAIAttacks.Ground.values()[getRNG().nextInt(DragonAIAttacks.Ground.values().length)];
    }

    // ─────────────────────────────────────────────────────────────────────
    // Riding
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Position passengers — exact port of I&F EntityDragonBase.updatePassenger().
     *
     * Two cases:
     *  1. Controlling rider (owner on saddle): placed at getRiderPosition()
     *  2. Grabbed prey (ANIMATION_SHAKEPREY): placed at head with shaking sine math
     *     from I&F updatePreyInMouth(), damage at tick 55, dismount at tick 65.
     *
     * Sarcosuchus pattern: victim.setPosition(x, y, z) each tick while mounted,
     * damage every 20 ticks, dismount when dead or animation ends.
     */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity == null) return;

        // ── Adult: controlling rider on top of torso ──
        if (getControllingPassenger() != null && riddenByEntity == getControllingPassenger()) {
            if (isModelDead()) { pendingDismount = true; return; }
            renderYawOffset = rotationYaw;
            rotationYaw     = riddenByEntity.rotationYaw;
            Vec3 riderPos   = getRiderPosition();
            riddenByEntity.setPosition(riderPos.xCoord,
                    riderPos.yCoord + riddenByEntity.height, riderPos.zCoord);
            return;
        }

        // ── Adult non-controlling passenger or prey in mouth ──
        // Faithful port of I&F EntityDragonBase.updatePreyInMouth().
        // Key rules (from the original and cyclops port pattern):
        //  - setAnimation every tick to keep the shake animation running
        //  - damage fires at tick > 55 but position is still updated that same tick
        //  - pendingDismount defers the mountEntity(null) call to next tick (crash fix)
        //  - never return early before setPosition — prey must always be placed
        if (getAnimation() == ANIMATION_SHAKEPREY || riddenByEntity != null && getAnimation() != IAnimatedEntity.NO_ANIMATION) {
            // Keep animation alive every tick
            setAnimation(ANIMATION_SHAKEPREY);

            // Damage + deferred dismount at tick 55 — position update still runs below
            if (getAnimationTick() > 55 && riddenByEntity != null) {
                float dmg = riddenByEntity instanceof EntityPlayer ? 17F
                        : (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue() * 4F;
                riddenByEntity.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
                pendingDismount = true; // deferred — avoids NPE in updateRidden (same frame)
            }

            // Position: anchor to headPart world position, apply I&F shake as a delta.
            //
            // I&F 1.12.2 computes prey position from posX/Y/Z (entity centre in 1.12).
            // In 1.7.10 posY = feet, so the I&F Y formula lands too low.
            // Fix: use headPart.posX/Y/Z (always correct world position) as the anchor,
            // then apply the shake as the DELTA the original angle modulation produces.
            //
            // The lateral shake delta is computed by differencing the I&F position formula
            // at modTick1=0 (neutral) vs modTick1=current (shaken). That delta is then
            // added to headPart, giving the correct head-space shake in 1.7.10 coords.
            if (riddenByEntity != null && headPart != null) {
                renderYawOffset = rotationYaw;
                float modTick0 = getAnimationTick() - 25;
                float modTick1 = (getAnimationTick() > 25 && getAnimationTick() < 55)
                        ? 8 * MathHelper.clamp_float(MathHelper.sin((float)(Math.PI + modTick0 * 0.25F)), -0.8F, 0.8F)
                        : 0;
                float scale  = getRenderSize() / 3F;
                float radius = 0.75F * (0.6F * scale) * -3F; // same as I&F
                // Neutral angle (no shake) and shaken angle
                float baseAngle  = (0.01745329251F * renderYawOffset) + 3.15F;
                float shakeAngle = baseAngle + (modTick1 * 2F) * 0.015F;
                // Delta between shaken and neutral gives pure lateral displacement
                double dxShake = radius * MathHelper.sin((float)(Math.PI + shakeAngle))
                        - radius * MathHelper.sin((float)(Math.PI + baseAngle));
                double dzShake = radius * MathHelper.cos(shakeAngle)
                        - radius * MathHelper.cos(baseAngle);
                riddenByEntity.setPosition(
                        headPart.posX + dxShake,
                        headPart.posY,
                        headPart.posZ + dzShake);
            }
        } else {
            // Non-controlling rider (no saddle) — keep them on the dragon at rider position,
            // they just can't steer. Don't dismount them.
            if (riddenByEntity != null && !isModelDead()) {
                Vec3 riderPos = getRiderPosition();
                riddenByEntity.setPosition(riderPos.xCoord,
                        riderPos.yCoord + riddenByEntity.height, riderPos.zCoord);
            } else if (riddenByEntity != null) {
                pendingDismount = true;
            }
        }
    }

    @Override
    public void updateRidden() {
        // Guard against partially-loaded ridingEntity (NBT restore race on world load)
        if (isRiding() && ridingEntity != null && ridingEntity.worldObj == null) {
            mountEntity(null);  // detach from invalid entity
            return;
        }
        super.updateRidden();
        if (isRiding() && ridingEntity != null && ridingEntity.isDead) mountEntity(null);
        else if (isRiding()) { motionX = 0D; motionY = 0D; motionZ = 0D; }
    }

    @Nullable
    /** Returns true if a saddle is in slot 0 of the dragon inventory. */
    public boolean hasSaddle() {
        if (dragonInventory == null) return false;
        ItemStack s = dragonInventory.getStackInSlot(0);
        return s != null && s.getItem() == net.minecraft.init.Items.saddle;
    }

    public Entity getControllingPassenger() {
        if (riddenByEntity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) riddenByEntity;
            // Adult dragons require a saddle (slot 0) for the rider to control direction
            if (isTamed() && isOwner(player) && getEntityToAttack() != player
                    && isAdult() && hasSaddle()) return player;
        }
        return null;
    }

    public boolean isBeingRidden() { return riddenByEntity != null; }

    @SuppressWarnings("unchecked")
    public List<Entity> getPassengers() {
        if (riddenByEntity == null) return java.util.Collections.emptyList();
        return java.util.Collections.singletonList(riddenByEntity);
    }

    @Nullable
    public EntityPlayer getRidingPlayer() {
        Entity ctrl = getControllingPassenger();
        return ctrl instanceof EntityPlayer ? (EntityPlayer) ctrl : null;
    }

    public boolean isRidingPlayer(EntityPlayer player) {
        EntityPlayer rp = getRidingPlayer();
        return rp != null && player != null && rp.getUniqueID().equals(player.getUniqueID());
    }

    // ─────────────────────────────────────────────────────────────────────
    // Position / head helpers
    // ─────────────────────────────────────────────────────────────────────

    public net.minecraft.util.Vec3 getHeadPosition() {

        return net.minecraft.util.Vec3.createVectorHelper(this.headPart.posX, this.headPart.posY, this.headPart.posZ);
    }


    /**
     * Returns the world position the controlling rider should sit at.
     * Faithful port of I&F EntityDragonBase.getRiderPosition() including
     * dynamic pitch adjustment so the rider tracks the dragon's body
     * as it pitches up/down during flight.
     */
    public Vec3 getRiderPosition() {
        float sitProg   = sitProgress        * 0.015F;
        float deadProg  = modelDeadProgress  * -0.02F;
        float hoverProg = hoverProgress      * 0.03F;
        float flyProg   = flyProgress        * 0.01F;
        // Extra height for large stage-5 adults
        float extraAgeScale = (Math.max(0, getAgeInDays() - 75) / 75F) * 1.65F;
        // Pitch adjustments — mirror I&F getDragonPitch() using rotationPitch
        float pitchX = 0;
        float pitchY = 0;
        float dragonPitch = rotationPitch; // 1.7.10: rotationPitch, synced to client
        if (dragonPitch > 0) {             // pitching down
            pitchX = Math.min(dragonPitch / 90F, 0.3F);
            pitchY = -(dragonPitch / 90F) * 2F;
        }
        if (dragonPitch < 0) {             // pitching up
            pitchY = (dragonPitch / 90F) * 0.1F;
            pitchX = Math.max(dragonPitch / 90F, -0.7F);
        }
        float xzMod    = (0.15F + pitchX) * getRenderSize() + extraAgeScale;
        float headPosX = (float)(posX + xzMod * Math.cos((rotationYaw + 90) * Math.PI / 180));
        float headPosY = (float)(posY + (0.7F + sitProg + hoverProg + deadProg + flyProg + pitchY)
                * getRenderSize() * 0.3F + extraAgeScale);
        float headPosZ = (float)(posZ + xzMod * Math.sin((rotationYaw + 90) * Math.PI / 180));
        return Vec3.createVectorHelper(headPosX, headPosY, headPosZ);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Raytrace
    // ─────────────────────────────────────────────────────────────────────

    public boolean canPositionBeSeen(double x, double y, double z) {
        return worldObj.rayTraceBlocks(Vec3.createVectorHelper(posX, posY+getEyeHeight(), posZ),
                Vec3.createVectorHelper(x, y, z)) == null;
    }

    public boolean isDirectPathBetweenPoints(Vec3 vec1, Vec3 vec2) {
        MovingObjectPosition mop = worldObj.rayTraceBlocks(vec1,
                Vec3.createVectorHelper(vec2.xCoord, vec2.yCoord+height*0.5D, vec2.zCoord));
        return mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Interact
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack stack = player.getHeldItem();
        if (isModelDead()) {
            int last = Math.max(1, getAgeInDays() / 5);
            ItemStack held = player.getHeldItem();

            if (getDeathStage() < last && !worldObj.isRemote) {
                int stage = getDeathStage();

                // ── Glass bottle: collect blood (only while flesh present, stage < last/2) ──
                // Mirrors I&F: stack.getItem() == Items.GLASS_BOTTLE && stage < lastDeathStage/2
                if (held != null && held.getItem() == net.minecraft.init.Items.glass_bottle
                        && stage < last / 2 && getBloodItem() != null) {
                    if (!player.capabilities.isCreativeMode) {
                        held.stackSize--;
                        if (held.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
                    }
                    setDeathStage(stage + 1);
                    // Add blood directly to player inventory (I&F: player.inventory.addItemStackToInventory)
                    player.inventory.addItemStackToInventory(
                            new net.minecraft.item.ItemStack(getBloodItem(), 1));
                    return true;
                }

                // ── Empty hand: scales/bones/heart/skull (I&F: stack.isEmpty()) ──
                if (held == null || held.stackSize == 0) {
                    setDeathStage(stage + 1);

                    // Last stage: skull drop + setDead next tick (avoids NPE in WorldServer entity tracking)
                    if (stage == last - 1) {
                        ItemStack skull = getSkull();
                        if (skull != null) entityDropItem(skull, 1F);
                        removeParts();     // remove remaining body hitbox before setDead
                        pendingDeath = true;  // setDead() fires next tick in onLivingUpdate
                        return true;
                    }

                    // Mid-point: heart (+ egg for female stage 4-5)
                    if (stage == (last / 2) - 1 && getHeartItem() != null) {
                        entityDropItem(new net.minecraft.item.ItemStack(getHeartItem(), 1), 1F);
                        // Egg drop removed
                        return true;
                    }

                    // All other stages: random drop (scales or bones)
                    ItemStack drop = getRandomDrop();
                    if (drop != null) entityDropItem(drop, 1F);
                    return true;
                }
            }
            return false;
        }
        if (isTamed() && isOwner(player)) {
            if (stack == null && !player.isSneaking()) {
                if (!worldObj.isRemote) {
                    if (getDragonStage() < 2) {
                        // Baby: toggle shoulder follow — right-click follows, again stops
                        if (shoulderPlayerUUID != null && shoulderPlayerUUID.equals(player.getUniqueID())) {
                            shoulderPlayerUUID = null; // dismount
                            setSitting(false);
                        } else {
                            shoulderPlayerUUID = player.getUniqueID();
                        }
                    } else if (getDragonStage() > 2 && !player.isRiding()) {
                        player.mountEntity(this);
                        setSleeping(false);
                    }
                }
                return true;
            } else if (stack == null && player.isSneaking()) {
                // Sneak+interact: open dragon inventory GUI (mirrors I&F openGUI)
                if (!worldObj.isRemote) {
                    player.openGui(com.example.examplemod.packed.ExampleMod.instance,
                            6, worldObj, getEntityId(), 0, 0);
                }
                return true;
            } else if (stack != null && stack.getItem() == net.minecraft.init.Items.saddle) {
                // Place saddle in slot 0 of dragon inventory
                if (!worldObj.isRemote && dragonInventory != null) {
                    ItemStack existing = dragonInventory.getStackInSlot(0);
                    if (existing == null) {
                        dragonInventory.setInventorySlotContents(0, stack.copy());
                        if (!player.capabilities.isCreativeMode) { stack.stackSize--; if (stack.stackSize <= 0) player.setCurrentItemOrArmor(0, null); }
                    }
                }
                return true;
            } else if (stack != null) {
                // Dragon meal removed
                int food = getFoodPoints(stack, dragonType.isPiscivore());
                if (food > 0 && (getHunger() < 100 || getHealth() < getMaxHealth())) {
                    setHunger(getHunger()+food);
                    setHealth(Math.min(getMaxHealth(), getHealth()+food/10F));
                    if (!player.capabilities.isCreativeMode) stack.stackSize--;
                    if (stack.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
                    return true;
                }
            }
        }
        return super.interact(player);
    }

    @Override
    public void onKillEntity(EntityLivingBase entity) { super.onKillEntity(entity); setHunger(getHunger()+5); }

    protected int getFoodPoints(ItemStack stack, boolean piscivore) { return 0; }
    // ─── Abstract loot methods (implemented per dragon type) ─────────────
    protected ItemStack getRandomDrop()               { return null; }
    protected ItemStack getSkull()                    { return null; }
    protected net.minecraft.item.Item getBloodItem()  { return null; }
    protected net.minecraft.item.Item getHeartItem()  { return null; }
    protected net.minecraft.item.Item getVariantEgg(int variant) { return null; }

    /** Returns the scale item for this dragon's colour variant. Subclasses override. */
    protected net.minecraft.item.Item getVariantScale(int variant) {
        return ExampleMod.firedragonScales;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Owner helpers
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public EntityPlayer getOwner() {
        String name = func_152113_b();
        if (name == null || name.isEmpty()) return null;
        return worldObj.getPlayerEntityByName(name);
    }

    public boolean isOwner(EntityPlayer player)     { return player != null && player.equals(getOwner()); }
    public boolean isOwner(EntityLivingBase entity) { return entity instanceof EntityPlayer && isOwner((EntityPlayer)entity); }

    // ─────────────────────────────────────────────────────────────────────
    // Inventory / equipment
    // ─────────────────────────────────────────────────────────────────────

    protected void initInventory() { dragonInventory = new InventoryBasic("dragonInventory", false, 5); }

    // ─────────────────────────────────────────────────────────────────────
    // Misc
    // ─────────────────────────────────────────────────────────────────────

    public boolean shouldRenderEyes() { return !isSleeping() && !isModelDead() && !isBlinking(); }
    public boolean isBlinking()       { return ticksExisted % 50 > 43; }
    public boolean isSkeletal()       { return getDeathStage() >= (getAgeInDays()/5)/2; }
    @Override public boolean isMobDead() { return isModelDead(); }
    @Override public boolean shouldFear() { return true; }
    @Override public boolean shouldAnimalsFear(Entity e) { return true; }

    @Override
    public void playLivingSound() {
        if (!isSleeping() && !isModelDead() && !worldObj.isRemote) {
            if (getAnimation() == IAnimatedEntity.NO_ANIMATION) setAnimation(ANIMATION_SPEAK);
            super.playLivingSound();
        }
    }

    @Override protected String getHurtSound() { return "game.neutral.hurt"; }

    public abstract String getRoarSound();

    // ─────────────────────────────────────────────────────────────────────
    // NBT
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Hunger", getHunger()); tag.setInteger("AgeTicks", getAgeInTicks());
        tag.setBoolean("Gender", isMale()); tag.setInteger("Variant", getVariant());
        tag.setBoolean("Sleeping", isSleeping()); tag.setBoolean("TamedDragon", isTamed());
        tag.setBoolean("FireBreathing", isBreathingFire()); tag.setBoolean("AttackDecision", usingGroundAttack);
        tag.setBoolean("Hovering", isHovering()); tag.setBoolean("Flying", isFlying());
        tag.setInteger("DeathStage", getDeathStage()); tag.setBoolean("ModelDead", isModelDead());
        tag.setFloat("DeadProg", modelDeadProgress); tag.setBoolean("Tackle", isTackling());
        tag.setBoolean("HasHomePosition", hasHomePosition);
        if (hasHomePosition && homePos != null) tag.setIntArray("HomePos", homePos);
        tag.setBoolean("AgingDisabled", isAgingDisabled());
        tag.setInteger("Command", getCommand()); tag.setBoolean("CrystalBound", isBoundToCrystal());
        if (dragonInventory != null) {
            NBTTagList inv = new NBTTagList();
            for (int i = 0; i < dragonInventory.getSizeInventory(); i++) {
                ItemStack s = dragonInventory.getStackInSlot(i);
                if (s != null) { NBTTagCompound st=new NBTTagCompound(); st.setByte("Slot",(byte)i); s.writeToNBT(st); inv.appendTag(st); }
            }
            tag.setTag("Items", inv);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setHunger(tag.getInteger("Hunger")); setAgeInTicks(tag.getInteger("AgeTicks"));
        setGender(tag.getBoolean("Gender")); setVariant(tag.getInteger("Variant"));
        setSleeping(tag.getBoolean("Sleeping")); setTamed(tag.getBoolean("TamedDragon"));
        setBreathingFire(tag.getBoolean("FireBreathing")); usingGroundAttack=tag.getBoolean("AttackDecision");
        setHovering(tag.getBoolean("Hovering")); setFlying(tag.getBoolean("Flying"));
        setDeathStage(tag.getInteger("DeathStage")); setModelDead(tag.getBoolean("ModelDead"));
        modelDeadProgress = tag.getFloat("DeadProg");
        String cn = tag.getString("CustomName"); if (cn!=null&&!cn.isEmpty()) setCustomNameTag(cn);
        hasHomePosition = tag.getBoolean("HasHomePosition");
        if (hasHomePosition && tag.hasKey("HomePos")) homePos = tag.getIntArray("HomePos");
        setTackling(tag.getBoolean("Tackle")); setAgingDisabled(tag.getBoolean("AgingDisabled"));
        setCommand(tag.getInteger("Command")); setCrystalBound(tag.getBoolean("CrystalBound"));
        initInventory();
        if (tag.hasKey("Items")) {
            NBTTagList inv = tag.getTagList("Items", 10);
            for (int i = 0; i < inv.tagCount(); i++) {
                NBTTagCompound st = inv.getCompoundTagAt(i);
                int slot = st.getByte("Slot") & 255;
                if (slot < dragonInventory.getSizeInventory())
                    dragonInventory.setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(st));
            }
        }
    }

    @Override protected boolean canDespawn()        { return false; }
    @Override public boolean isNoDespawnRequired()  { return true; }

    // ─────────────────────────────────────────────────────────────────────
    // IAnimatedEntity
    // ─────────────────────────────────────────────────────────────────────

    @Override public int  getAnimationTick()      { return animationTick; }
    @Override public void setAnimationTick(int t) { animationTick = t; }
    @Override public Animation getAnimation() {
        return isModelDead() || currentAnimation == null ? NO_ANIMATION : currentAnimation;
    }
    @Override public void setAnimation(Animation a) { if (!isModelDead()) currentAnimation = a; }
    @Override public Animation[] getAnimations() { return new Animation[]{NO_ANIMATION, ANIMATION_EAT}; }

    // ─────────────────────────────────────────────────────────────────────
    // Interface stubs
    // ─────────────────────────────────────────────────────────────────────

    @Override public EntityAgeable createChild(EntityAgeable a) { return null; }
    @Override public boolean canMateWith(EntityAnimal o) {
        if (!(o instanceof EntityDragonBase)||o==this||o.getClass()!=getClass()) return false;
        EntityDragonBase d=(EntityDragonBase)o;
        return (isMale()&&!d.isMale())||(!isMale()&&d.isMale());
    }
    @Override public void dropArmor() {}
    public int getArmorOrdinal(ItemStack stack) { return 0; }

    // ─────────────────────────────────────────────────────────────────────
    // Client controls
    // ─────────────────────────────────────────────────────────────────────

    @SideOnly(Side.CLIENT)
    protected void updateClientControls() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        if (isRidingPlayer(mc.thePlayer)) {
            byte prev = getControlState();
            up(mc.gameSettings.keyBindJump.getIsKeyPressed());
            attack(mc.gameSettings.keyBindAttack.getIsKeyPressed());
            dismount(mc.gameSettings.keyBindSneak.getIsKeyPressed());
            byte cur = getControlState();
            if (cur != prev)
                com.example.examplemod.packed.ExampleMod.NETWORK_WRAPPER.sendToServer(
                        new com.example.examplemod.message.MessageDragonControl(getEntityId(), cur, posX, posY, posZ));
        }
    }


    // ─────────────────────────────────────────────────────────────────────
    // Helper methods referenced by AI classes and renderer
    // ─────────────────────────────────────────────────────────────────────

    /** Used by DragonAIEscort to decide whether to trigger hover */
    public boolean isAllowedToTriggerFlight() {
        return !isSitting() && getPassengers().isEmpty()
                && !isChild() && !isSleeping() && canMove() && onGround;
    }

    /** Used by DragonAILookIdle */
    public int getHorizontalFaceSpeed() { return 10 * getDragonStage() / 5; }

    /** Used by DragonAIRide for rider steering speed */
    public float getFlightSpeedModifier() { return 1.0F; }

    /** Used by FireDragonTabulaModelAnimator — replaces old isAIBlocked() */
    public boolean isAIBlocked() {
        StoneEntityProperties props = EntityPropertiesHandler.INSTANCE.getProperties(this, StoneEntityProperties.class);
        return isModelDead() || (props != null && props.isStone);
    }

    /** Used by DragonType egg hatching */
    public void setOwnerId(java.util.UUID id) {
        if (id != null) func_152115_b(id.toString());
    }

    public java.util.UUID getOwnerId() {
        String s = func_152113_b();
        if (s == null || s.isEmpty()) return null;
        try { return java.util.UUID.fromString(s); } catch (Exception e) { return null; }
    }

    /**
     * Block AI when model-dead — mirrors I&F EntityDragonBase.isAIDisabled().
     * EntityTameable.isAIEnabled() returns !isSitting() — we extend that.
     */
    @Override
    public boolean isAIEnabled() {
        return !isModelDead() && !isAIBlocked();
    }

    /**
     * Returns true if this damage source should be blocked due to fire immunity.
     * Fire dragons override isImmuneToFire=true but that only prevents setFire;
     * DamageSource.inFire, lava, hotFloor still deal damage unless blocked here.
     * Ice/lightning dragons override to return false.
     */
    protected boolean isFireImmune(DamageSource dmg) {
        return isImmuneToFire && (dmg == DamageSource.inFire || dmg == DamageSource.lava
                || dmg == DamageSource.onFire || dmg.getDamageType().equals("hotFloor"));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Abstract
    // ─────────────────────────────────────────────────────────────────────

    public abstract String getVariantName(int variant);
    public abstract void tryScorchTarget();
    public void riderShootFire(Entity controller) {}
}
package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * EntityMiniWorm — a short-lived, piercing worm summoned by ItemWyrmBlade.
 *
 * Architecture mirrors EntityWormSegment exactly:
 *   - One class handles every segment (head + body).
 *   - Segment 0 runs the movement AI; body segments follow via a position
 *     ring-buffer, just like the boss.
 *   - Body segments are spawned by the head's onLivingUpdate, not externally.
 *
 * Differences from the boss:
 *   - 5 segments total, hitbox 0.5 × 0.5, segment spacing 0.5.
 *   - No hop/launch/dive states — purely ground-level pursuit.
 *   - No spit, laser, or bite-stream attacks.
 *   - Targets hostile mobs (IMob), NOT players.
 *   - Pierces up to MAX_PIERCE mobs; despawns after LIFETIME ticks.
 *   - On contact damage the target is added to a struck set so the same
 *     mob is only hit once per pass (reset when worm moves far enough away).
 */
public class EntityMiniWorm extends EntityLiving {

    // ── Segment identity ────────────────────────────────────────────────
    public  int  segNumber   = 0;
    public  EntityMiniWorm child = null;
    private int  headEntityId = -1;  // -1 on the head itself

    // ── DataWatcher slots ───────────────────────────────────────────────
    private static final int DW_SEG_NUMBER = 20;
    private static final int DW_PITCH      = 21;

    /**
     * Always reads segment number from the DataWatcher, which is kept in sync
     * by the server and is available on the client immediately after the entity
     * spawn packet arrives — unlike the plain {@code segNumber} field which
     * defaults to 0 on the client until {@code onUpdate} fires.
     * Use this anywhere that runs on the client (renderers, etc.).
     */
    public int getSegNumber() {
        return this.dataWatcher.getWatchableObjectInt(DW_SEG_NUMBER);
    }

    /**
     * Writes segNumber into both the field and the DataWatcher, dirtying the
     * DW entry so it is included in the next spawn/update packet to clients.
     * Must be called on the head (seg 0) before {@code spawnEntityInWorld}
     * because {@code entityInit} registers the slot but never calls
     * {@code updateObject}, leaving the dirty flag unset and causing the
     * client to receive no DataWatcher value for the head's segment number.
     */
    public void initSegNumber(int n) {
        this.segNumber = n;
        this.dataWatcher.updateObject(DW_SEG_NUMBER, n);

    }

    // ── Ring-buffer (position history for segment following) ─────────────
    private static final int BUFFER_SIZE = 6;
    Vec3[] positions   = new Vec3[BUFFER_SIZE];
    int    bufferIndex = 0;
    int    filledSlots = 0;

    Vec3   parentPos = null;  // set each tick by parent so body can face it
    private Vec3  smoothPos  = null;
    private static final double SMOOTH_ALPHA = 0.40;

    // ── Dimensions ───────────────────────────────────────────────────────
    static final float  HITBOX      = 0.5F;
    static final double SPACING     = 0.25D;
    private static final int MAX_SEGMENTS = 4;   // head (0) + 4 body = 5 total

    // ── Movement ─────────────────────────────────────────────────────────
    public static final double SPEED        = 0.7D;
    private static final double MAX_TURN     = SPEED / 2.0D;   // turning radius ≈ 8 blocks
    // Vertical: track just below the surface so the worm skims along it.
    private static final double SURFACE_SUBMERGE_FRAC = 0.3D;

    // Head movement state.
    public  Vec3   velocity    = null;
    public  double horizAngle  = 0;
    private Entity targetMob   = null;
    private int    targetCooldown = 0;
    private static final int TARGET_REFRESH = 15;
    private static final double TARGET_RANGE = 24.0D;

    // ── Combat ───────────────────────────────────────────────────────────
    // Damage is set externally by ItemWyrmBlade (half sword damage).
    public  float  contactDamage = 15F;
    private static final float  KB_HORIZONTAL = 0.6F;
    private static final float  KB_VERTICAL   = 0.3F;
    private static final int    CONTACT_COOLDOWN = 10;

    // Piercing: track how many distinct mobs have been struck.
    // java.util.Set of entity IDs that have been hit (cleared when worm
    // moves 2+ blocks away from a struck target).
    private final java.util.HashSet<Integer> struckIds = new java.util.HashSet<Integer>();
    private static final int MAX_PIERCE  = 5;
    private int    pierceCount = 0;

    // Per-target contact cooldown so we don't spam damage in one tick.
    private final java.util.HashMap<Integer, Integer> contactCooldowns =
            new java.util.HashMap<Integer, Integer>();

    // ── Lifetime ──────────────────────────────────────────────────────────
    private static final int LIFETIME = 100;
    private int lifetimeTicks = LIFETIME;

    // How many ticks the worm travels in a straight line from the spawn point
    // before the burrow AI takes over.  Set by the item to
    // (distance-to-ground / SPEED) so the worm reaches the surface naturally.
    // Defaults to 0 so NBT-reloaded worms don't re-enter launch mode.
    public int launchTicks = 0;

    // Death sequence.
    private static final int DEATH_TICKS_PER_SEG = 3;
    private int scheduledDeathTick = -1;

    // ── Constructor ───────────────────────────────────────────────────────

    public EntityMiniWorm(World world) {
        super(world);
        this.setSize(HITBOX, HITBOX);
        this.noClip        = true;
        this.isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(1.0D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_SEG_NUMBER, 0);
        this.dataWatcher.addObject(DW_PITCH,      0.0F);
    }

    // ── Block helpers ─────────────────────────────────────────────────────

    private boolean isSolid(int x, int y, int z) {
        return this.worldObj.getBlock(x, y, z).getMaterial().isSolid();
    }

    private int getSurfaceY(int bx, int bz) {
        int hv = this.worldObj.getHeightValue(bx, bz);
        if (hv > 1) return hv - 1;
        int startY = Math.min(255, (int) Math.floor(this.posY) + 32);
        for (int y = startY; y >= 0; y--) {
            if (isSolid(bx, y, bz)) return y;
        }
        return (int) Math.floor(this.posY);
    }

    private double getBurrowTargetY() {
        int bx = (int) Math.floor(this.posX);
        int bz = (int) Math.floor(this.posZ);
        int surfaceTop = getSurfaceY(bx, bz);
        double surfaceBoundary = surfaceTop + 1.0;
        double submergeDepth   = SURFACE_SUBMERGE_FRAC * HITBOX;
        return surfaceBoundary - submergeDepth + (HITBOX / 2.0);
    }

    // ── Segment spacing (distance-based) ─────────────────────────────────

    private Vec3 findSlotAtSpacing() {
        if (filledSlots < 2) return null;
        int newestIdx = (bufferIndex - 1 + BUFFER_SIZE) % BUFFER_SIZE;
        if (positions[newestIdx] == null) return null;

        double cumDist = 0;
        int    prev    = newestIdx;
        int    limit   = Math.min(filledSlots - 1, BUFFER_SIZE - 1);

        for (int step = 1; step <= limit; step++) {
            int  curr = (newestIdx - step + BUFFER_SIZE) % BUFFER_SIZE;
            Vec3 a    = positions[prev];
            Vec3 b    = positions[curr];
            if (a == null || b == null) break;
            double dx = a.xCoord - b.xCoord;
            double dy = a.yCoord - b.yCoord;
            double dz = a.zCoord - b.zCoord;
            cumDist += Math.sqrt(dx*dx + dy*dy + dz*dz);
            if (cumDist >= SPACING) return b;
            prev = curr;
        }
        return positions[bufferIndex % BUFFER_SIZE];
    }

    private void feedChild() {
        if (child == null) return;
        Vec3 target = findSlotAtSpacing();
        if (target == null) return;

        if (child.smoothPos == null) {
            child.smoothPos = target;
        } else {
            double a = SMOOTH_ALPHA;
            child.smoothPos = Vec3.createVectorHelper(
                    child.smoothPos.xCoord + (target.xCoord - child.smoothPos.xCoord) * a,
                    child.smoothPos.yCoord + (target.yCoord - child.smoothPos.yCoord) * a,
                    child.smoothPos.zCoord + (target.zCoord - child.smoothPos.zCoord) * a);
        }

        // Reveal the segment now that it has a real position to move to.
        if (child.isInvisible()) child.setInvisible(false);

        child.parentPos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        child.setPosition(child.smoothPos.xCoord, child.smoothPos.yCoord, child.smoothPos.zCoord);

        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            S18PacketEntityTeleport pkt = new S18PacketEntityTeleport(child);
            for (Object obj : server.getConfigurationManager().playerEntityList) {
                ((EntityPlayerMP) obj).playerNetServerHandler.sendPacket(pkt);
            }
        }
    }

    // ── Facing ───────────────────────────────────────────────────────────

    private void faceParent() {
        double dx, dy, dz;
        if (segNumber == 0 && velocity != null) {
            dx = velocity.xCoord; dy = velocity.yCoord; dz = velocity.zCoord;
        } else if (parentPos != null) {
            dx = parentPos.xCoord - this.posX;
            dy = parentPos.yCoord - this.posY;
            dz = parentPos.zCoord - this.posZ;
        } else return;

        double hd = MathHelper.sqrt_double(dx*dx + dz*dz);
        if (hd < 1e-6 && Math.abs(dy) < 1e-6) return;
        this.rotationYaw      = (float)(Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        this.rotationPitch    = (float)(-Math.atan2(dy, hd) * 180.0D / Math.PI);
        this.rotationYawHead  = this.rotationYaw;
        this.renderYawOffset  = this.rotationYaw;
    }

    // ── onUpdate ──────────────────────────────────────────────────────────

    @Override
    public void onUpdate() {
        // Client: always sync segNumber from DataWatcher so the renderer sees
        // the correct value.  The field defaults to 0 on the client-side copy
        // of every body segment, which made every segment render as the head.
        if (this.worldObj.isRemote) {
            int dwVal = this.dataWatcher.getWatchableObjectInt(DW_SEG_NUMBER);
            if (this.ticksExisted <= 5) {

            }
            this.segNumber = dwVal;
        }

        // Client body segments: suppress vanilla interpolation so S18 teleport
        // packets drive position directly without stuttering.
        if (this.worldObj.isRemote && this.segNumber > 0) {
            this.lastTickPosX = this.posX; this.lastTickPosY = this.posY; this.lastTickPosZ = this.posZ;
            this.prevPosX     = this.posX; this.prevPosY     = this.posY; this.prevPosZ     = this.posZ;
            this.prevRenderYawOffset = this.rotationYaw;
            this.renderYawOffset     = this.rotationYaw;
            this.rotationYawHead     = this.rotationYaw;
        }

        // Body: despawn if head is gone.
        if (!this.worldObj.isRemote && segNumber > 0 && headEntityId != -1
                && scheduledDeathTick == -1) {
            Entity head = this.worldObj.getEntityByID(headEntityId);
            if (head == null || head.isDead) {
                this.setDead();
                return;
            }
        }

        // Scheduled (staggered) death.
        if (!this.worldObj.isRemote && scheduledDeathTick != -1
                && (int) this.ticksExisted >= scheduledDeathTick) {
            this.worldObj.spawnParticle("smoke",
                    this.posX, this.posY + this.height * 0.5, this.posZ, 0, 0.05, 0);
            this.setDead();
            return;
        }

        // Parentless body segment despawn (checked every 20 ticks).
        if (!this.worldObj.isRemote && segNumber > 0
                && scheduledDeathTick == -1
                && this.ticksExisted % 20 == 0) {
            boolean hasLiveParent = false;
            for (Object obj : this.worldObj.loadedEntityList) {
                if (obj instanceof EntityMiniWorm) {
                    EntityMiniWorm seg = (EntityMiniWorm) obj;
                    if (seg.child == this) { hasLiveParent = true; break; }
                }
            }
            if (!hasLiveParent) {
                if (child != null) child.setDead();
                this.setDead();
                return;
            }
        }

        super.onUpdate();
    }

    // ── onLivingUpdate ────────────────────────────────────────────────────

    @Override
    public void onLivingUpdate() {
        this.fallDistance = 0;
        this.motionY      = 0;

        // ── Head AI (server only) ─────────────────────────────────────────
        if (!this.worldObj.isRemote && segNumber == 0) {

            // Lifetime countdown → die and trigger chain death.
            lifetimeTicks--;
            if (lifetimeTicks <= 0) {
                this.onDeath(DamageSource.generic);
                this.setDead();
                return;
            }

            // ── Launch phase: travel in a straight line from the spawn point
            // until launchTicks reaches zero, then hand off to the burrow AI.
            // velocity is set by the item to the full 3D look vector * SPEED.
            if (launchTicks > 0) {
                launchTicks--;
                // Keep velocity unchanged — fly straight.
                this.setPosition(
                        this.posX + velocity.xCoord,
                        this.posY + velocity.yCoord,
                        this.posZ + velocity.zCoord);
                this.noClip = true;
                // Update horizAngle continuously so the burrow AI starts
                // facing the right direction when the launch phase ends.
                horizAngle = Math.atan2(velocity.zCoord, velocity.xCoord);
                // Still need to feed the ring buffer and children.
                // Fall through to the buffer/child block below by NOT returning.
            } else {

                // Target refresh: find nearest mob.
                if (targetCooldown <= 0) {
                    targetMob = findNearestTarget();
                    targetCooldown = TARGET_REFRESH;
                }
                targetCooldown--;

                // First-tick velocity init (fallback if item didn't set it).
                if (velocity == null) {
                    velocity = Vec3.createVectorHelper(
                            Math.cos(horizAngle) * SPEED, 0, Math.sin(horizAngle) * SPEED);
                }

                // Steer toward target (or wander if no target).
                if (targetMob != null && !targetMob.isDead) {
                    double dx = targetMob.posX - this.posX;
                    double dz = targetMob.posZ - this.posZ;
                    double desiredAngle = Math.atan2(dz, dx);
                    double angleDiff    = desiredAngle - horizAngle;
                    while (angleDiff >  Math.PI) angleDiff -= 2 * Math.PI;
                    while (angleDiff < -Math.PI) angleDiff += 2 * Math.PI;
                    horizAngle += Math.max(-MAX_TURN, Math.min(MAX_TURN, angleDiff));
                } else {
                    horizAngle += (Math.random() - 0.5) * MAX_TURN;
                }

                double targetY   = getBurrowTargetY();
                double dy        = targetY - this.posY;
                double vertSpeed = Math.max(-SPEED, Math.min(SPEED, dy * 0.2));

                velocity = Vec3.createVectorHelper(
                        Math.cos(horizAngle) * SPEED,
                        vertSpeed,
                        Math.sin(horizAngle) * SPEED);

                this.setPosition(
                        this.posX + velocity.xCoord,
                        this.posY + velocity.yCoord,
                        this.posZ + velocity.zCoord);
                this.noClip = true;

            } // end launch-phase else

        } // end if (segNumber == 0)

        // ── Ring buffer + child management (server only) ──────────────────
        if (!this.worldObj.isRemote) {
            positions[bufferIndex] = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
            bufferIndex = (bufferIndex + 1) % BUFFER_SIZE;
            if (filledSlots < BUFFER_SIZE) filledSlots++;

            if (child != null && child.isDead) child = null;

            if (child == null && segNumber < MAX_SEGMENTS) {
                Vec3 spawnPos = findSlotAtSpacing();
                if (spawnPos == null) {
                    spawnPos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
                }
                child = new EntityMiniWorm(this.worldObj);
                child.initSegNumber(this.segNumber + 1);
                child.headEntityId = (this.segNumber == 0)
                        ? this.getEntityId() : this.headEntityId;
                for (int i = 0; i < BUFFER_SIZE; i++) {
                    child.positions[i] = Vec3.createVectorHelper(
                            spawnPos.xCoord, spawnPos.yCoord, spawnPos.zCoord);
                }
                child.bufferIndex = 0;
                child.filledSlots = BUFFER_SIZE;
                child.smoothPos   = spawnPos;
                child.setPosition(spawnPos.xCoord, spawnPos.yCoord, spawnPos.zCoord);
                child.contactDamage = this.contactDamage;
                child.setInvisible(true);
                this.worldObj.spawnEntityInWorld(child);
            }

            faceParent();
            this.dataWatcher.updateObject(DW_PITCH, this.rotationPitch);
            feedChild();

            // Decay contact cooldowns.
            java.util.Iterator<java.util.Map.Entry<Integer, Integer>> it =
                    contactCooldowns.entrySet().iterator();
            while (it.hasNext()) {
                java.util.Map.Entry<Integer, Integer> e = it.next();
                if (e.getValue() <= 1) it.remove();
                else e.setValue(e.getValue() - 1);
            }

        } else {
            // Client: read synced pitch.
            float syncedPitch      = this.dataWatcher.getWatchableObjectFloat(DW_PITCH);
            this.prevRotationPitch = syncedPitch;
            this.rotationPitch     = syncedPitch;
        }

        // ── Proximity damage (server, all segments) ───────────────────────
        // collideWithEntity is never called for noClip entities, so we do our
        // own AABB overlap check here instead.  Every segment participates so
        // the full worm length can deal damage, not just the head.
        if (!this.worldObj.isRemote) {
            double reach = this.width * 0.8;
            @SuppressWarnings("unchecked")
            java.util.List<Entity> nearby = this.worldObj.getEntitiesWithinAABBExcludingEntity(
                    this,
                    this.boundingBox.expand(reach, reach, reach));
            for (Entity other : nearby) {
                if (!isValidTarget(other)) continue;
                hitMob((net.minecraft.entity.EntityLivingBase) other);
            }
        }

        super.onLivingUpdate();
    }

    // ── Contact hit logic (extracted so both segment scan and old override
    //    path can call it) ──────────────────────────────────────────────────
    private void hitMob(net.minecraft.entity.EntityLivingBase other) {
        int id = other.getEntityId();
        if (contactCooldowns.containsKey(id)) return;

        // Piercing: only the HEAD tracks the global pierce count so body
        // segment hits don't double-count.
        if (segNumber == 0) {
            if (!struckIds.contains(id)) {
                struckIds.add(id);
                pierceCount++;
            }
        }

        other.attackEntityFrom(DamageSource.causeMobDamage(this), contactDamage);

        double dx   = other.posX - this.posX;
        double dz   = other.posZ - this.posZ;
        double dist = Math.sqrt(dx*dx + dz*dz);
        if (dist > 1e-6) {
            other.motionX += (dx / dist) * KB_HORIZONTAL;
            other.motionY += KB_VERTICAL;
            other.motionZ += (dz / dist) * KB_HORIZONTAL;
            other.velocityChanged = true;
        }

        contactCooldowns.put(id, CONTACT_COOLDOWN);

        if (segNumber == 0 && pierceCount >= MAX_PIERCE) {
            this.onDeath(DamageSource.generic);
            this.setDead();
        }
    }

    // ── Target finder ─────────────────────────────────────────────────────

    private Entity findNearestTarget() {
        double bestDist = TARGET_RANGE * TARGET_RANGE;
        Entity best     = null;
        for (Object obj : this.worldObj.loadedEntityList) {
            Entity e = (Entity) obj;
            if (!isValidTarget(e)) continue;
            double d = this.getDistanceSqToEntity(e);
            if (d < bestDist) { bestDist = d; best = e; }
        }
        return best;
    }

    /**
     * Returns true for entities the mini-worm should target and damage:
     *   - Must be a living entity (EntityLivingBase)
     *   - Must not be dead
     *   - Must not be a player (EntityPlayer)
     *   - Must not be another EntityMiniWorm
     *   - Must not be an owned/tamed entity (IEntityOwnable with a non-null owner)
     */
    private boolean isValidTarget(Entity e) {
        if (!(e instanceof net.minecraft.entity.EntityLivingBase)) return false;
        if (e.isDead) return false;
        if (e instanceof net.minecraft.entity.player.EntityPlayer) return false;
        if (e instanceof EntityMiniWorm) return false;
        if (e instanceof net.minecraft.entity.passive.EntityTameable) {
            net.minecraft.entity.passive.EntityTameable tameable =
                    (net.minecraft.entity.passive.EntityTameable) e;
            if (tameable.isTamed()) return false;
        }
        return true;
    }

    @Override protected void collideWithNearbyEntities() {}
    @Override protected void collideWithEntity(Entity other) {}
    @Override public    void applyEntityCollision(Entity other) {}
    @Override public boolean canBeCollidedWith() { return false; }

    // The mini-worm is a player-owned construct — it should NOT be attacked
    // by other mobs and should not take damage from the environment.
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    // ── Death / chain despawn ─────────────────────────────────────────────

    @Override
    public void onDeath(DamageSource cause) {
        super.onDeath(cause);
        if (this.worldObj.isRemote || segNumber != 0) return;

        EntityMiniWorm seg = this.child;
        while (seg != null) {
            int delay = (MAX_SEGMENTS - seg.segNumber) * DEATH_TICKS_PER_SEG;
            seg.scheduledDeathTick = (int) seg.ticksExisted + delay;
            seg = seg.child;
        }
    }

    // ── NBT ───────────────────────────────────────────────────────────────

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("segNumber",    this.segNumber);
        tag.setInteger("headEntityId", this.headEntityId);
        tag.setInteger("lifetimeTicks", this.lifetimeTicks);
        tag.setInteger("launchTicks",   this.launchTicks);
        tag.setFloat  ("contactDamage", this.contactDamage);
        tag.setInteger("pierceCount",   this.pierceCount);
        tag.setDouble ("horizAngle",    this.horizAngle);
        if (this.velocity != null) {
            tag.setDouble("velX", this.velocity.xCoord);
            tag.setDouble("velY", this.velocity.yCoord);
            tag.setDouble("velZ", this.velocity.zCoord);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.segNumber    = tag.getInteger("segNumber");
        this.headEntityId = tag.getInteger("headEntityId");
        this.lifetimeTicks = tag.getInteger("lifetimeTicks");
        this.launchTicks   = tag.getInteger("launchTicks");
        this.contactDamage = tag.getFloat("contactDamage");
        this.pierceCount   = tag.getInteger("pierceCount");
        this.horizAngle    = tag.getDouble("horizAngle");
        if (tag.hasKey("velX")) {
            this.velocity = Vec3.createVectorHelper(
                    tag.getDouble("velX"), tag.getDouble("velY"), tag.getDouble("velZ"));
        }
    }
}
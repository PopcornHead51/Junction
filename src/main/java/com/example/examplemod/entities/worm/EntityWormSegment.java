package com.example.examplemod.entities.worm;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * One segment of the worm boss.
 *
 * ── LIFECYCLE MODEL ─────────────────────────────────────────────────────────
 *
 * The HEAD (seg 0) is the only real, persistent entity: it owns the health
 * pool, the movement AI, the drops, and it is the only segment ever written
 * to disk. BODY segments (seg 1..MAX_SEGMENTS) are ephemeral decorations that
 * exist only while (a) their chunk is loaded and (b) their parent reference
 * points at a live segment.
 *
 * Body-segment REMOVAL is decided in exactly one method, tickBodyLifecycle(),
 * called at the top of onUpdate(). Every removal cause funnels into it:
 *
 *   • Head killed in combat  → onDeath() stamps scheduledDeathTick on every
 *     descendant; tickBodyLifecycle() fires the staggered tail-to-head
 *     explosions when each segment's tick arrives.
 *   • Parent gone            → parent == null (fresh instance after a world
 *     reload of a stale save, or a mis-constructed segment) or parent.isDead
 *     (killed by any cause). The segment removes itself silently; its own
 *     child discovers the same condition on its next tick, so a break at any
 *     point unzips the chain one segment per tick without any code here ever
 *     reaching "downstream".
 *   • Chunk unload           → WormChunkUnloadHandler sets isDead directly on
 *     body segments in the unloading chunk (and on the whole body if the head
 *     unloads). That IS the parent-gone / child-gone signal for neighbours in
 *     still-loaded chunks; no additional handling exists in this class.
 *
 * Removal causes that are ruled out rather than handled:
 *
 *   • Disk persistence: writeToNBTOptional() returns false for body segments,
 *     so they are never saved — not on auto-save, not on unload-save, not on
 *     shutdown. A reloaded world contains only the head.
 *   • Vanilla distance despawn: canDespawn() returns false.
 *   • Vanilla health death: body segments never take health damage —
 *     attackEntityFrom() redirects everything to the head at 0 damage locally.
 *
 * Body-segment REGROWTH is decided in exactly one method,
 * rebuildChainIfNeeded(), called from onLivingUpdate() on the server. Any
 * live segment that has no live child and is not the last segment rebuilds
 * the entire remainder of the chain from itself. This single rule covers
 * every removal cause above: combat death of the tail, chunk unload of the
 * tail, and world reload (the head wakes with child == null).
 * ────────────────────────────────────────────────────────────────────────────
 */
public class EntityWormSegment extends EntityLiving implements IBossDisplayData {

    // ── Chain links ────────────────────────────────────────────────────────

    public int segNumber;

    /** Next segment toward the tail; null for the tail or while regrowing. */
    public EntityWormSegment child;

    /**
     * Previous segment toward the head; null only for the head (seg 0).
     * Never restored from NBT — body segments are never saved at all, and a
     * body instance that somehow loads from a legacy save wakes with this
     * null and removes itself on its first tick (see tickBodyLifecycle).
     */
    EntityWormSegment parent;

    // ── Segment type ───────────────────────────────────────────────────────
    // Seg 0            = head  (movement AI lives here)
    // Seg MAX_SEGMENTS = tail  (no special behaviour)
    // Odd segs 1,3,5…  = mouth segments (shoot spit, emit particles)
    // Even segs 2,4,6… = eye segments   (lasers, blinking)

    private boolean isMouthSegment() {
        int seg = this.dataWatcher.getWatchableObjectInt(DW_SEG_NUMBER);
        return seg > 0 && (seg % 2 == 1);
    }

    private boolean isEyeSegment() {
        int seg = this.dataWatcher.getWatchableObjectInt(DW_SEG_NUMBER);
        return seg > 0 && (seg % 2 == 0);
    }

    // Public versions for the renderer.
    public boolean isMouthSegmentPublic() { return isMouthSegment(); }
    public boolean isEyeSegmentPublic()   { return isEyeSegment();   }

    // ── Attack state ───────────────────────────────────────────────────────

    // Cooldown before this mouth segment can fire again (randomised per
    // segment so not every mouth fires on the same tick).
    private int spitCooldown = 0;

    // Cooldown for the head's close-range bite spray attack.
    private int biteCooldown    = 0;
    // How many ticks remain in the current bite stream (0 = not streaming).
    private int biteStreamTicks = 0;

    // ── Laser (eye segments) ───────────────────────────────────────────────
    // The beam itself is a standalone EntityWormLaser: it owns the sweep,
    // the damage, the sound, and its own renderer, so it stays visible even
    // when this segment is outside the camera frustum, and it dies on its
    // own when this segment lands, dies, or unloads. All this class does is
    // roll the spawn chance once per airborne stretch and hold a handle so
    // it never double-spawns.
    private static final int DW_STATE_FLAGS  = 23;
    private static final int DW_ROLL         = 27;
    private static final int DW_BOSS_HEALTH  = 28;
    private static final int DW_SEG_NUMBER   = 29;

    private static final int FLAG_BLINKING   = 1;  // bit 0

    private static final float LASER_FIRE_CHANCE = 0.15F;

    // ── Eye socket positions ───────────────────────────────────────────────
    // Model-space centres of the two eye plates' OUTER faces, derived from
    // ModelWyrmSegmentEye: the eyes are the thin 8×8×2 plates on the ±Z
    // flanks (the model's forward axis is X). head rotationPoint (3,8,0)
    // plus plate-local centres (−3,8,·) gives total model points; outer
    // faces sit at z=11 (+Z plate) and z=−9 (−Z plate, the plates are not
    // quite mirror-symmetric in the export). Nudge these constants if the
    // beam doesn't sit exactly on the pupil.
    private static final double EYE_MODEL_X     = 0.0;
    private static final double EYE_MODEL_Y     = 16.0;
    private static final double EYE_MODEL_Z_POS = 11.0;
    private static final double EYE_MODEL_Z_NEG = -9.0;

    /**
     * World-space offset from this segment's position to one of its eye
     * sockets, replicating RenderWormSegment's transform chain exactly:
     * translate by (0, −SUBMERGE·H, 0) happens BEFORE the rotations (so it
     * is added unrotated at the end here), then Ry(180 − wrap(yaw) + 90) ·
     * Rz(−pitch) · Rx(−roll/2) — note the roll term is the renderer's
     * DISPLAY formula, not the raw entity roll — then uniform scale
     * width × 0.0625.
     *
     * Angles are passed explicitly so both sides use the same math from
     * their own sources: the server passes current rotationYaw /
     * rotationPitch / roll; the renderer passes per-frame interpolated
     * values, keeping the visual beam welded to the socket.
     */
    public Vec3 getEyeSocketOffset(boolean positiveZEye,
                                   float yawDeg, float pitchDeg, float rollDeg) {
        double s  = 0.0625 * this.width;
        double px = EYE_MODEL_X * s;
        double py = EYE_MODEL_Y * s;
        double pz = (positiveZEye ? EYE_MODEL_Z_POS : EYE_MODEL_Z_NEG) * s;

        double a = Math.toRadians(180.0 - MathHelper.wrapAngleTo180_float(yawDeg) + 90.0);
        double b = Math.toRadians(-pitchDeg);
        // MUST mirror RenderWormSegment's roll application EXACTLY — the
        // renderer draws the model under glRotatef(-roll/2, X), not raw
        // roll, so the socket math applies the same halved, negated value.
        // Callers keep passing the RAW entity/interpolated roll; this line
        // is the single place that encodes the display formula. If the
        // renderer's roll line changes again, change this with it.
        double c = Math.toRadians(-rollDeg * 0.5);

        // Rx(roll)
        double cosC = Math.cos(c), sinC = Math.sin(c);
        double x1 = px;
        double y1 = py * cosC - pz * sinC;
        double z1 = py * sinC + pz * cosC;
        // Rz(-pitch)
        double cosB = Math.cos(b), sinB = Math.sin(b);
        double x2 = x1 * cosB - y1 * sinB;
        double y2 = x1 * sinB + y1 * cosB;
        double z2 = z1;
        // Ry(yawGL)
        double cosA = Math.cos(a), sinA = Math.sin(a);
        double x3 =  x2 * cosA + z2 * sinA;
        double y3 =  y2;
        double z3 = -x2 * sinA + z2 * cosA;

        return Vec3.createVectorHelper(
                x3,
                y3 - SURFACE_SUBMERGE_FRAC * HITBOX_HEIGHT,
                z3);
    }

    /** Server only. Live laser owned by this eye segment, or null. */
    private EntityWormLaser activeLaser = null;
    /**
     * Server only. Consecutive ticks this segment has read as grounded.
     * isSegmentAirborne() flickers for a tick or two when the arc skims a
     * surface bump, so a raw last-tick edge would register each skim as a
     * fresh launch and re-roll the fire chance mid-arc. A launch only counts
     * as new after a sustained grounded streak. Initialised past the
     * threshold so the first-ever airborne tick counts as a launch.
     */
    private int groundedStreak = LAUNCH_EDGE_GROUNDED_TICKS;
    private static final int LAUNCH_EDGE_GROUNDED_TICKS = 10;

    // ── Blink state ────────────────────────────────────────────────────────
    private int blinkTimer     = 0;
    private int blinkHoldTimer = 0;
    private static final int BLINK_INTERVAL_MIN = 40;
    private static final int BLINK_INTERVAL_MAX = 120;
    private static final int BLINK_HOLD_TICKS   = 10;

    public void setBlinking(boolean val) {
        int f = this.dataWatcher.getWatchableObjectInt(DW_STATE_FLAGS);
        this.dataWatcher.updateObject(DW_STATE_FLAGS,
                val ? (f | FLAG_BLINKING) : (f & ~FLAG_BLINKING));
    }

    public boolean isBlinking() {
        return (this.dataWatcher.getWatchableObjectInt(DW_STATE_FLAGS) & FLAG_BLINKING) != 0;
    }

    // ── Roll (banking into turns) ──────────────────────────────────────────
    // Unlike rotationYaw/rotationPitch, roll has no built-in vanilla field or
    // network channel — it doesn't ride along on the S18PacketEntityTeleport
    // this class already sends every tick, so it needs its own explicit sync
    // (DW_ROLL) and its own snapshot/interpolate pair, public so the renderer
    // can read them the same way it reads rotationPitch/prevRotationPitch.
    public float roll     = 0.0F;
    public float prevRoll = 0.0F;

    private static final float MAX_ROLL       = 35.0F; // degrees, max bank angle
    /**
     * Yaw rate (degrees per tick) that maps to a FULL bank. Anchored to the
     * burrowing full-lock turn rate (MAX_TURN) so a maximum-rate turn
     * produces MAX_ROLL exactly — and stays correct if MAX_TURN is retuned.
     * The old formula (yawDelta × 2.2) looked plausible but was an order of
     * magnitude too weak: steering caps yawDelta at ~1.34°/tick, so the
     * hardest possible turn banked ~3°, invisibly — the 35° clamp was
     * unreachable. Airborne turns run slightly hotter than this reference
     * and simply clamp at MAX_ROLL.
     */
    private static final float FULL_BANK_YAW_RATE_DEG =
            (float) Math.toDegrees(EntityWormSegment.MAX_TURN); // qualified: MAX_TURN is declared further down, and a simple-name forward reference in a static initializer is a compile error
    private static final float ROLL_SMOOTHING = 0.15F; // 0..1, eases roll toward its target each tick

    // ── Segment spacing ────────────────────────────────────────────────────
    private static final int BUFFER_SIZE = 64;
    Vec3[] positions   = new Vec3[BUFFER_SIZE];
    int    bufferIndex = 0;
    int    filledSlots = 0;

    Vec3 parentPos = null;

    private Vec3 smoothPos = null;
    private static final double SMOOTH_ALPHA = 0.35;

    // ── Head movement state ────────────────────────────────────────────────
    public Vec3   velocity   = null;
    public double horizAngle = 0;
    public EntityPlayer targetPlayer = null;

    private enum HopState { BURROWING, AIRBORNE, DIVING }
    private HopState hopState    = HopState.BURROWING;
    private int      airTicks    = 0;
    private int      diveTicks   = 0;
    private int      hopCooldown = 100;

    // ── Tunable constants ──────────────────────────────────────────────────
    public static final float  HITBOX_HEIGHT         = 10.0F;
    public static final double SURFACE_SUBMERGE_FRAC = 0.5D;
    static final double SEGMENT_SPACING = HITBOX_HEIGHT;

    // ── Rebuild spiral (see rebuildChainIfNeeded) ──────────────────────────
    /** Radius of the underground helix replacement segments spawn along. */
    private static final double REBUILD_SPIRAL_RADIUS  = SEGMENT_SPACING * 2.0;
    /** Vertical drop per segment along the helix. */
    private static final double REBUILD_SPIRAL_DESCENT = SEGMENT_SPACING * 0.25;
    /**
     * Lowest allowed CENTRE y for a spawned segment: keeps the whole
     * hitbox (centre ± HITBOX_HEIGHT/2) above y=0. The helix's descent is
     * clamped here, flattening into a circle rather than stacking, which
     * satisfies "never below y=0" without giving up the spiral.
     */
    private static final double REBUILD_MIN_Y = HITBOX_HEIGHT;

    private static final double BURROW_SPEED = 0.35D;
    private static final double LAUNCH_SPEED = 1.2D;
    private static final double HORIZ_BOOST  = 0.9D;
    private static final double GRAVITY      = 0.04D;
    private static final double DIVE_SPEED   = 0.55D;

    private static final double MIN_TURN_RADIUS = 15.0D;
    private static final double MAX_TURN        = BURROW_SPEED / MIN_TURN_RADIUS;
    /** Airborne turn radius = MIN_TURN_RADIUS × this (double the ground radius). */
    private static final double AIR_TURN_RADIUS_MULT = 2.0D;

    private static final double LAUNCH_RANGE  = 6.0D;
    private static final int    HOP_COOLDOWN  = 240;
    private static final int    AIR_TIMEOUT   = (int)(2.0 * LAUNCH_SPEED / GRAVITY) + 20;
    private static final int    DIVE_DURATION = 40;

    private static final double BITE_RANGE      = 8.0D;
    private static final double BITE_ANGLE      = 35.0D;
    private static final int    BITE_PER_TICK   = 2;
    private static final int    BITE_STREAM_MIN = 5;
    private static final int    BITE_STREAM_MAX = 20;
    private static final float  BITE_SPREAD_DEG = 30.0F;
    private static final int    BITE_COOLDOWN   = 120;

    private static final int SPIT_FIRE_CHANCE    = 5;
    private static final int SPIT_COOLDOWN_MIN   = 20;
    private static final int SPIT_COOLDOWN_RANGE = 40;

    private static final double BITE_SPIT_SPEED_MIN   = 1.4D;
    private static final double BITE_SPIT_SPEED_RANGE = 0.3D;

    private static final float BODY_CONTACT_DAMAGE = 30.5F;
    private static final float HEAD_CONTACT_DAMAGE = 60.0F;
    private static final int   CONTACT_COOLDOWN    = 20;

    private static final float BODY_CONTACT_KB     = 0.8F;
    private static final float HEAD_CONTACT_KB     = 3.6F;
    private static final float CONTACT_KB_VERTICAL = 0.95F;

    private static final int SURFACE_CLEARANCE = 16;

    private static final int DEATH_TICKS_PER_SEG = 1;

    /**
     * Absolute tick (compared against ticksExisted) at which this body
     * segment explodes, stamped by the head's onDeath(). -1 = not scheduled.
     * Deliberately NOT saved to NBT: body segments are never saved at all,
     * and by the time the head's onDeath() runs, the head itself is dead and
     * will not be saved either, so the schedule can never need to survive a
     * reload.
     */
    private int scheduledDeathTick = -1;

    private static final int TARGET_REFRESH = 20;
    private int targetCooldown = 0;

    static final int MAX_SEGMENTS = 45;

    private static final float MAX_HEALTH = 2000.0F;

    // ── Constructors ───────────────────────────────────────────────────────

    /** Head constructor — no parent segment. Also the constructor the game
     *  uses when loading the (head-only) save entry back from disk. */
    public EntityWormSegment(World world) {
        this(world, null);
    }

    /**
     * Body-segment constructor.
     *
     * @param parentSegment the segment immediately ahead of this one, or
     *                      {@code null} for the head (seg 0).
     */
    public EntityWormSegment(World world, EntityWormSegment parentSegment) {
        super(world);
        this.parent = parentSegment;
        this.setSize(HITBOX_HEIGHT, HITBOX_HEIGHT);
        this.noClip = true;
        this.isImmuneToFire = true;
        // applyEntityAttributes() sets maxHealth but vanilla EntityLivingBase
        // initialises current health before our attribute change lands. A body
        // segment sitting at low HP could be killed by a stray vanilla damage
        // source, which would read as "parent died" to its child and unzip the
        // chain. Set full health immediately so the only paths to isDead are
        // the ones in the lifecycle model.
        this.setHealth(MAX_HEALTH);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
                .setBaseValue((double) MAX_HEALTH);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
                .setBaseValue(1.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_STATE_FLAGS, 0);
        this.dataWatcher.addObject(DW_ROLL, 0.0F);
        this.dataWatcher.addObject(DW_BOSS_HEALTH, (int) MAX_HEALTH);
        this.dataWatcher.addObject(DW_SEG_NUMBER, 0);
    }

    public void initAirborne() {
        this.hopState = HopState.AIRBORNE;
        this.airTicks = AIR_TIMEOUT;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  LIFECYCLE — the only code in this class that removes segments
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * The single removal decision for body segments, run first thing every
     * server tick. Returns true if this segment removed itself (callers must
     * stop ticking). Heads never remove themselves here — the head dies only
     * through real damage (vanilla onDeath) or external removal.
     */
    private boolean tickBodyLifecycle() {
        if (this.worldObj.isRemote || this.segNumber == 0) {
            return false;
        }

        // 1. Head was killed: staggered tail-to-head death explosion.
        //    While a schedule is stamped, parent state is deliberately ignored
        //    — upstream segments explode before us by design, and reacting to
        //    parent.isDead here would collapse the stagger into one tick.
        if (this.scheduledDeathTick != -1) {
            if (this.ticksExisted >= this.scheduledDeathTick) {
                this.worldObj.newExplosion(this,
                        this.posX, this.posY + this.height * 0.5, this.posZ,
                        0.0F, false, false);
                this.setDead();
                return true;
            }
            return false;
        }

        // 2. Parent gone. Covers every non-combat removal in one condition:
        //    parent chunk-unloaded (handler set isDead), parent removed by a
        //    command/another mod, reference never wired (bad construction),
        //    or reference null after a legacy save loaded a stale body entry.
        //    Only THIS segment is removed; the child finds this segment dead
        //    on its own next tick, so the chain unzips one segment per tick
        //    with no downstream writes from here.
        if (this.parent == null || this.parent.isDead) {
            this.setDead();
            return true;
        }

        return false;
    }

    /**
     * The single regrowth decision, run every server tick from
     * onLivingUpdate(). Implements exactly the spec: a segment with no
     * (live) daughter that is not the last segment regenerates the rest of
     * the worm. Covers combat tail-death, chunk-unloaded tails, and world
     * reload (head wakes with child == null) with one rule.
     */
    private void rebuildChainIfNeeded() {
        // A segment that is scheduled to die must NEVER regrow the chain.
        // Without this guard, the head-death stagger becomes an O(n²) spawn
        // storm: each tick, the segment whose child just exploded would
        // rebuild the entire tail (spiral math, 64-slot position buffers,
        // entity spawns, spawn packets), only for those fresh segments to
        // self-destruct next tick on the parent-dead check, whereupon the
        // next dying segment rebuilds ITS tail — ~1,000 spawn/despawn
        // cycles compressed into the 45-tick death animation.
        if (this.scheduledDeathTick != -1) {
            return;
        }

        if (this.child != null && this.child.isDead) {
            // The dead child removes itself from the world through the normal
            // entity update loop; we only drop our reference to it.
            this.child = null;
        }

        if (this.child != null || this.segNumber >= MAX_SEGMENTS) {
            return;
        }

        // ── Spiral spawn path ──────────────────────────────────────────────
        // Replacement segments are laid out along a descending helix rather
        // than stacked on one point. The helix is anchored so its first coil
        // point sits one SEGMENT_SPACING chord from the rebuilding segment,
        // and each subsequent point is one SEGMENT_SPACING step of 3D
        // arc-length further along — the same consecutive-segment separation
        // the follow system maintains, so feedChild() reels the coil into
        // the path smoothly instead of untangling a 44-segment pile-up.
        Vec3 anchor = findSlotAtSpacing();
        if (anchor == null) {
            anchor = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        }

        // Place the helix centre so the anchor lies ON the circle, at a
        // random phase, winding in a random direction.
        double theta   = this.rand.nextDouble() * Math.PI * 2.0;
        double winding = this.rand.nextBoolean() ? 1.0 : -1.0;
        double centreX = anchor.xCoord - REBUILD_SPIRAL_RADIUS * Math.cos(theta);
        double centreZ = anchor.zCoord - REBUILD_SPIRAL_RADIUS * Math.sin(theta);
        double curY    = Math.max(REBUILD_MIN_Y, anchor.yCoord);

        // Fallback position when a helix candidate is invalid (chunk not
        // loaded, or the position would put the hitbox below y=0). Stacking
        // on the last valid position is the one sanctioned exception to the
        // spiral.
        Vec3 lastValid = anchor;

        // Build the full replacement chain as linked Java objects first, then
        // spawn in a second pass — a segment must never tick before its child
        // reference is wired, or it would try to rebuild again on the same
        // tick and fork the chain.
        EntityWormSegment prev        = this;
        EntityWormSegment firstNewSeg = null;
        for (int s = this.segNumber + 1; s <= MAX_SEGMENTS; s++) {

            // Advance one SEGMENT_SPACING of arc-length along the helix:
            // drop by the descent (clamped at the floor), then rotate by the
            // angle whose chord makes the total 3D step exactly
            // SEGMENT_SPACING. When the descent clamps, the chord grows to
            // compensate and the helix flattens into a circle.
            double targetY = Math.max(REBUILD_MIN_Y, curY - REBUILD_SPIRAL_DESCENT);
            double stepDy  = curY - targetY;
            double chord   = Math.sqrt(Math.max(1.0,
                    SEGMENT_SPACING * SEGMENT_SPACING - stepDy * stepDy));
            theta += winding * 2.0 * Math.asin(
                    Math.min(1.0, chord / (2.0 * REBUILD_SPIRAL_RADIUS)));
            curY = targetY;

            double candX = centreX + REBUILD_SPIRAL_RADIUS * Math.cos(theta);
            double candZ = centreZ + REBUILD_SPIRAL_RADIUS * Math.sin(theta);
            double candY = curY;

            Vec3 spawnAt;
            int bx = MathHelper.floor_double(candX);
            int bz = MathHelper.floor_double(candZ);
            if (!this.worldObj.getChunkProvider().chunkExists(bx >> 4, bz >> 4)
                    || candY - HITBOX_HEIGHT * 0.5 < 0) {
                // The candidate falls in a chunk that isn't loaded (spawning
                // there would silently fail anyway — spawnEntityInWorld
                // refuses unloaded chunks) or below the world floor: stack
                // on the last valid position instead.
                spawnAt = lastValid;
            } else {
                // Keep the coil underground: cap the centre at the same
                // half-submerged height the burrow steering targets, using
                // THIS column's surface (safe to query — chunk verified
                // loaded above). The y=0 floor wins if the two conflict.
                int surfaceTop = getSurfaceY(bx, bz);
                double surfaceCap = (surfaceTop + 1.0)
                        - SURFACE_SUBMERGE_FRAC * HITBOX_HEIGHT
                        + (HITBOX_HEIGHT / 2.0);
                candY = Math.min(candY, surfaceCap);
                candY = Math.max(candY, REBUILD_MIN_Y);
                spawnAt = Vec3.createVectorHelper(candX, candY, candZ);
                lastValid = spawnAt;
            }

            EntityWormSegment seg = new EntityWormSegment(this.worldObj, prev);
            seg.segNumber = s;
            seg.dataWatcher.updateObject(DW_SEG_NUMBER, s);
            for (int i = 0; i < BUFFER_SIZE; i++) {
                seg.positions[i] = Vec3.createVectorHelper(
                        spawnAt.xCoord, spawnAt.yCoord, spawnAt.zCoord);
            }
            seg.bufferIndex = 0;
            seg.filledSlots = BUFFER_SIZE;
            seg.smoothPos   = spawnAt;
            seg.setPosition(spawnAt.xCoord, spawnAt.yCoord, spawnAt.zCoord);
            prev.child = seg;
            if (firstNewSeg == null) firstNewSeg = seg;
            prev = seg;
        }

        // Spawn the fully-linked chain. spawnEntityInWorld returns false if
        // the target chunk isn't loaded (forceSpawn unset) — such an entity
        // never enters the world, never ticks, and never becomes isDead, so a
        // parent left pointing at it would wait on a phantom child forever.
        // Unlink at the first failure; the last successfully spawned segment
        // rebuilds the remainder itself once conditions allow.
        EntityWormSegment cur         = firstNewSeg;
        EntityWormSegment lastSpawned = this;
        while (cur != null) {
            if (this.worldObj.spawnEntityInWorld(cur)) {
                lastSpawned = cur;
                cur = cur.child;
            } else {
                lastSpawned.child = null;
                break;
            }
        }
    }

    /**
     * Save gate. AnvilChunkLoader calls this per entity when writing a chunk
     * to disk (periodic auto-saves, unload-time saves, and shutdown saves).
     * Returning false silently omits the entity. Only the head persists; a
     * reloaded head wakes with child == null and rebuildChainIfNeeded()
     * regrows the entire body on its first ticks.
     */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        if (this.segNumber > 0) {
            return false;
        }
        return super.writeToNBTOptional(tag);
    }

    /**
     * Vanilla EntityLiving.despawnEntity() rolls a random chance each tick
     * and silently setDead()s mobs far from any player. The worm is long —
     * tail segments are routinely >128 blocks away during combat — and a
     * silent mid-chain despawn is indistinguishable from a real death to the
     * neighbours. Removal is exclusively governed by the lifecycle model.
     */
    @Override
    protected boolean canDespawn() {
        return false;
    }

    // ═══════════════════════════════════════════════════════════════════════

    // ── Block helpers ──────────────────────────────────────────────────────

    private boolean isSolid(int x, int y, int z) {
        return this.worldObj.getBlock(x, y, z).getMaterial().isSolid();
    }

    boolean isSegmentAirborne() {
        int bx = (int) Math.floor(this.posX);
        int by = (int) Math.floor(this.posY);
        int bz = (int) Math.floor(this.posZ);
        return !isSolid(bx, by, bz) && !isSolid(bx, by - 1, bz);
    }

    private boolean isNearSurface() {
        int bx = (int) Math.floor(this.posX);
        int by = (int) Math.floor(this.posY);
        int bz = (int) Math.floor(this.posZ);
        for (int i = 10; i <= SURFACE_CLEARANCE; i++) {
            if (isSolid(bx, by + i, bz)) return false;
        }
        return true;
    }

    private boolean hasReEnteredGround() {
        return isSolid(
                (int) Math.floor(this.posX),
                (int) Math.floor(this.posY),
                (int) Math.floor(this.posZ));
    }

    private int getSurfaceY(int bx, int bz) {
        int hv = this.worldObj.getHeightValue(bx, bz);
        if (hv > 1) {
            return hv - 1;
        }
        int startY = Math.min(255, (int) Math.floor(this.posY) + 64);
        for (int y = startY; y >= 0; y--) {
            if (isSolid(bx, y, bz)) return y;
        }
        return (int) Math.floor(this.posY);
    }

    private double getBurrowTargetY() {
        int bx = (int) Math.floor(this.posX);
        int bz = (int) Math.floor(this.posZ);
        int surfaceTopBlock = getSurfaceY(bx, bz);
        double surfaceBoundary = surfaceTopBlock + 1.0;
        double submergeDepth = SURFACE_SUBMERGE_FRAC * HITBOX_HEIGHT;
        return surfaceBoundary - submergeDepth + (HITBOX_HEIGHT / 2.0);
    }

    // ── Segment spacing ────────────────────────────────────────────────────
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

            double ddx = a.xCoord - b.xCoord;
            double ddy = a.yCoord - b.yCoord;
            double ddz = a.zCoord - b.zCoord;
            cumDist += Math.sqrt(ddx*ddx + ddy*ddy + ddz*ddz);

            if (cumDist >= SEGMENT_SPACING) return b;
            prev = curr;
        }
        return positions[bufferIndex % BUFFER_SIZE];
    }

    private void feedChild() {
        if (child == null || child.isDead) return;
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

        child.parentPos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        child.dataWatcher.updateObject(DW_BOSS_HEALTH,
                this.dataWatcher.getWatchableObjectInt(DW_BOSS_HEALTH));
        child.setPosition(child.smoothPos.xCoord, child.smoothPos.yCoord, child.smoothPos.zCoord);

        // Sync the child's position via the entity tracker: only players
        // actually tracking this child receive the packet. The old global
        // broadcast sent 44 segments × 20/s × EVERY player on the server —
        // including players in other dimensions and thousands of blocks
        // away — which scales into serious packet volume on a real server.
        if (this.worldObj instanceof net.minecraft.world.WorldServer) {
            ((net.minecraft.world.WorldServer) this.worldObj).getEntityTracker()
                    .func_151247_a(child, new S18PacketEntityTeleport(child));
        }
    }

    // ── Facing / rotation ──────────────────────────────────────────────────
    //
    // Rotation is handled with the same "snapshot at tick start, mutate once
    // mid-tick" pattern this class already uses for position via
    // lastTickPosX/prevPosX: see onUpdate() and onLivingUpdate() below for
    // the full sequencing. faceParent() itself only computes and assigns the
    // new rotationYaw/rotationPitch for THIS tick — it does not touch
    // prevRotation*, that's handled centrally so every code path (including
    // client-side network updates) goes through the same snapshot/normalize
    // sequence.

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

        this.rotationYaw   = (float)(Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        this.rotationPitch = (float)(-Math.atan2(dy, hd) * 180.0D / Math.PI);

        // ── Roll: bank into turns ──────────────────────────────────────────
        // prevRotationYaw still holds this tick's START-of-tick value here —
        // it was snapshotted at the top of onUpdate(), and normalizeRotation()
        // (which is the only other thing that touches it) doesn't run until
        // after this method returns. So this is a clean "how many degrees did
        // this segment actually turn this tick" measurement.
        float yawDelta   = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
        float rollTarget = -MAX_ROLL * (yawDelta / FULL_BANK_YAW_RATE_DEG);
        rollTarget = Math.max(-MAX_ROLL, Math.min(MAX_ROLL, rollTarget));
        // Ease toward the target rather than snapping straight to it — a
        // banking motion that lags a little behind the turn reads as
        // momentum/weight rather than a rigid, mechanical tilt.
        this.roll += (rollTarget - this.roll) * ROLL_SMOOTHING;
        this.dataWatcher.updateObject(DW_ROLL, this.roll);
    }

    // Naga-style wraparound correction: keeps prevRotationYaw/prevRotationPitch
    // within 180 degrees of the current value so interpolated rendering doesn't
    // whip the long way around when the angle crosses the +180/-180 boundary.
    // Safe to call multiple times per tick — once the difference is already
    // under 180 it's a no-op.
    private void normalizeRotation() {
        for (; rotationYaw - prevRotationYaw < -180F; prevRotationYaw -= 360F) {}
        for (; rotationYaw - prevRotationYaw >= 180F; prevRotationYaw += 360F) {}
        for (; rotationPitch - prevRotationPitch < -180F; prevRotationPitch -= 360F) {}
        for (; rotationPitch - prevRotationPitch >= 180F; prevRotationPitch += 360F) {}
    }

    // ── Tick ───────────────────────────────────────────────────────────────

    @Override
    public void onUpdate() {
        // Snapshot rotation at the START of this tick, on BOTH sides — the
        // same "prev = current, then current gets mutated later this tick"
        // pattern already used for position (lastTickPosX/prevPosX). This is
        // what the renderer's
        //   prevRotationPitch + (rotationPitch - prevRotationPitch) * partial
        // interpolates between. On the server this captures last tick's
        // faceParent() result before this tick's runs. On the client it
        // captures whatever the last received packet left in place.
        this.prevRotationYaw   = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
        this.prevRoll          = this.roll;

        // The one and only removal decision (see LIFECYCLE MODEL above).
        if (tickBodyLifecycle()) {
            return;
        }

        // Boss bar (client, head only).
        if (this.worldObj.isRemote && this.segNumber == 0) {
            BossStatus.setBossStatus(this, false);
        }

        super.onUpdate();

        // Safety-net wraparound fix, run unconditionally on BOTH sides after
        // every rotation mutation for this tick has already happened —
        // whether that mutation was our own server-side faceParent() call or
        // a client-side change applied by vanilla's packet interpolation
        // inside super.onUpdate(). Idempotent.
        normalizeRotation();
    }

    @Override
    public void onLivingUpdate() {
        this.fallDistance = 0;
        // Position is driven exclusively by our own movement code (head) or
        // feedChild (body). Zero ALL residual motion every tick: vanilla
        // moveEntityWithHeading inside super.onLivingUpdate() applies
        // motionX/Z, so any motion written onto this entity — knockback
        // being the main source — would otherwise displace it after our
        // positioning runs. See also addVelocity() below.
        this.motionX = 0;
        this.motionY = 0;
        this.motionZ = 0;

        // ── Boss-bar health sync — client only ─────────────────────────────
        // The isRemote guard is what keeps this display-only sync from ever
        // touching server health: setHealth(0) on a server body segment would
        // trip vanilla death logic and read as a parent-death to its child.
        // The synced==0 case (one tick before the head first publishes) is
        // skipped for the same reason on the client display copy.
        if (this.worldObj.isRemote) {
            int synced = this.dataWatcher.getWatchableObjectInt(DW_BOSS_HEALTH);
            if (synced > 0) {
                this.setHealth(synced);
                BossStatus.setBossStatus(this, false);
            }

            // roll has no vanilla network channel of its own, so read it
            // straight off the datawatcher every client tick.
            this.roll = this.dataWatcher.getWatchableObjectFloat(DW_ROLL);
        }

        // ── Head AI — server only ──────────────────────────────────────────
        if (!this.worldObj.isRemote && this.segNumber == 0) {

            // NOTE: no first-tick setHealth here. The constructor already
            // initialises full health for fresh spawns, and on a reload
            // vanilla restores the SAVED health from NBT (HealF) after
            // construction — the old `ticksExisted == 1` reset fired on
            // every reload (ticksExisted isn't persisted) and silently
            // full-healed the boss, discarding all damage dealt before the
            // save. The head is the one authoritative persistent entity;
            // its health persists like any mob's.

            this.dataWatcher.updateObject(DW_BOSS_HEALTH, (int) this.getHealth());

            if (targetCooldown <= 0) {
                targetPlayer = (EntityPlayer) this.worldObj.getClosestPlayerToEntity(this, 128);
                targetCooldown = TARGET_REFRESH;
            }
            targetCooldown--;

            if (velocity == null) {
                if (targetPlayer != null) {
                    double dx = targetPlayer.posX - this.posX;
                    double dz = targetPlayer.posZ - this.posZ;
                    horizAngle = Math.atan2(dz, dx);
                }
                velocity = Vec3.createVectorHelper(
                        Math.cos(horizAngle) * BURROW_SPEED,
                        0,
                        Math.sin(horizAngle) * BURROW_SPEED);
            }

            switch (hopState) {

                case BURROWING: {
                    if (targetPlayer != null) {
                        double dx = targetPlayer.posX - this.posX;
                        double dz = targetPlayer.posZ - this.posZ;

                        double desiredAngle = Math.atan2(dz, dx);
                        double angleDiff    = desiredAngle - horizAngle;
                        while (angleDiff >  Math.PI) angleDiff -= 2 * Math.PI;
                        while (angleDiff < -Math.PI) angleDiff += 2 * Math.PI;
                        horizAngle += Math.max(-MAX_TURN, Math.min(MAX_TURN, angleDiff));

                        double targetY   = getBurrowTargetY();
                        double dy        = targetY - this.posY;
                        double vertSpeed = Math.max(-BURROW_SPEED, Math.min(BURROW_SPEED, dy * 0.15));

                        velocity = Vec3.createVectorHelper(
                                Math.cos(horizAngle) * BURROW_SPEED,
                                vertSpeed,
                                Math.sin(horizAngle) * BURROW_SPEED);

                        double horizDist = Math.sqrt(dx*dx + dz*dz);
                        if (hopCooldown <= 0 && horizDist < LAUNCH_RANGE && isNearSurface()) {
                            // Deliberately NOT snapping horizAngle to
                            // desiredAngle here. faceParent() reads `velocity`
                            // to compute the head's rotation, so snapping to
                            // the exact player bearing at this instant made
                            // the head face straight at the player for the
                            // whole launch/airborne/dive arc instead of
                            // continuing to face wherever it was actually
                            // steering. Keeping the turn-limited horizAngle
                            // keeps the launch direction — and the facing —
                            // continuous with the worm's actual steering.
                            velocity = Vec3.createVectorHelper(
                                    Math.cos(horizAngle) * HORIZ_BOOST,
                                    LAUNCH_SPEED,
                                    Math.sin(horizAngle) * HORIZ_BOOST);
                            airTicks = AIR_TIMEOUT;
                            hopState = HopState.AIRBORNE;
                            break;
                        }

                        double bearingDiff = Math.toDegrees(Math.abs(desiredAngle - horizAngle));
                        if (bearingDiff > 180) bearingDiff = 360 - bearingDiff;

                        if (biteCooldown <= 0
                                && biteStreamTicks <= 0
                                && horizDist < BITE_RANGE
                                && bearingDiff < BITE_ANGLE) {
                            biteStreamTicks = BITE_STREAM_MIN
                                    + this.rand.nextInt(BITE_STREAM_MAX - BITE_STREAM_MIN + 1);
                            this.worldObj.playSoundAtEntity(
                                    this, "mob.slime.attack", 1.5F, 0.7F + this.rand.nextFloat() * 0.3F);
                        }

                        if (biteStreamTicks > 0) {
                            biteStreamTicks--;

                            int bx = (int) Math.floor(this.posX);
                            int bz = (int) Math.floor(this.posZ);
                            int scanY = (int) Math.floor(this.posY);
                            while (scanY < 255 && isSolid(bx, scanY, bz)) scanY++;
                            double originY = Math.max(this.posY + this.height * 0.5,
                                    scanY + 0.2);

                            double lateralOffset = (this.rand.nextDouble() * 2 - 1) * (this.width * 0.5);
                            double perpX = -Math.sin(horizAngle) * lateralOffset;
                            double perpZ =  Math.cos(horizAngle) * lateralOffset;
                            double originX = this.posX
                                    + Math.cos(horizAngle) * (this.width * 0.5) + perpX;
                            double originZ = this.posZ
                                    + Math.sin(horizAngle) * (this.width * 0.5) + perpZ;

                            for (int i = 0; i < BITE_PER_TICK; i++) {
                                EntityWyrmSpit spit = new EntityWyrmSpit(this.worldObj, this);
                                double jitterX = (this.rand.nextDouble() * 2 - 1) * this.width * 0.3;
                                double jitterZ = (this.rand.nextDouble() * 2 - 1) * this.width * 0.3;
                                spit.setPosition(originX + jitterX, originY, originZ + jitterZ);

                                double ddx      = targetPlayer.posX - (originX + jitterX);
                                double ddz      = targetPlayer.posZ - (originZ + jitterZ);
                                double flatDist = Math.sqrt(ddx*ddx + ddz*ddz);
                                double basePitch = Math.atan2(
                                        (targetPlayer.posY + targetPlayer.getEyeHeight()) - originY,
                                        flatDist);

                                double spreadYaw   = (this.rand.nextFloat() * 2 - 1) * BITE_SPREAD_DEG;
                                double spreadPitch = (this.rand.nextFloat() * 2 - 1) * BITE_SPREAD_DEG;
                                double yawRad   = horizAngle + Math.toRadians(spreadYaw);
                                double pitchRad = basePitch  + Math.toRadians(spreadPitch);

                                double cosP   = Math.cos(pitchRad);
                                double spitDx = Math.cos(yawRad) * cosP;
                                double spitDy = Math.sin(pitchRad);
                                double spitDz = Math.sin(yawRad) * cosP;

                                double len = Math.sqrt(spitDx*spitDx + spitDy*spitDy + spitDz*spitDz);
                                double spd = BITE_SPIT_SPEED_MIN + this.rand.nextDouble() * BITE_SPIT_SPEED_RANGE;
                                spit.motionX = (spitDx / len) * spd;
                                spit.motionY = (spitDy / len) * spd;
                                spit.motionZ = (spitDz / len) * spd;

                                this.worldObj.spawnEntityInWorld(spit);
                            }

                            if (biteStreamTicks % 20 == 0) {
                                this.worldObj.playSoundAtEntity(
                                        this, "mob.slime.attack", 1.0F,
                                        0.7F + this.rand.nextFloat() * 0.3F);
                            }

                            if (biteStreamTicks <= 0) {
                                biteCooldown = BITE_COOLDOWN;
                            }
                        }
                        biteCooldown = Math.max(0, biteCooldown - 1);

                    } else {
                        horizAngle += (Math.random() - 0.5) * MAX_TURN;
                        double targetY   = getBurrowTargetY();
                        double dy        = targetY - this.posY;
                        double vertSpeed = Math.max(-BURROW_SPEED, Math.min(BURROW_SPEED, dy * 0.15));
                        velocity = Vec3.createVectorHelper(
                                Math.cos(horizAngle) * BURROW_SPEED,
                                vertSpeed,
                                Math.sin(horizAngle) * BURROW_SPEED);
                    }

                    hopCooldown = Math.max(0, hopCooldown - 1);
                    break;
                }

                case AIRBORNE: {
                    double vy = velocity.yCoord - GRAVITY;
                    double vx = velocity.xCoord;
                    double vz = velocity.zCoord;

                    // Mid-air steering: the worm can turn while launched, but
                    // at DOUBLE the burrowing turn radius. Turn radius is
                    // r = speed / turnRate, so the per-tick turn cap is the
                    // CURRENT horizontal speed over (2 × MIN_TURN_RADIUS) —
                    // computed from actual speed, not BURROW_SPEED, since the
                    // launch boost moves faster horizontally than burrowing.
                    // Steering rotates the velocity's horizontal components
                    // in place (magnitude preserved, gravity untouched) and
                    // keeps horizAngle in sync so the dive and the facing
                    // (faceParent reads `velocity`) stay continuous — and the
                    // banking roll now happens mid-air too, for free.
                    if (targetPlayer != null) {
                        double horizSpeed = Math.sqrt(vx * vx + vz * vz);
                        if (horizSpeed > 1e-6) {
                            double desiredAngle = Math.atan2(
                                    targetPlayer.posZ - this.posZ,
                                    targetPlayer.posX - this.posX);
                            double angleDiff = desiredAngle - horizAngle;
                            while (angleDiff >  Math.PI) angleDiff -= 2 * Math.PI;
                            while (angleDiff < -Math.PI) angleDiff += 2 * Math.PI;

                            double maxTurnAir = horizSpeed
                                    / (MIN_TURN_RADIUS * AIR_TURN_RADIUS_MULT);
                            horizAngle += Math.max(-maxTurnAir,
                                    Math.min(maxTurnAir, angleDiff));

                            vx = Math.cos(horizAngle) * horizSpeed;
                            vz = Math.sin(horizAngle) * horizSpeed;
                        }
                    }

                    velocity = Vec3.createVectorHelper(vx, vy, vz);
                    airTicks--;

                    boolean pastApex = velocity.yCoord < 0;
                    if ((pastApex && hasReEnteredGround()) || airTicks <= 0) {
                        diveTicks = DIVE_DURATION;
                        hopState  = HopState.DIVING;
                    }
                    break;
                }

                case DIVING: {
                    double progress  = 1.0 - ((double) diveTicks / DIVE_DURATION);
                    double targetY   = getBurrowTargetY() - 3.0;
                    double dy        = targetY - this.posY;
                    double diveVert  = -DIVE_SPEED * (1.0 - progress);
                    double trackVert = Math.max(-BURROW_SPEED, Math.min(BURROW_SPEED, dy * 0.15));
                    double vertSpeed = diveVert + trackVert * progress;

                    velocity = Vec3.createVectorHelper(
                            Math.cos(horizAngle) * BURROW_SPEED,
                            vertSpeed,
                            Math.sin(horizAngle) * BURROW_SPEED);

                    diveTicks--;
                    if (diveTicks <= 0) {
                        hopState    = HopState.BURROWING;
                        hopCooldown = HOP_COOLDOWN + (int)(Math.random() * 60);
                    }
                    break;
                }
            }

            this.setPosition(
                    this.posX + velocity.xCoord,
                    this.posY + velocity.yCoord,
                    this.posZ + velocity.zCoord);
            this.noClip = true;
        }

        // ── Position buffer, regrowth, blink — server only ─────────────────
        // NOTE: faceParent()/feedChild() are NOT called from here — see the
        // block after super.onLivingUpdate() below. Calling them here meant
        // vanilla's own AI tick (look helper, move helper, etc.), which runs
        // inside super.onLivingUpdate() AFTER this block, could overwrite
        // rotationPitch/rotationYaw before the tick ends.
        if (!this.worldObj.isRemote) {

            positions[bufferIndex] = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
            bufferIndex = (bufferIndex + 1) % BUFFER_SIZE;
            if (filledSlots < BUFFER_SIZE) filledSlots++;

            // The one and only regrowth decision (see LIFECYCLE MODEL above).
            rebuildChainIfNeeded();

            if (segNumber == 0 || isEyeSegment()) {
                // An eye that is firing does not blink: force it open for the
                // whole beam, and restart the blink interval when the beam
                // ends so it doesn't slam shut the instant the laser stops.
                // (Suppressing the blink also keeps the glow overlay on for
                // the full beam — the renderer hides the overlay while
                // blinking — which reads as the firing eye staying lit.)
                boolean firingLaser = isEyeSegment()
                        && activeLaser != null && !activeLaser.isDead;
                if (firingLaser) {
                    if (isBlinking() || blinkHoldTimer > 0) {
                        setBlinking(false);
                        blinkHoldTimer = 0;
                    }
                    blinkTimer = Math.max(blinkTimer, BLINK_INTERVAL_MIN);
                } else if (blinkHoldTimer > 0) {
                    blinkHoldTimer--;
                    if (blinkHoldTimer == 0) {
                        setBlinking(false);
                        blinkTimer = BLINK_INTERVAL_MIN
                                + this.rand.nextInt(BLINK_INTERVAL_MAX - BLINK_INTERVAL_MIN + 1);
                    }
                } else if (blinkTimer > 0) {
                    blinkTimer--;
                } else {
                    setBlinking(true);
                    blinkHoldTimer = BLINK_HOLD_TICKS;
                }
            }
        }

        // ── Mouth segment behaviour ────────────────────────────────────────
        if (isMouthSegment()) {

            if (this.worldObj.isRemote) {
                // Emissive dust via the client-only helper — same colour
                // arguments as the old spawnParticle("reddust", …) call
                // (vanilla remaps r == 0 to 1.0, giving the familiar
                // red-orange), but full-bright so the tell is visible in the
                // dark. Safe to call from common code ONLY inside this
                // isRemote branch; see WormClientParticles.
                for (int i = 0; i < 2; i++) {
                    com.example.examplemod.particle.WormClientParticles.spawnEmissiveDust(
                            this.worldObj,
                            this.posX + (this.rand.nextDouble() - 0.5) * this.width,
                            this.posY + this.rand.nextDouble() * this.height,
                            this.posZ + (this.rand.nextDouble() - 0.5) * this.width,
                            0.0F, 1.0F, 0.0F);
                }
            }

            if (!this.worldObj.isRemote && isSegmentAirborne()) {
                if (spitCooldown > 0) {
                    spitCooldown--;
                } else {
                    if (this.rand.nextInt(SPIT_FIRE_CHANCE) == 0) {
                        EntityPlayer nearest = (EntityPlayer)
                                this.worldObj.getClosestPlayerToEntity(this, 48);
                        if (nearest != null) {
                            EntityWyrmSpit spit = new EntityWyrmSpit(this.worldObj, this);
                            spit.setPosition(this.posX,
                                    this.posY + this.getEyeHeight(), this.posZ);
                            spit.aimAt(nearest);
                            this.worldObj.spawnEntityInWorld(spit);
                            spitCooldown = SPIT_COOLDOWN_MIN + this.rand.nextInt(SPIT_COOLDOWN_RANGE);
                        }
                    }
                }
            }
        }

        // ── Eye segment laser — server only ────────────────────────────────
        // Roll the fire chance exactly once per genuine launch: the first
        // airborne tick that follows a sustained grounded streak (see
        // groundedStreak). Everything after the spawn — sweep, damage,
        // sound, beam sync, and termination when this segment lands or dies
        // — lives inside EntityWormLaser itself.
        if (isEyeSegment() && !this.worldObj.isRemote) {
            if (activeLaser != null && activeLaser.isDead) {
                activeLaser = null;
            }

            if (isSegmentAirborne()) {
                boolean genuineLaunch = groundedStreak >= LAUNCH_EDGE_GROUNDED_TICKS;
                groundedStreak = 0;
                if (genuineLaunch && activeLaser == null
                        && this.rand.nextFloat() < LASER_FIRE_CHANCE) {
                    EntityWormLaser laser = new EntityWormLaser(this.worldObj, this);
                    if (this.worldObj.spawnEntityInWorld(laser)) {
                        activeLaser = laser;
                    }
                }
            } else {
                groundedStreak++;
            }
        }

        super.onLivingUpdate();

        // ── Rotation + child feed — server only, run LAST ──────────────────
        // Deliberately placed AFTER super.onLivingUpdate() (vanilla
        // EntityLiving AI: look helper, move helper, etc.) so nothing in
        // vanilla's tick can overwrite rotationYaw/rotationPitch before we
        // compute and send them. feedChild() is here too since it reads/sends
        // this segment's finalized state for the tick.
        if (!this.worldObj.isRemote) {
            faceParent();
            normalizeRotation();
            feedChild();
        }
    }

    // ── Collision / damage ─────────────────────────────────────────────────

    @Override public void applyEntityCollision(Entity other) {}
    @Override protected void collideWithEntity(Entity other) {}
    @Override protected void collideWithNearbyEntities() {}

    @Override
    protected String getLivingSound() {
        return "examplemod:worm_ambient";
    }

    @Override
    protected String getHurtSound() {
        return "examplemod:worm_hurt";
    }

    @Override
    protected String getDeathSound() {
        return "examplemod:worm_roar";
    }

    private final java.util.HashMap<Integer, Integer> contactCooldowns =
            new java.util.HashMap<Integer, Integer>();

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (this.worldObj.isRemote) return;

        int id = player.getEntityId();
        int cooldown = contactCooldowns.containsKey(id) ? contactCooldowns.get(id) : 0;
        if (cooldown > 0) {
            contactCooldowns.put(id, cooldown - 1);
            return;
        }

        float damage     = (segNumber == 0) ? HEAD_CONTACT_DAMAGE : BODY_CONTACT_DAMAGE;
        float kbStrength = (segNumber == 0) ? HEAD_CONTACT_KB     : BODY_CONTACT_KB;

        player.attackEntityFrom(DamageSource.causeMobDamage(this), damage);

        double dx = player.posX - this.posX;
        double dz = player.posZ - this.posZ;
        double dist = Math.sqrt(dx*dx + dz*dz);
        if (dist > 1e-6) {
            player.motionX += (dx / dist) * kbStrength;
            player.motionY += CONTACT_KB_VERTICAL;
            player.motionZ += (dz / dist) * kbStrength;
            player.velocityChanged = true;
        }

        contactCooldowns.put(id, CONTACT_COOLDOWN);
    }

    @Override
    public void knockBack(Entity attacker, float strength,
                          double xRatio, double zRatio) {
        // Intentionally empty — worm position is driven by its own movement code.
    }

    /**
     * Intentionally empty. Overriding knockBack() alone does NOT stop
     * knockback in 1.7.10: player sprint-hits and the Knockback enchantment
     * (EntityPlayer.attackTargetEntityWithCurrentItem) and mob melee shoves
     * (EntityMob.attackEntityAsMob) all push the target by calling
     * addVelocity() directly, never touching knockBack(). Explosion push
     * comes through here too. The motion zeroing at the top of
     * onLivingUpdate() is the backstop for anything that writes motionX/Y/Z
     * without going through either method.
     */
    @Override
    public void addVelocity(double x, double y, double z) {
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    /**
     * All damage lands on the head. Body segments never take health damage
     * themselves — they play a hurt effect, then forward the (resistance-
     * scaled) amount up the parent chain. The chain walk is the ONLY head
     * lookup used anywhere in this class: entity IDs are not stable across
     * world reloads (the same integer can be reused for an unrelated entity),
     * so no ID-based lookup exists. If the walk cannot reach seg 0 the chain
     * is broken and this segment is one tick away from removing itself in
     * tickBodyLifecycle(); the hit is simply dropped.
     */
    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amount) {
        if (damageSource == DamageSource.inWall) return false;

        if (segNumber > 0) {
            float damageRes = this.isMouthSegmentPublic() ? 3.0F : 2.0F;

            EntityWormSegment apex = this;
            while (apex.parent != null && !apex.parent.isDead) {
                apex = apex.parent;
            }
            if (apex.segNumber != 0 || apex.isDead) {
                return false;
            }

            this.worldObj.playSoundAtEntity(this, this.getHurtSound(),
                    2.0F, 0.2F + this.rand.nextFloat() * 0.2F);
            super.attackEntityFrom(damageSource, 0);
            return apex.attackEntityFrom(damageSource, amount / damageRes);
        }

        return super.attackEntityFrom(damageSource, amount);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        this.segNumber = 0;
        this.setHealth(MAX_HEALTH);
        return data;
    }

    // ── Death (head only) ──────────────────────────────────────────────────

    /**
     * Head death is the only combat path that removes body segments, and it
     * does so exclusively by stamping scheduledDeathTick — the actual
     * explosion+removal happens inside each segment's own tickBodyLifecycle()
     * when its tick arrives, giving the tail-to-head death ripple.
     */
    @Override
    public void onDeath(DamageSource cause) {
        super.onDeath(cause);
        if (this.worldObj.isRemote || segNumber != 0) return;

        EntityWormSegment seg = this.child;
        while (seg != null) {
            int delay = (MAX_SEGMENTS - seg.segNumber) * DEATH_TICKS_PER_SEG;
            seg.scheduledDeathTick = seg.ticksExisted + delay;
            seg = seg.child;
        }

        int cx = MathHelper.floor_double(this.posX);
        int cz = MathHelper.floor_double(this.posZ);

        int rawY = MathHelper.floor_double(this.posY) - 1;
        int surfaceY = rawY;
        if (!this.worldObj.isAirBlock(cx, rawY + 1, cz)) {
            for (int scanY = rawY + 1; scanY < this.worldObj.getHeight(); scanY++) {
                if (this.worldObj.isAirBlock(cx, scanY, cz)
                        && this.worldObj.isAirBlock(cx, scanY + 1, cz)) {
                    surfaceY = scanY - 1;
                    break;
                }
            }
        }
        int cy = surfaceY;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                this.worldObj.setBlock(cx + dx, cy, cz + dz,
                        net.minecraft.init.Blocks.glowstone);
            }
        }

        ItemStack sword = new ItemStack(ExampleMod.WormSword);
        net.minecraft.entity.item.EntityItem drop = new net.minecraft.entity.item.EntityItem(
                this.worldObj, cx + 0.5, cy + 1.5, cz + 0.5, sword);
        drop.delayBeforeCanPickup = 20;
        drop.motionX = 0; drop.motionY = 0; drop.motionZ = 0;
        this.worldObj.spawnEntityInWorld(drop);

        ItemStack gem = new ItemStack(ExampleMod.DepthGem);
        net.minecraft.entity.item.EntityItem drop2 = new net.minecraft.entity.item.EntityItem(
                this.worldObj, cx + 0.5, cy + 1.5, cz + 0.5, gem);
        drop2.delayBeforeCanPickup = 20;
        drop2.motionX = 0; drop2.motionY = 0; drop2.motionZ = 0;
        this.worldObj.spawnEntityInWorld(drop2);

        ItemStack mirror = new ItemStack(ExampleMod.wyrmMirror);
        net.minecraft.entity.item.EntityItem drop3 = new net.minecraft.entity.item.EntityItem(
                this.worldObj, cx + 0.5, cy + 1.5, cz + 0.5, mirror);
        drop3.delayBeforeCanPickup = 20;
        drop3.motionX = 0; drop2.motionY = 0; drop2.motionZ = 0;
        this.worldObj.spawnEntityInWorld(drop3);

    }

    // ── NBT ────────────────────────────────────────────────────────────────
    // Only the head is ever saved (see writeToNBTOptional), and it persists
    // NOTHING custom. Every piece of chain state is reconstructed from
    // scratch on load (rebuildChainIfNeeded regrows the body), and every
    // piece of movement/combat state re-initialises correctly from its
    // defaults: velocity == null triggers the first-tick rebuild from the
    // current target, and hopState defaulting to BURROWING is the right
    // posture for a just-reloaded worm — it re-burrows to depth and resumes
    // hunting. Persisting mid-hop state (airTicks, diveTicks, bite stream…)
    // was never meaningful across a reload that resets everything else about
    // the fight anyway. Vanilla handles position, rotation, and — now that
    // the tick-1 reset is gone — health.

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        // Intentionally nothing custom.
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        // LOAD-BEARING legacy read — do not remove. Saves written before the
        // rewrite contain body-segment entries with a stored "segNumber".
        // Without restoring it, such an entry loads with the field
        // defaulting to 0, believes it is a HEAD, runs head AI, and rebuilds
        // a full chain — forking a duplicate worm out of every stale save.
        // With it restored, tickBodyLifecycle() sees a body segment with a
        // null parent and removes it on its first tick. New saves never
        // write the key; getInteger on the missing key returns 0 == head,
        // which is correct since the head is all new saves contain.
        this.segNumber = tag.getInteger("segNumber");
        this.dataWatcher.updateObject(DW_SEG_NUMBER, this.segNumber);
    }
}
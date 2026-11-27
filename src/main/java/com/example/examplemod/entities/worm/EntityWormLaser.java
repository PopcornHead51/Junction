package com.example.examplemod.entities.worm;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * The eye-segment laser as a standalone entity, following the same pattern as
 * an attached sweeping beam (owner-anchored, self-damaging, self-terminating):
 *
 *   • It is its own renderable entity with ignoreFrustumCheck = true and a
 *     large render distance, so the beam stays visible even when the owning
 *     eye segment — and the laser's own tiny hitbox — are outside the camera
 *     frustum. This is the fix for "beam disappears unless you look at the
 *     segment".
 *   • Each server tick it re-anchors its own position to the owner's centre,
 *     so the beam origin follows the segment through the launch arc, and the
 *     renderer re-derives the origin from the OWNER's interpolated position
 *     every frame, so there is zero visual lag between segment and beam.
 *   • It owns the whole attack: sweep-in toward the player, block raytrace,
 *     player intercept, damage with cooldown, and the beam sound.
 *
 * Lifecycle mirrors the worm's model: transient (never written to disk, and
 * killed immediately if a legacy save somehow deserializes one), and
 * self-terminating the moment its owner is gone, dead, or back underground.
 * The owning segment only holds a handle to prevent double-spawning; it never
 * needs to kill this entity explicitly — including on chunk unload, where the
 * unload handler killing the segment makes this entity remove itself on its
 * next tick via the owner check.
 *
 * Client/server split: the server keeps a direct object reference to the
 * owner (set in the spawn constructor); the client resolves the owner from
 * the entity ID shipped in the spawn data. The ID is only ever used within
 * this entity's short life on the client, so the ID-reuse-across-reloads
 * hazard that was purged from the segment class does not apply here.
 */
public class EntityWormLaser extends Entity implements IEntityAdditionalSpawnData {

    // Beam endpoint, synced to the client for rendering.
    private static final int DW_END_X = 20;
    private static final int DW_END_Y = 21;
    private static final int DW_END_Z = 22;

    // ── Tuning (moved verbatim from EntityWormSegment) ─────────────────────
    private static final float  DAMAGE            = 35.0F;
    private static final int    DMG_COOLDOWN      = 10;
    private static final double SWEEP_SPEED       = 0.05D;
    private static final double INITIAL_OFFSET    = 5.0D;
    private static final double MAX_RANGE         = 350.0D;
    private static final int    SOUND_INTERVAL    = 15;
    /** Safety net: no airborne stretch lasts anywhere near this long. */
    private static final int    HARD_LIFETIME_CAP = 600;

    /**
     * How far the beam extends along its direction before giving up on
     * finding terrain. isSegmentAirborne-style "shoot to the horizon" is not
     * possible here: vanilla World.rayTraceBlocks (func_147447_a) hard-caps
     * at 200 boundary-crossing iterations, and a diagonal ray crosses up to
     * ~3 boundaries per block travelled, so rays much beyond ~160 blocks
     * silently return null — which would make the beam draw straight through
     * terrain. 160 blocks (10 chunks) stays inside that budget and matches
     * the entity's tracking range, so no player can ever see a beam origin
     * whose ray is being truncated.
     */
    private static final double BEAM_MAX_LENGTH   = 160.0D;

    /**
     * Consecutive grounded ticks before the laser accepts that its owner has
     * really landed. isSegmentAirborne() samples two blocks at the segment's
     * feet and flickers "grounded" for a tick or two mid-arc whenever the
     * segment's path skims a surface bump — a one-tick kill condition made
     * lasers vanish in under a second. The dive re-entry is ~40 ticks, so a
     * 15-tick grace cannot keep the beam alive meaningfully underground.
     */
    private static final int    GROUNDED_GRACE    = 15;

    /** Server-side direct reference to the owning eye segment. */
    private EntityWormSegment ownerRef = null;
    /** Owner's entity ID, shipped to the client via spawn data. */
    private int ownerEntityId = -1;
    /**
     * Which of the owner's two eye sockets this beam fires from (true = the
     * model's +Z plate). Chosen ONCE at spawn — the eye closer to the target
     * player at fire time — and synced via spawn data. The socket's world
     * POSITION tracks the segment every tick, but the side never flips
     * mid-beam: re-picking per tick would make the beam visibly teleport
     * across the segment's face whenever the arc crosses the player.
     */
    private boolean eyePositiveZ = true;

    // ── Sweep state — server only ──────────────────────────────────────────
    private double  endX, endY, endZ;
    private boolean endInitialised = false;
    private int     damageCooldown = 0;
    private int     soundCooldown  = 0;
    /** Consecutive ticks the owner has read as grounded (see GROUNDED_GRACE). */
    private int     groundedTicks  = 0;

    public EntityWormLaser(World world) {
        super(world);
        this.setSize(0.1F, 0.1F);
        this.noClip             = true;
        this.isImmuneToFire     = true;
        this.ignoreFrustumCheck = true;
    }

    /** Server spawn constructor. */
    public EntityWormLaser(World world, EntityWormSegment owner) {
        this(world);
        this.ownerRef      = owner;
        this.ownerEntityId = owner.getEntityId();

        // Pick the eye socket closer to the target player at fire time.
        EntityPlayer target = (EntityPlayer)
                world.getClosestPlayerToEntity(owner, MAX_RANGE);
        Vec3 offPos = owner.getEyeSocketOffset(true,
                owner.rotationYaw, owner.rotationPitch, owner.roll);
        Vec3 offNeg = owner.getEyeSocketOffset(false,
                owner.rotationYaw, owner.rotationPitch, owner.roll);
        if (target != null) {
            double dPos = target.getDistanceSq(
                    owner.posX + offPos.xCoord,
                    owner.posY + offPos.yCoord,
                    owner.posZ + offPos.zCoord);
            double dNeg = target.getDistanceSq(
                    owner.posX + offNeg.xCoord,
                    owner.posY + offNeg.yCoord,
                    owner.posZ + offNeg.zCoord);
            this.eyePositiveZ = dPos <= dNeg;
        } else {
            this.eyePositiveZ = this.rand.nextBoolean();
        }

        Vec3 off = this.eyePositiveZ ? offPos : offNeg;
        double sx = owner.posX + off.xCoord;
        double sy = owner.posY + off.yCoord;
        double sz = owner.posZ + off.zCoord;
        this.setPosition(sx, sy, sz);
        // Sane pre-sweep endpoint so the very first rendered frames don't
        // draw a beam to (0,0,0) before the first server sweep tick lands.
        this.dataWatcher.updateObject(DW_END_X, (float) sx);
        this.dataWatcher.updateObject(DW_END_Y, (float) sy);
        this.dataWatcher.updateObject(DW_END_Z, (float) sz);
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(DW_END_X, 0.0F);
        this.dataWatcher.addObject(DW_END_Y, 0.0F);
        this.dataWatcher.addObject(DW_END_Z, 0.0F);
    }

    // ── Accessors for the renderer ─────────────────────────────────────────

    public float getBeamEndX() { return this.dataWatcher.getWatchableObjectFloat(DW_END_X); }
    public float getBeamEndY() { return this.dataWatcher.getWatchableObjectFloat(DW_END_Y); }
    public float getBeamEndZ() { return this.dataWatcher.getWatchableObjectFloat(DW_END_Z); }

    /**
     * Owner lookup. Server side uses the direct reference; client side
     * resolves the synced entity ID against the client world.
     */
    public EntityWormSegment getOwnerSegment() {
        if (!this.worldObj.isRemote) {
            return ownerRef;
        }
        if (ownerEntityId == -1) return null;
        Entity e = this.worldObj.getEntityByID(ownerEntityId);
        return (e instanceof EntityWormSegment) ? (EntityWormSegment) e : null;
    }

    // ── Tick ───────────────────────────────────────────────────────────────

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        if (this.worldObj.isRemote) {
            return;
        }

        // Self-termination. Owner gone/dead (combat, chunk unload via the
        // handler, anything) and the hard lifetime cap end the laser at once.
        // "Owner landed" deliberately does NOT: isSegmentAirborne() flickers
        // grounded for a tick or two whenever the arc skims terrain, so the
        // laser only accepts a landing after GROUNDED_GRACE consecutive
        // grounded ticks.
        EntityWormSegment owner = this.ownerRef;
        if (owner == null || owner.isDead
                || this.ticksExisted > HARD_LIFETIME_CAP) {
            this.setDead();
            return;
        }
        if (owner.isSegmentAirborne()) {
            groundedTicks = 0;
        } else if (++groundedTicks >= GROUNDED_GRACE) {
            this.setDead();
            return;
        }

        // Anchor to the chosen eye socket so the beam origin follows the
        // socket — not the segment centre — through the launch arc, using
        // the same transform math the renderer uses (getEyeSocketOffset).
        Vec3 socketOff = owner.getEyeSocketOffset(eyePositiveZ,
                owner.rotationYaw, owner.rotationPitch, owner.roll);
        double ox = owner.posX + socketOff.xCoord;
        double oy = owner.posY + socketOff.yCoord;
        double oz = owner.posZ + socketOff.zCoord;
        this.setPosition(ox, oy, oz);

        if (damageCooldown > 0) damageCooldown--;
        if (soundCooldown  > 0) soundCooldown--;

        EntityPlayer nearest = (EntityPlayer)
                this.worldObj.getClosestPlayerToEntity(this, MAX_RANGE);

        // ── Sweep the endpoint toward the player ───────────────────────────
        if (nearest != null) {
            double playerX = nearest.posX;
            double playerY = nearest.posY + nearest.getEyeHeight();
            double playerZ = nearest.posZ;

            if (!endInitialised) {
                // Start the beam offset to one side of the player and let it
                // sweep in — the telegraphed dodge window.
                double dx = playerX - ox;
                double dz = playerZ - oz;
                double hlen = Math.sqrt(dx*dx + dz*dz);
                double px = (hlen > 1e-6) ? -dz / hlen : 1;
                double pz = (hlen > 1e-6) ?  dx / hlen : 0;
                double side   = (this.rand.nextBoolean() ? 1 : -1);
                double offset = INITIAL_OFFSET + this.rand.nextDouble() * 2.0;
                endX = playerX + px * side * offset;
                endY = playerY;
                endZ = playerZ + pz * side * offset;
                endInitialised = true;
                soundCooldown  = 0;
            }

            double ex   = playerX - endX;
            double ey   = playerY - endY;
            double ez   = playerZ - endZ;
            double dist = Math.sqrt(ex*ex + ey*ey + ez*ez);
            if (dist > SWEEP_SPEED) {
                endX += (ex / dist) * SWEEP_SPEED;
                endY += (ey / dist) * SWEEP_SPEED;
                endZ += (ez / dist) * SWEEP_SPEED;
            } else {
                endX = playerX;
                endY = playerY;
                endZ = playerZ;
            }

            if (soundCooldown <= 0) {
                // Emitted BY this entity, anchored to the beam's emitter.
                // Volume must exceed 1.0F: server-side sound broadcasts only
                // reach players within (volume > 1 ? 16 * volume : 16)
                // blocks of the source. At the old 0.2F the packet was never
                // sent to anyone farther than 16 blocks from the eye segment
                // — i.e. nearly always, mid-hop — so the beam was silent.
                // 4.0F = 64-block audibility, covering normal combat range;
                // scale this constant to taste (it raises loudness up close
                // as well as reach).
                this.worldObj.playSoundAtEntity(this,
                        "examplemod:worm_beam", 4.0F,
                        0.8F + this.rand.nextFloat() * 0.3F);
                soundCooldown = SOUND_INTERVAL;
            }
        } else if (!endInitialised) {
            // No player in range and no sweep started: nothing to aim at.
            // Keep the endpoint pinned to the origin until one appears.
            endX = ox; endY = oy; endZ = oz;
        }

        // ── Trace the beam and apply damage ────────────────────────────────
        // The sweep point defines the beam's DIRECTION, not its length: the
        // ray extends from the origin through the sweep point and onward for
        // BEAM_MAX_LENGTH until it hits terrain, so the beam carves across
        // the landscape instead of terminating in mid-air a few blocks past
        // the target. This also makes the player intercept robust — the ray
        // passes through and beyond the player rather than ending right at
        // their hitbox boundary.
        Vec3 origin = Vec3.createVectorHelper(ox, oy, oz);

        double dirX = endX - ox;
        double dirY = endY - oy;
        double dirZ = endZ - oz;
        double dirLen = Math.sqrt(dirX*dirX + dirY*dirY + dirZ*dirZ);
        if (dirLen < 1e-6) {
            // Sweep point is sitting on the origin (no player yet): nothing
            // meaningful to trace this tick.
            this.dataWatcher.updateObject(DW_END_X, (float) ox);
            this.dataWatcher.updateObject(DW_END_Y, (float) oy);
            this.dataWatcher.updateObject(DW_END_Z, (float) oz);
            return;
        }

        double ndx = dirX / dirLen;
        double ndy = dirY / dirLen;
        double ndz = dirZ / dirLen;

        // Clamp the beam to LOADED chunks before raytracing. Server-side
        // World.getBlock goes through ChunkProviderServer.provideChunk,
        // which synchronously loads-from-disk or WORLD-GENERATES any missing
        // chunk — so an unclamped 160-block ray sweeping past the edge of
        // the loaded area is a main-thread chunk-generation pump, once per
        // tick, hitting different chunks as it sweeps: severe tick spikes.
        // Walking the ray in 4-block steps with chunkExists (a hashmap
        // lookup) is ~40 cheap checks; a diagonal ray can still clip a few
        // blocks of an unchecked corner chunk between samples, but that is
        // rare and costs one chunk load at worst, not one per tick.
        double beamLen = BEAM_MAX_LENGTH;
        for (double d = 4.0; d <= BEAM_MAX_LENGTH; d += 4.0) {
            int cx = ((int) Math.floor(ox + ndx * d)) >> 4;
            int cz = ((int) Math.floor(oz + ndz * d)) >> 4;
            if (!this.worldObj.getChunkProvider().chunkExists(cx, cz)) {
                beamLen = Math.max(4.0, d - 4.0);
                break;
            }
        }

        Vec3 farEnd = Vec3.createVectorHelper(
                ox + ndx * beamLen,
                oy + ndy * beamLen,
                oz + ndz * beamLen);

        // vanilla World.rayTraceBlocks (func_147447_a) MUTATES its start
        // vector, destructively marching it along the ray as it steps block
        // boundaries — after the call it holds roughly the hit point, not
        // the origin. Feeding the mutated vector into calculateIntercept
        // produced a near-zero-length test segment that could never cross
        // the player's box: this was the longstanding "laser never hits"
        // bug, present in the old inline code too. The trace gets a
        // throwaway copy; `origin` stays pristine for the intercept below.
        Vec3 traceStart = Vec3.createVectorHelper(ox, oy, oz);
        MovingObjectPosition blockHit = this.worldObj.rayTraceBlocks(traceStart, farEnd, false);
        Vec3 solidSurface = (blockHit != null) ? blockHit.hitVec : farEnd;

        Vec3 beamEnd = solidSurface;
        if (nearest != null) {
            AxisAlignedBB bb = nearest.boundingBox.expand(0.2, 0.2, 0.2);
            MovingObjectPosition playerHit = bb.calculateIntercept(origin, solidSurface);
            if (playerHit != null) {
                beamEnd = playerHit.hitVec;
                if (damageCooldown <= 0) {
                    // Damage is attributed to the owning segment, so the
                    // player's death message and any damage-source logic see
                    // the worm, not an invisible beam entity.
                    nearest.attackEntityFrom(
                            DamageSource.causeMobDamage(owner), DAMAGE);
                    damageCooldown = DMG_COOLDOWN;
                }
            }
        }

        this.dataWatcher.updateObject(DW_END_X, (float) beamEnd.xCoord);
        this.dataWatcher.updateObject(DW_END_Y, (float) beamEnd.yCoord);
        this.dataWatcher.updateObject(DW_END_Z, (float) beamEnd.zCoord);
    }

    // ── Entity plumbing ────────────────────────────────────────────────────

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean isInRangeToRenderDist(double distanceSq) {
        // The beam can span hundreds of blocks; the entity's own tiny hitbox
        // must not be the thing that culls it.
        double range = Math.max(256.0D, MAX_RANGE);
        return distanceSq < range * range;
    }

    // ── Persistence: transient, never saved ────────────────────────────────

    /**
     * Never written to disk — same gate the worm's body segments use. The
     * laser is meaningless without its live owner reference, which cannot
     * survive a reload.
     */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return false;
    }

    /** Legacy-save safety: if one somehow deserializes, remove it at once. */
    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.setDead();
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        // Intentionally empty — see writeToNBTOptional.
    }

    // ── Spawn data (client sync of the owner link) ─────────────────────────

    /** Which eye socket this beam fires from — for the renderer. */
    public boolean isPositiveZEye() {
        return eyePositiveZ;
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(ownerEntityId);
        buffer.writeBoolean(eyePositiveZ);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.ownerEntityId = buffer.readInt();
        this.eyePositiveZ  = buffer.readBoolean();
    }
}
package com.example.examplemod.client.audio;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A non-attenuated looping sound that follows the wyrm head entity.
 *
 * Volume starts at 0.1 (the sound engine discards truly-zero-volume sounds
 * before the first update()) and fades up to targetVolume over FADE_IN_TICKS.
 * When {@link #beginFadeOut()} is called the volume ramps back down and the
 * sound marks itself done so the engine cleans it up automatically.
 *
 * {@link #stop()} is a hard cut used when switching tracks immediately
 * (e.g. player respawn).
 */
@SideOnly(Side.CLIENT)
public class WyrmBossMusicSound extends MovingSound {

    // The head entity this sound tracks. Checked for null / isDead every tick.
    public final Entity entity;

    // Volume we're fading toward (set in constructor).
    private final float targetVolume;

    // How much volume changes per tick during fade in or fade out.
    private static final float FADE_STEP = 0.02F;

    // True once beginFadeOut() or stop() has been called.
    private boolean fadingOut = false;

    // Debug heartbeat counter.
    private int debugTick = 0;

    // -------------------------------------------------------------------------

    public WyrmBossMusicSound(Entity entity, ResourceLocation sound,
                               float volume, float pitch) {
        super(sound);
        this.entity       = entity;
        // NONE = no distance attenuation; music is heard at full volume from anywhere.
        this.field_147666_i = ISound.AttenuationType.NONE;
        this.targetVolume = volume;
        // Must start > 0 or the sound engine discards the sound before the
        // first update() tick, so we never get a chance to fade it in.
        this.volume          = 0.1F;
        this.field_147663_c  = pitch;   // pitch field in MovingSound

        System.out.println("[WyrmMusic] Created for "
                + entity.getClass().getSimpleName()
                + "  sound=" + sound);
    }

    // -------------------------------------------------------------------------

    @Override
    public void update() {
        boolean doDebug = false;

        // If the entity vanished or died, start fading out automatically.
        if (this.entity == null || this.entity.isDead) {
            if (!this.fadingOut) {
                System.out.println("[WyrmMusic] Entity gone – auto fade-out.");
                this.fadingOut = true;
            }
        }

        if (this.fadingOut) {
            this.volume -= FADE_STEP;
            if (this.volume <= 0.0F) {
                this.volume      = 0.0F;
                this.donePlaying = true;
            }
            return;
        }

        // Fade in toward target volume.
        if (this.volume < this.targetVolume) {
            this.volume = Math.min(this.volume + FADE_STEP, this.targetVolume);
        }

        if (doDebug) {
            System.out.println("[WyrmMusic] update:"
                    + " vol="   + String.format("%.2f", this.volume)
                    + " fade="  + this.fadingOut
                    + " done="  + this.donePlaying
                    + " boss="  + this.entity.getClass().getSimpleName());
        }

        // Keep sound position pinned to the head so the engine doesn't
        // attenuate it by distance (NONE attenuation makes this a no-op for
        // volume, but it's good practice to keep the coords current).
        this.xPosF = (float) this.entity.posX;
        this.yPosF = (float) this.entity.posY;
        this.zPosF = (float) this.entity.posZ;
    }

    // -------------------------------------------------------------------------
    // Control API
    // -------------------------------------------------------------------------

    /**
     * Graceful fade-out.  The sound engine will remove the sound once
     * {@link #donePlaying} becomes true.
     */
    public void beginFadeOut() {
        this.fadingOut = true;
    }

    /**
     * Hard-stop.  Use when you need the music to cut immediately
     * (e.g. player respawn, dimension change).
     */
    public void stop() {
        this.donePlaying = true;
    }

    public boolean isDonePlaying() {
        return this.donePlaying;
    }
}

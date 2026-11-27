package com.example.examplemod.client.audio;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.entity.Entity;

import com.example.examplemod.entities.worm.EntityWormSegment;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Client-side ticker that manages wyrm boss music.
 *
 * <h3>How it decides to play music</h3>
 * Each tick, {@link #update()} scans the client's loaded entity list for an
 * {@link EntityWormSegment} that is the head ({@code segNumber == 0}), is alive,
 * has a non-null {@code targetPlayer}, and is within {@link #BOSS_MUSIC_RANGE}
 * blocks of the local player.  If one is found and no boss music is already
 * playing, a {@link WyrmBossMusicSound} is started.
 *
 * <h3>How it decides to stop</h3>
 * Music fades out gracefully when:
 * <ul>
 *   <li>The head entity is dead or unloaded (the sound handles this itself
 *       via the {@code entity.isDead} check in {@link WyrmBossMusicSound#update()}).</li>
 *   <li>No head is in range on a given tick.</li>
 *   <li>The local player dies ({@link #onPlayerDied()} is called by the handler).</li>
 *   <li>Music volume is set to 0 in options.</li>
 * </ul>
 *
 * <h3>What this class does NOT do</h3>
 * It has no ambient/menu/record logic — those belong to vanilla or your own
 * ambient system.  It is purely a boss-music manager.
 */
@SideOnly(Side.CLIENT)
public class WyrmMusicTicker {

    // ── Constants ─────────────────────────────────────────────────────────────

    /**
     * Sound event name registered in your sounds.json.
     * Change this string to match whatever key you register under
     * {@code assets/examplemod/sounds.json}.
     */
    private static final String WYRM_BOSS_SOUND = "examplemod:wyrm_boss_music";

    /**
     * Maximum distance (blocks) from the player to the wyrm head for the
     * music to play.  Because the wyrm burrows and its head is often hundreds
     * of blocks away in the XZ plane, 256 is generous — tune down if you want
     * the music to cut out when the worm wanders off.
     */
    private static final double BOSS_MUSIC_RANGE = 256.0;

    // ── Fields ────────────────────────────────────────────────────────────────

    private final Minecraft mc;

    /** Currently playing boss music, or null. */
    private WyrmBossMusicSound currentBossMusic = null;

    /** Debug heartbeat — one log line every DEBUG_INTERVAL ticks. */
    private int debugTickCounter = 0;
    private static final int DEBUG_INTERVAL = 100;

    // ── Constructor ───────────────────────────────────────────────────────────

    public WyrmMusicTicker(Minecraft mc) {
        this.mc = mc;
    }

    // ── Main update ───────────────────────────────────────────────────────────

    /**
     * Called every client tick (not while paused) by {@link WyrmMusicHandler}.
     */
    public void update() {
        boolean doDebug = false;



        // Bail if the player isn't in a world yet.
        if (this.mc.thePlayer == null || this.mc.theWorld == null) {
            hardStopBossMusic();
            return;
        }

        // Bail if music is muted.
        if (this.mc.gameSettings.getSoundLevel(SoundCategory.MUSIC) == 0.0F) {
            hardStopBossMusic();
            return;
        }

        // ── Prune stale sound handle ──────────────────────────────────────────
        // The sound engine may have removed it (e.g. the OGG finished, or the
        // entity died and the sound faded itself to donePlaying).
        if (this.currentBossMusic != null
                && !this.mc.getSoundHandler().isSoundPlaying(this.currentBossMusic)) {
            if (doDebug) System.out.println("[WyrmMusic] Sound stopped externally – clearing handle.");
            this.currentBossMusic = null;
        }

        // ── Find an active wyrm head in range ─────────────────────────────────
        EntityWormSegment activeHead = findActiveHead(doDebug);

        if (doDebug) {
            System.out.println("[WyrmMusic] activeHead=" + (activeHead != null ? activeHead.getEntityId() : "null")
                    + "  bossMusic=" + (currentBossMusic != null
                    ? currentBossMusic.getPositionedSoundLocation() + " playing="
                    + mc.getSoundHandler().isSoundPlaying(currentBossMusic)
                    : "null"));
        }

        if (activeHead != null) {
            // ── A fight is live ───────────────────────────────────────────────

            // If the current sound is tracking a *different* entity (shouldn't
            // normally happen — there's only one wyrm — but be safe), switch it.
            if (this.currentBossMusic != null
                    && this.currentBossMusic.entity != activeHead) {
                System.out.println("[WyrmMusic] Head entity changed – hard switching track.");
                this.currentBossMusic.stop();
                this.currentBossMusic = null;
            }

            // Start music if nothing is playing yet.
            if (this.currentBossMusic == null) {
                startBossMusic(activeHead);
            }

        } else {
            // ── No active boss in range ───────────────────────────────────────

            // Graceful fade-out if something is still playing.
            if (this.currentBossMusic != null && !this.currentBossMusic.isDonePlaying()) {
                if (doDebug) System.out.println("[WyrmMusic] Fight ended – fading out.");
                this.currentBossMusic.beginFadeOut();
                // Keep the handle until donePlaying so we don't restart the music
                // on the very next tick while the fade is still running.
            }

            // Once the fade finished, null the handle.
            if (this.currentBossMusic != null && this.currentBossMusic.isDonePlaying()) {
                System.out.println("[WyrmMusic] Fade complete – handle cleared.");
                this.currentBossMusic = null;
            }
        }
    }

    // ── Public control API ────────────────────────────────────────────────────

    /**
     * Called by the handler when the local player dies so the music stops
     * immediately rather than fading (the death screen has its own sounds).
     */
    public void onPlayerDied() {
        System.out.println("[WyrmMusic] Player died – hard stop.");
        hardStopBossMusic();
    }

    /** True while boss music is playing (not yet done / not fading out). */
    public boolean isPlayingBossMusic() {
        return this.currentBossMusic != null && !this.currentBossMusic.isDonePlaying();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private EntityWormSegment findActiveHead(boolean doDebug) {
        if (this.mc.theWorld == null || this.mc.thePlayer == null) return null;

        for (Entity entity : (List<Entity>) this.mc.theWorld.loadedEntityList) {

            if (!(entity instanceof EntityWormSegment)) continue;
            EntityWormSegment seg = (EntityWormSegment) entity;

            // Only the head drives the fight.
            if (seg.segNumber != 0) continue;

            // Dead = not an active fight.
            // NOTE: seg.targetPlayer is a server-only field and is always null
            // on the client copy of the entity — do NOT check it here.
            if (seg.isDead || seg.getHealth() <= 0) continue;

            // Range check: don't play music if the worm is far away.
            double dist = seg.getDistanceToEntity(this.mc.thePlayer);
            if (dist > BOSS_MUSIC_RANGE) {
                if (doDebug) System.out.println(
                        "[WyrmMusic] Head in world but out of range (" + String.format("%.1f", dist) + " > " + BOSS_MUSIC_RANGE + ")");
                continue;
            }

            if (doDebug) System.out.println("[WyrmMusic] Found head seg id=" + seg.getEntityId()
                    + " health=" + seg.getHealth()
                    + " dist=" + String.format("%.1f", seg.getDistanceToEntity(this.mc.thePlayer)));

            return seg;  // found a valid, in-range head
        }
        return null;
    }

    private void startBossMusic(EntityWormSegment head) {
        net.minecraft.util.ResourceLocation soundLoc =
                new net.minecraft.util.ResourceLocation(WYRM_BOSS_SOUND);

        this.currentBossMusic = new WyrmBossMusicSound(head, soundLoc, 1.0F, 1.0F);
        this.mc.getSoundHandler().playSound(this.currentBossMusic);

    }

    /**
     * Immediately marks the current sound as done (no fade).
     * Used for player death, dimension change, or mute.
     */
    private void hardStopBossMusic() {
        if (this.currentBossMusic != null) {
            this.currentBossMusic.stop();
            this.currentBossMusic = null;
        }
    }
}
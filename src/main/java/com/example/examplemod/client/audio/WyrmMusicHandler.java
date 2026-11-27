package com.example.examplemod.client.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * FML event subscriber that:
 * <ol>
 *   <li>Drives {@link WyrmMusicTicker#update()} every client tick.</li>
 *   <li>Suppresses vanilla MUSIC events while boss music is playing so the
 *       game's normal music loop doesn't interrupt the boss track.</li>
 *   <li>Hard-stops boss music when the local player dies.</li>
 * </ol>
 *
 * <h3>Registration</h3>
 * In your {@code @Mod} class {@code preInit} (or {@code init}) method:
 * <pre>
 *   // Client-side only — guard with FMLCommonSetupEvent or a proxy
 *   MinecraftForge.EVENT_BUS.register(new WyrmMusicHandler());
 * </pre>
 * Or register it inside your {@code ClientProxy.init()}.  Never register it
 * server-side — all referenced classes are {@code @SideOnly(CLIENT)}.
 *
 * <h3>sounds.json entry</h3>
 * Add the following to {@code assets/examplemod/sounds.json} so the engine
 * can locate your boss track OGG:
 * <pre>
 *   "wyrm_boss_music": {
 *     "category": "music",
 *     "sounds": [
 *       { "name": "examplemod:music/wyrm_boss", "stream": true }
 *     ]
 *   }
 * </pre>
 * Drop the OGG file at:
 * {@code assets/examplemod/sounds/music/wyrm_boss.ogg}
 *
 * Use {@code "stream": true} for music tracks (avoids loading the whole file
 * into memory at once) and set {@code "category": "music"} so the track
 * respects the in-game Music volume slider.
 */
@SideOnly(Side.CLIENT)
public class WyrmMusicHandler {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final WyrmMusicTicker musicTicker = new WyrmMusicTicker(this.mc);

    // Whether the player was alive on the previous tick — used to detect
    // the moment of death so we fire onPlayerDied() exactly once.
    private boolean wasAlive = true;

    // ── Tick handler ──────────────────────────────────────────────────────────

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onClientTick(TickEvent.ClientTickEvent event) {

        // Only act at the end of the tick, not the beginning.
        if (event.phase != TickEvent.Phase.END) return;

        // Nothing to do if no player is loaded.
        if (this.mc.thePlayer == null) {
            wasAlive = true;  // reset for next world load
            return;
        }

        // ── Death detection ───────────────────────────────────────────────────
        // getHealth() returns 0 (or negative) while the death screen is up.
        boolean aliveNow = this.mc.thePlayer.getHealth() > 0.0F;
        if (wasAlive && !aliveNow) {
            // Player just died this tick.
            musicTicker.onPlayerDied();
        }
        wasAlive = aliveNow;

        // ── Drive the ticker ──────────────────────────────────────────────────
        // Don't tick while paused; do tick even while dead so the fade-out
        // that onPlayerDied() started can complete gracefully.
        if (!this.mc.isGamePaused()) {
            musicTicker.update();
        }
    }

    // ── Sound intercept ───────────────────────────────────────────────────────

    /**
     * Cancels any incoming vanilla MUSIC-category sound while the wyrm boss
     * track is playing, preventing the normal game music from restarting and
     * clashing with the boss track.
     *
     * <p>This mirrors the pattern used by The Aether and The Betweenlands:
     * returning {@code event.result = null} cancels the sound play request.
     */
    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onPlaySound(PlaySoundEvent17 event) {

        ISound sound = event.result;
        if (sound == null) return;

        // Only intercept the MUSIC category (background music).
        if (event.category != SoundCategory.MUSIC) return;

        // While boss music is active, block any vanilla music from starting.
        if (musicTicker.isPlayingBossMusic()) {
            // Allow our own boss sound through — it is already managed by the
            // ticker and should never be cancelled here.
            String name = sound.getPositionedSoundLocation().toString();
            if (!name.equals("examplemod:wyrm_boss_music")) {
                event.result = null;
            }
        }
    }
}

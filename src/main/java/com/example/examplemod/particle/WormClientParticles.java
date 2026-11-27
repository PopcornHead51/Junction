package com.example.examplemod.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

/**
 * Client-only particle spawner. This class exists to keep every client-only
 * import (Minecraft, EffectRenderer, EntityFX subclasses) OUT of the common
 * entity classes: a dedicated server strips client classes from the jar, and
 * referencing them directly in common code risks a NoClassDefFoundError at
 * class-link time. Common code may safely CALL these static methods from
 * inside a worldObj.isRemote branch — the JVM links lazily, so this class is
 * only ever loaded on the client, where the branch actually executes. (If
 * your mod uses a ClientProxy/CommonProxy pair and you prefer routing through
 * it, these methods slot into the ClientProxy verbatim.)
 */
@SideOnly(Side.CLIENT)
public final class WormClientParticles {

    private WormClientParticles() {}

    /**
     * Spawn an emissive dust mote, honouring the player's particle setting
     * the same way vanilla RenderGlobal.doSpawnParticle does: "minimal"
     * spawns nothing, "decreased" randomly drops one third.
     */
    public static void spawnEmissiveDust(World world,
                                         double x, double y, double z,
                                         float r, float g, float b) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.effectRenderer == null || mc.theWorld == null) return;

        int setting = mc.gameSettings.particleSetting;
        if (setting == 1 && world.rand.nextInt(3) == 0) setting = 2;
        if (setting > 1) return;

        mc.effectRenderer.addEffect(
                new EntityEmissiveDustFX(world, x, y, z, r, g, b));
    }
}
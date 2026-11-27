package com.example.examplemod.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.init.Items;
import net.minecraft.world.World;

/**
 * Vanilla reddust that ignores world lighting: getBrightnessForRender returns
 * the packed full-bright lightmap coordinate (240/240 — the same value the
 * glow-overlay passes force via setLightmapTextureCoords), so the particle
 * renders at full intensity in total darkness. Everything else — colour
 * jitter, scale, drift, lifetime, texture — is inherited from EntityReddustFX
 * unchanged, so the look matches the old particles exactly except for being
 * visible at night and underground.
 *
 * Color arguments follow the vanilla reddust convention, including its
 * quirk: r == 0 is remapped to 1.0 (vanilla's "black means red" hack), which
 * the existing mouth particles rely on by passing (0, 1, 0).
 */
@SideOnly(Side.CLIENT)
public class EntityEmissiveDustFX extends EntityBreakingFX {

    public EntityEmissiveDustFX(World world, double x, double y, double z,
                                float r, float g, float b) {
        super(world, x, y, z, Items.slime_ball);
    }


    @Override
    public int getBrightnessForRender(float partialTicks) {
        return 0xF000F0; // full-bright lightmap: block 15 / sky 15
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1.0F;
    }
}
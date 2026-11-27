package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityDragonBase;
import com.example.examplemod.entities.EntityLightningDragon;
import com.example.examplemod.enums.EnumLightningDragonAnimations;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

/**
 * Renderer for EntityLightningDragon.
 * dragonType=2 → LIGHTNING textures.
 *
 * Overrides doRender to draw the lightning breath beam from head to target
 * using LightningBoltRenderer (1.7.10 port of Mekanism LightningRender).
 * Mirrors I&F RenderLightningDragon.doRender() exactly.
 */
@SideOnly(Side.CLIENT)
public class RenderLightningDragon extends RenderDragonBase {

    private final LightningBoltRenderer boltRenderer = new LightningBoltRenderer();

    public RenderLightningDragon() {
        super(buildModel(), 2);
    }

    private static IceAndFireTabulaModel<EntityLightningDragon> buildModel() {
        IceAndFireTabulaModel<EntityLightningDragon> base =
                EnumLightningDragonAnimations.GROUND.lightningdragon_model;
        if (base == null) throw new RuntimeException(
                "[ExampleMod] RenderLightningDragon: models not loaded yet.");
        base.tabulaAnimator = new LightningDragonTabulaModelAnimator();
        return base;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTick) {
        super.doRender(entity, x, y, z, entityYaw, partialTick);

        if (!(entity instanceof EntityLightningDragon)) return;
        EntityLightningDragon dragon = (EntityLightningDragon) entity;
        if (!dragon.hasLightningTarget()) return;

        // Distance cull — same as I&F
        double dist = Minecraft.getMinecraft().thePlayer != null
                ? Minecraft.getMinecraft().thePlayer.getDistanceToEntity(dragon) : 0;
        if (dist > Math.max(256, Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16F)) return;

        Vec3 headPos = dragon.getHeadPosition();
        float tx = dragon.getLightningTargetX();
        float ty = dragon.getLightningTargetY();
        float tz = dragon.getLightningTargetZ();
        Vec3 target = Vec3.createVectorHelper(tx, ty, tz);

        // Scale bolt size to dragon size — mirrors I&F energyScale logic
        float energyScale = 0.4F * dragon.getRenderSize();
        float boltSize = 0.05F * clamp(0.5F + energyScale * (2F - 0.5F), 0.5F, 2F);

        GL11.glPushMatrix();
        // I&F translates to entity pos, then translates back to world for the bolt
        GL11.glTranslated(x, y, z);
        GL11.glTranslated(-dragon.posX, -dragon.posY, -dragon.posZ);

        boltRenderer.render(headPos, target, boltSize);

        GL11.glPopMatrix();
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : v > max ? max : v;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return super.getEntityTexture(entity);
    }
}
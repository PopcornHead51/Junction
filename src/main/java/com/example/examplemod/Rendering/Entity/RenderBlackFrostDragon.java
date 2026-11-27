package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IIceAndFireTabulaModelAnimator;
import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityBlackFrostDragon;
import com.example.examplemod.enums.EnumIceDragonAnimations;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/**
 * 1.7.10 renderer for EntityBlackFrostDragon.
 *
 * The Black Frost dragon reuses the ice dragon tabula model and animator —
 * exactly as RenderBlackFrostDragon in I&F 1.12.2 does (it inherits from
 * the same base model class as EntityIceDragon).
 *
 * It has its own fixed body texture and eye glow texture instead of the
 * per-variant/per-stage texture system used by EntityIceDragon.  The eye
 * glow is rendered as a second pass with full brightness (no lighting),
 * mirroring I&F's LayerGenericGlowing.
 *
 * dragonType is passed as 1 (ICE) so that the male-overlay slot in
 * RenderDragonBase.getEntityTexture() is not reached — this class overrides
 * getEntityTexture() entirely anyway, so the value only affects the shadow
 * size constant (same as any ice dragon).
 */
@SideOnly(Side.CLIENT)
public class RenderBlackFrostDragon extends RenderDragonBase {

    /** Body texture — place at resources/assets/examplemod/textures/entity/dread/black_frost.png */
    public static final ResourceLocation TEXTURE =
            new ResourceLocation("examplemod", "textures/mob/dread/black_frost.png");

    /** Eye glow overlay — place at resources/assets/examplemod/textures/mob/dread/black_frost_eyes.png */
    public static final ResourceLocation TEXTURE_EYES =
            new ResourceLocation("examplemod", "textures/mob/dread/black_frost_eyes.png");

    private static final int DRAGON_TYPE_ICE = 1;

    public RenderBlackFrostDragon() {
        super(buildModel(), DRAGON_TYPE_ICE);
    }

    private static IceAndFireTabulaModel<EntityBlackFrostDragon> buildModel() {
        // Reuse the ice dragon's ground-pose tabula model and animator.
        // Safe to cast: EnumIceDragonAnimations stores ModelBase but the
        // actual instance is always IceAndFireTabulaModel<EntityIceDragon>.
        // EntityBlackFrostDragon extends EntityIceDragon so the animator is
        // fully compatible.
        @SuppressWarnings("unchecked")
        IceAndFireTabulaModel<EntityBlackFrostDragon> base =
                (IceAndFireTabulaModel<EntityBlackFrostDragon>)
                        (IceAndFireTabulaModel<?>) EnumIceDragonAnimations.GROUND.icedragon_model;
        if (base == null) {
            throw new RuntimeException(
                    "[ExampleMod] RenderBlackFrostDragon: ice dragon tabula models not yet "
                            + "loaded. Ensure EnumIceDragonAnimations.initializeIceDragonModels() is "
                            + "called before registering entity renderers.");
        }
        // IceDragonTabulaModelAnimator is typed <EntityIceDragon> but the field
        // expects <EntityBlackFrostDragon>.  The cast is safe: EntityBlackFrostDragon
        // extends EntityIceDragon, and the animator only ever accesses EntityIceDragon
        // fields/methods, so no ClassCastException can occur at runtime.
        @SuppressWarnings("unchecked")
        IIceAndFireTabulaModelAnimator<EntityBlackFrostDragon> animator =
                (IIceAndFireTabulaModelAnimator<EntityBlackFrostDragon>)
                        (IIceAndFireTabulaModelAnimator<?>) new IceDragonTabulaModelAnimator();
        base.tabulaAnimator = animator;
        return base;
    }

    // -------------------------------------------------------------------------
    // Texture — fixed, never varies by stage/gender/variant
    // -------------------------------------------------------------------------

    @Override
    protected ResourceLocation getEntityTexture(EntityLivingBase entity) {
        return TEXTURE;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    // -------------------------------------------------------------------------
    // Eye glow pass — mirrors I&F LayerGenericGlowing.
    // Rendered inside the active dragon GL matrix (same as RenderDragonEyes
    // for normal dragons) via renderEquippedItems().
    // -------------------------------------------------------------------------

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        // Normal layer content (rider rendering etc.) from RenderDragonBase
        super.renderEquippedItems(entity, partialTicks);

        // Eye glow: render the same model a second time with full brightness
        // and additive blending, ignoring world lighting.
        org.lwjgl.opengl.GL11.glDepthMask(false);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND);
        org.lwjgl.opengl.GL11.glBlendFunc(
                org.lwjgl.opengl.GL11.GL_ONE,
                org.lwjgl.opengl.GL11.GL_ONE);

        // Save current lightmap co-ordinates and force full brightness
        net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(
                net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit,
                240F, 240F);
        org.lwjgl.opengl.GL11.glColor4f(1F, 1F, 1F, 1F);

        // Bind the eye texture and re-render the model at the same pose
        this.bindTexture(TEXTURE_EYES);
        this.mainModel.render(
                entity,
                0F, 0F,
                (float) entity.ticksExisted + partialTicks,
                0F, 0F,
                0.0625F);

        // Restore GL state
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_BLEND);
        org.lwjgl.opengl.GL11.glDepthMask(true);
    }
}
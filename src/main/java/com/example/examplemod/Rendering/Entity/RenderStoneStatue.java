package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityStoneStatue;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderStoneStatue extends RenderLiving {

    // Stone block texture — used as the base and overlay
    private static final ResourceLocation STONE_TEXTURE =
            new ResourceLocation("textures/blocks/stone.png");

    // Grey tint values for stone colour
    private static final float STONE_R = 0.54F;
    private static final float STONE_G = 0.54F;
    private static final float STONE_B = 0.54F;

    // Suppress per-frame log spam: only log once per entity ID
    private final java.util.Set<Integer> logged = new java.util.HashSet<Integer>();

    public RenderStoneStatue(ModelBase baseModel) {
        super(baseModel, 0.3F);
        setRenderPassModel(baseModel);
    }

    // ── Texture ───────────────────────────────────────────────────────
    // Base pass always uses the stone texture.
    // Pass 1 (shouldRenderPass) re-renders with the ORIGINAL mob texture
    // tinted grey — this gives the "stone" look while preserving shape detail.

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return STONE_TEXTURE;
    }

    // ── Model ─────────────────────────────────────────────────────────

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing,
                               float limbSwingAmount, float ageInTicks,
                               float netHeadYaw, float headPitch, float scale) {
        if (!(entity instanceof EntityStoneStatue)) {
            super.renderModel(entity, limbSwing, limbSwingAmount,
                    ageInTicks, netHeadYaw, headPitch, scale);
            return;
        }
        EntityStoneStatue statue = (EntityStoneStatue) entity;
        ModelBase model = getModelForStatue(statue);

        model.setRotationAngles(0F, 0F, ageInTicks,
                statue.statueYaw, statue.statuePitch, scale, entity);
        if (model instanceof ModelBiped) {
            ((ModelBiped) model).isRiding = false;
            ((ModelBiped) model).isSneak  = false;
        }
        model.render(entity, 0F, 0F, ageInTicks,
                statue.statueYaw, statue.statuePitch, scale);
    }

    // ── Multi-pass (troll pattern) ────────────────────────────────────
    // Pass 1: render the original mob texture tinted grey + full bright
    // Pass 2: cleanup

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (!(entity instanceof EntityStoneStatue)) return -1;
        EntityStoneStatue statue = (EntityStoneStatue) entity;

        if (pass == 1) {
            // Bind the original mob texture (or player skin / fallback)
            ResourceLocation originalTex = getOriginalTexture(statue);
            if (originalTex != null) {
                Minecraft.getMinecraft().getTextureManager().bindTexture(originalTex);
            } else {
                Minecraft.getMinecraft().getTextureManager().bindTexture(STONE_TEXTURE);
            }

            GL11.glEnable(GL11.GL_BLEND);
            // Multiplicative blend: darkens toward stone colour
            GL11.glBlendFunc(GL11.GL_DST_COLOR, GL11.GL_ZERO);
            GL11.glDisable(GL11.GL_LIGHTING);

            int bright = 61680;
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    (float)(bright % 65536),
                    (float)(bright / 65536));

            GL11.glColor4f(STONE_R, STONE_G, STONE_B, 1.0F);
            return 1;
        }

        if (pass == 2) {
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            int brightness = entity.getBrightnessForRender(0.0F);
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    (float)(brightness % 65536),
                    (float)(brightness / 65536));
        }

        return -1;
    }

    // ── Helpers ───────────────────────────────────────────────────────

    /**
     * Reconstruct the original entity from the stored NBT snapshot so we
     * can ask RenderManager for its renderer and model.
     * Returns null for players (handled separately) or on any failure.
     */
    private EntityLivingBase buildGhostEntity(EntityStoneStatue statue) {
        String typeName = statue.getEntityTypeName();
        if (typeName == null || typeName.isEmpty() || "Player".equals(typeName)) return null;

        net.minecraft.nbt.NBTTagCompound nbt = statue.entitySnapshot;
        boolean first = logged.add(statue.getEntityId());

        if (nbt == null || nbt.hasNoTags()) {
            if (first) System.out.println("[RenderStoneStatue] buildGhostEntity: snapshot empty for type=" + typeName);
            return null;
        }

        try {
            Entity e = EntityList.createEntityFromNBT(nbt, statue.worldObj);
            if (first) System.out.println("[RenderStoneStatue] buildGhostEntity: NBT reconstruct -> "
                    + (e != null ? e.getClass().getName() : "null"));
            if (e instanceof EntityLivingBase) {
                EntityLivingBase ghost = (EntityLivingBase) e;
                ghost.rotationYaw   = statue.statueYaw;
                ghost.rotationPitch = statue.statuePitch;
                return ghost;
            } else {
                if (first) System.out.println("[RenderStoneStatue] buildGhostEntity: result not EntityLivingBase");
            }
        } catch (Exception ex) {
            if (first) { System.out.println("[RenderStoneStatue] buildGhostEntity EXCEPTION: " + ex); ex.printStackTrace(); }
        }
        return null;
    }

    /**
     * Get the model for this statue.
     * Players -> fresh ModelBiped.
     * Others  -> main model from the original entity's renderer.
     * Fallback -> this renderer's own mainModel (player-shaped).
     */
    private ModelBase getModelForStatue(EntityStoneStatue statue) {
        boolean first = !logged.contains(statue.getEntityId());

        if ("Player".equals(statue.getEntityTypeName())) {
            if (first) System.out.println("[RenderStoneStatue] getModelForStatue: Player -> ModelBiped");
            return new ModelBiped(0F, 0F, 64, 32);
        }

        EntityLivingBase ghost = buildGhostEntity(statue);
        if (ghost == null) {
            if (first) System.out.println("[RenderStoneStatue] getModelForStatue: ghost null, using mainModel");
            return this.mainModel;
        }

        Render renderer = RenderManager.instance.getEntityRenderObject(ghost);
        if (first) System.out.println("[RenderStoneStatue] getModelForStatue: renderer="
                + (renderer != null ? renderer.getClass().getName() : "null"));

        if (renderer instanceof RendererLivingEntity) {
            try {
                java.lang.reflect.Field f;
                try {
                    f = RendererLivingEntity.class.getDeclaredField("mainModel");
                } catch (NoSuchFieldException ex) {
                    f = RendererLivingEntity.class.getDeclaredField("field_77045_g");
                }
                f.setAccessible(true);
                ModelBase model = (ModelBase) f.get(renderer);
                if (first) System.out.println("[RenderStoneStatue] getModelForStatue: mainModel="
                        + (model != null ? model.getClass().getName() : "null"));
                if (model != null) return model;
            } catch (Exception ex) {
                if (first) { System.out.println("[RenderStoneStatue] mainModel field EXCEPTION: " + ex); ex.printStackTrace(); }
            }
        }

        if (first) System.out.println("[RenderStoneStatue] getModelForStatue: fallback to mainModel");
        return this.mainModel;
    }

    /**
     * Get the original mob's texture for the overlay pass.
     * For players: load skin by username.
     * For mobs: ask the mob's renderer.
     */
    private ResourceLocation getOriginalTexture(EntityStoneStatue statue) {
        if ("Player".equals(statue.getEntityTypeName())) {
            return getPlayerSkin(statue);
        }

        EntityLivingBase ghost = buildGhostEntity(statue);
        if (ghost == null) return null;

        Render renderer = RenderManager.instance.getEntityRenderObject(ghost);
        if (!(renderer instanceof RendererLivingEntity)) return null;

        try {
            java.lang.reflect.Method m;
            try {
                m = RendererLivingEntity.class.getDeclaredMethod("getEntityTexture", Entity.class);
            } catch (NoSuchMethodException ex) {
                m = RendererLivingEntity.class.getDeclaredMethod("func_110775_a", Entity.class);
            }
            m.setAccessible(true);
            return (ResourceLocation) m.invoke(renderer, ghost);
        } catch (Exception ex) {
            return null;
        }
    }

    private ResourceLocation getPlayerSkin(EntityStoneStatue statue) {
        String name = statue.getPlayerName();
        if (name == null || name.isEmpty()) return new ResourceLocation("textures/entity/steve.png");
        try {
            ResourceLocation skin = net.minecraft.client.entity.AbstractClientPlayer
                    .getLocationSkin(name);
            if (skin != null) return skin;
        } catch (Exception e) { /* fall through */ }
        return new ResourceLocation("textures/entity/steve.png");
    }
}
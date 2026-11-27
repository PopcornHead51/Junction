package com.example.examplemod.Rendering.Entity;


import com.example.examplemod.Rendering.RenderDragonArmor;
import com.example.examplemod.entities.EntityDragonBase;
import com.example.examplemod.entities.RenderDragonEyes;
import com.example.examplemod.enums.EnumDragonTextures;
import com.google.common.collect.Maps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RenderDragonBase extends RenderLiving {

    private static final Map<String, ResourceLocation> LAYERED_TEXTURE_CACHE = Maps.newHashMap();
    private final int dragonType;

    public RenderDragonBase(ModelBase model, int dragonType) {
        super(model, 0.15F);
        this.dragonType = dragonType;
    }

    // ---------------------------------------------------------------------
    // Visibility
    // ---------------------------------------------------------------------


    // ---------------------------------------------------------------------
    // Pre-render
    // ---------------------------------------------------------------------

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTick) {
        EntityDragonBase dragon = (EntityDragonBase) entity;

        this.shadowSize = dragon.getRenderSize() / 3F;

        float pitch = dragon.prevDragonPitch +
                (dragon.getDragonPitch() - dragon.prevDragonPitch) * partialTick;

        GL11.glRotatef(pitch, 1F, 0F, 0F);
        GL11.glScalef(shadowSize, shadowSize, shadowSize);
    }

    // ---------------------------------------------------------------------
    // Rendering
    // ---------------------------------------------------------------------

    // Override doRender(Entity) — this is func_76986_a, the method the game
    // actually calls. doRender(EntityLivingBase) has a different obfuscated
    // name and is NOT what RenderManager dispatches to.
    @Override
    public void doRender(net.minecraft.entity.Entity entity, double x, double y,
                         double z, float yaw, float partialTicks) {

        if (!(entity instanceof EntityDragonBase)) {
            super.doRender(entity, x, y, z, yaw, partialTicks);
            return;
        }
        EntityDragonBase dragon = (EntityDragonBase) entity;

        super.doRender(entity, x, y, z, yaw, partialTicks);
        // Eyes and rider are rendered inside renderEquippedItems
        // which RenderLiving calls within the active dragon GL matrix.
    }

    // ---------------------------------------------------------------------
    // Texture
    // ---------------------------------------------------------------------

    protected ResourceLocation getEntityTexture(EntityLivingBase entity) {
        EntityDragonBase dragon = (EntityDragonBase) entity;

        String key =
                dragon.getVariantName(dragon.getVariant()) + " " +
                        dragon.getDragonStage() +
                        dragon.isModelDead() +
                        dragon.isMale() +
                        dragon.isSkeletal() +
                        dragon.isSleeping() +
                        dragon.isBlinking();

        ResourceLocation texture = LAYERED_TEXTURE_CACHE.get(key);

        if (texture == null) {
            texture = new ResourceLocation("iceandfire", "dragonTexture_" + key);

            List<ResourceLocation> layers = new ArrayList<ResourceLocation>();
            layers.add(EnumDragonTextures.getTextureFromDragon(dragon));

            if (dragon.isMale() && !dragon.isSkeletal()) {
                if (dragonType == 0) {
                    layers.add(EnumDragonTextures.getDragonEnum(dragon).FIRE_MALE_OVERLAY);
                } else if (dragonType == 1) {
                    layers.add(EnumDragonTextures.getDragonEnum(dragon).ICE_MALE_OVERLAY);
                } else if (dragonType == 2) {
                    layers.add(EnumDragonTextures.getDragonEnum(dragon).LIGHTNING_MALE_OVERLAY);
                }
            } else {
                layers.add(EnumDragonTextures.Armor.EMPTY.FIRETEXTURE);
            }

            // LayeredTexture takes String[] of texture paths
            String[] layerPaths = new String[layers.size()];
            for (int i = 0; i < layers.size(); i++) {
                layerPaths[i] = layers.get(i).toString();
            }
            LayeredTexture layeredTexture = new LayeredTexture(layerPaths);
            Minecraft.getMinecraft().getTextureManager().loadTexture(texture, layeredTexture);

            LAYERED_TEXTURE_CACHE.put(key, texture);
        }

        return texture;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.getEntityTexture((EntityLivingBase) entity);
    }

    // -------------------------------------------------------------------------
    // Rider rendering — called via renderEquippedItems which RenderLiving
    // invokes INSIDE the active entity GL matrix (after translate, rotateCorpse,
    // preRenderCallback). At this point bone.postRender() correctly enters
    // bone-local world space, exactly like the troll's shouldRenderPass eye glow.
    // -------------------------------------------------------------------------

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        // Dragon eyes — rendered here so they run inside the active dragon
        // GL matrix, not after it has been popped in doRender.
        if (entity instanceof EntityDragonBase) {
          //  RenderDragonEyes.render(this.mainModel, (EntityDragonBase) entity, partialTicks);
        }

        // Base class renders dragon held items / armor
        super.renderEquippedItems(entity, partialTicks);

        if (!(entity instanceof EntityDragonBase)) return;
        EntityDragonBase dragon = (EntityDragonBase) entity;

        // Only render in bone space for the controlling passenger (tamed + owner + saddle).
        // Grabbed prey (ANIMATION_SHAKEPREY) are rendered by vanilla at the position
        // set by updateRiderPosition — no bone-space override needed or wanted.
        net.minecraft.entity.Entity riderEntity = dragon.getControllingPassenger();
        if (!(riderEntity instanceof net.minecraft.entity.player.EntityPlayer)) return;
        net.minecraft.entity.player.EntityPlayer player =
                (net.minecraft.entity.player.EntityPlayer) riderEntity;

        // Suppress vanilla render for this player
        com.example.examplemod.proxy.ClientProxy.currentDragonRiders
                .add(player.getUniqueID());

        // Fix 1: skip rendering our own model in first-person view
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        if (player == mc.thePlayer && mc.gameSettings.thirdPersonView == 0) return;

        // ── Seat bone: BodyUpper ──────────────────────────────────────────
        // position=(0, 11.6, -10), offset=(-3, -1.8, 0), dims=6x7x7
        net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer bone =
                ((com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel<?>)
                        this.mainModel).getCube("BodyUpper");
        if (bone == null) return;

        // ── Player renderer + model ───────────────────────────────────────
        net.minecraft.client.renderer.entity.Render rawRender =
                renderManager.getEntityRenderObject(player);
        if (!(rawRender instanceof net.minecraft.client.renderer.entity.RendererLivingEntity))
            return;
        net.minecraft.client.renderer.entity.RendererLivingEntity playerRenderer =
                (net.minecraft.client.renderer.entity.RendererLivingEntity) rawRender;

        net.minecraft.client.model.ModelBase playerModel = null;
        try {
            java.lang.reflect.Field f;
            try {
                f = net.minecraft.client.renderer.entity.RendererLivingEntity.class
                        .getDeclaredField("mainModel");
            } catch (NoSuchFieldException ex) {
                f = net.minecraft.client.renderer.entity.RendererLivingEntity.class
                        .getDeclaredField("field_77045_g");
            }
            f.setAccessible(true);
            playerModel = (net.minecraft.client.model.ModelBase) f.get(playerRenderer);
        } catch (Exception e) { return; }
        if (playerModel == null) return;

        // ── Skin ─────────────────────────────────────────────────────────
        net.minecraft.util.ResourceLocation skin = null;
        if (player instanceof net.minecraft.client.entity.AbstractClientPlayer) {
            skin = ((net.minecraft.client.entity.AbstractClientPlayer) player)
                    .getLocationSkin();
        }
        if (skin == null) skin = new net.minecraft.util.ResourceLocation(
                "textures/entity/steve.png");

        // ── Animation: sitting pose, zero limb swing ──────────────────────
        final float scale      = 0.0625F;
        final float ageInTicks = (float) player.ticksExisted + partialTicks;
        final float netHeadYaw = player.rotationYawHead - dragon.renderYawOffset;
        final float headPitch  = player.rotationPitch;

        // dragonScale = the scale applied by preRenderCallback
        float dragonScale = dragon.getRenderSize() / 3F;

        GL11.glPushMatrix();

        // Enter bone-local space (inside the already-active dragon matrix)
        bone.postRender(scale);

        // Undo preRenderCallback's glScalef(dragonScale) so player renders
        // at normal (1 block = 1 unit) size. No Y-flip needed — the dragon
        // renderer (RenderLiving) does not apply glScalef(-1,-1,1).
        GL11.glScalef(1F / dragonScale, 1F / dragonScale, 1F / dragonScale);

        // ── RenderPlayer cast (needed for armor + held item + baubles) ────
        net.minecraft.client.renderer.entity.RenderPlayer rp =
                (playerRenderer instanceof net.minecraft.client.renderer.entity.RenderPlayer)
                        ? (net.minecraft.client.renderer.entity.RenderPlayer) playerRenderer : null;

        // ── Seat position ─────────────────────────────────────────────────
        // Ground truth from testing: with SEAT_Y=0 and no Y-flip, baubles from
        // func_77029_c render at the correct bone position (they use bipedBody.
        // postRender() which puts them at Y=0 in bone space). The player model
        // was sunk into the dragon, meaning we need positive Y to push UP.
        // SEAT_Y: increase to raise player up from the bone surface.
        // SEAT_Z: positive = toward tail; BodyUpper box mid = 3.5 * scale.
        final float SEAT_Y = 0.8F;       // tune: + raises player up
        final float SEAT_Z = 3.5F * scale; // mid-back of BodyUpper box

        // ── Head yaw correction ───────────────────────────────────────────
        // rotateCorpse baked 180° into the space: correct for it.
        final float correctedHeadYaw = player.rotationYawHead
                + dragon.renderYawOffset - 180.0F;

        // ── Swing animation ───────────────────────────────────────────────
        final float swingProgress = player.prevSwingProgress
                + (player.swingProgress - player.prevSwingProgress) * partialTicks;

        // ── Render player model ───────────────────────────────────────────
        if (playerModel instanceof net.minecraft.client.model.ModelBiped) {
            ((net.minecraft.client.model.ModelBiped) playerModel).isRiding = true;
        }
        net.minecraft.client.Minecraft.getMinecraft()
                .getTextureManager().bindTexture(skin);

        GL11.glTranslatef(0F, SEAT_Y, SEAT_Z);

        playerModel.setRotationAngles(swingProgress, 0F, ageInTicks,
                correctedHeadYaw, headPitch, scale, player);
        playerModel.render(player, swingProgress, 0F, ageInTicks,
                correctedHeadYaw, headPitch, scale);

        // ── Armor ─────────────────────────────────────────────────────────
        if (rp != null && player instanceof net.minecraft.client.entity.AbstractClientPlayer) {
            net.minecraft.item.ItemStack[] armorInv = new net.minecraft.item.ItemStack[]{
                    player.inventory.armorInventory[3], // helmet
                    player.inventory.armorInventory[2], // chestplate
                    player.inventory.armorInventory[1], // leggings
                    player.inventory.armorInventory[0], // boots
            };
            for (int i = 0; i < 4; i++) {
                net.minecraft.item.ItemStack stack = armorInv[i];
                if (stack == null || !(stack.getItem() instanceof net.minecraft.item.ItemArmor))
                    continue;
                net.minecraft.item.ItemArmor armorItem =
                        (net.minecraft.item.ItemArmor) stack.getItem();
                net.minecraft.client.model.ModelBiped armorModel =
                        net.minecraftforge.client.ForgeHooksClient.getArmorModel(
                                player, stack, i,
                                i < 2
                                        ? new net.minecraft.client.model.ModelBiped(1.0F, 0F, 64, 32)
                                        : new net.minecraft.client.model.ModelBiped(0.5F, 0F, 64, 32));
                if (armorModel == null) continue;
                armorModel.isRiding = true;
                if (playerModel instanceof net.minecraft.client.model.ModelBiped) {
                    net.minecraft.client.model.ModelBiped base =
                            (net.minecraft.client.model.ModelBiped) playerModel;
                    armorModel.bipedHead.rotateAngleX     = base.bipedHead.rotateAngleX;
                    armorModel.bipedHead.rotateAngleY     = base.bipedHead.rotateAngleY;
                    armorModel.bipedHead.rotateAngleZ     = base.bipedHead.rotateAngleZ;
                    armorModel.bipedBody.rotateAngleX     = base.bipedBody.rotateAngleX;
                    armorModel.bipedBody.rotateAngleY     = base.bipedBody.rotateAngleY;
                    armorModel.bipedRightArm.rotateAngleX = base.bipedRightArm.rotateAngleX;
                    armorModel.bipedRightArm.rotateAngleY = base.bipedRightArm.rotateAngleY;
                    armorModel.bipedRightArm.rotateAngleZ = base.bipedRightArm.rotateAngleZ;
                    armorModel.bipedLeftArm.rotateAngleX  = base.bipedLeftArm.rotateAngleX;
                    armorModel.bipedLeftArm.rotateAngleY  = base.bipedLeftArm.rotateAngleY;
                    armorModel.bipedLeftArm.rotateAngleZ  = base.bipedLeftArm.rotateAngleZ;
                    armorModel.bipedRightLeg.rotateAngleX = base.bipedRightLeg.rotateAngleX;
                    armorModel.bipedRightLeg.rotateAngleY = base.bipedRightLeg.rotateAngleY;
                    armorModel.bipedRightLeg.rotateAngleZ = base.bipedRightLeg.rotateAngleZ;
                    armorModel.bipedRightLeg.rotationPointX = base.bipedRightLeg.rotationPointX;
                    armorModel.bipedRightLeg.rotationPointY = base.bipedRightLeg.rotationPointY;
                    armorModel.bipedRightLeg.rotationPointZ = base.bipedRightLeg.rotationPointZ;
                    armorModel.bipedLeftLeg.rotateAngleX  = base.bipedLeftLeg.rotateAngleX;
                    armorModel.bipedLeftLeg.rotateAngleY  = base.bipedLeftLeg.rotateAngleY;
                    armorModel.bipedLeftLeg.rotateAngleZ  = base.bipedLeftLeg.rotateAngleZ;
                    armorModel.bipedLeftLeg.rotationPointX = base.bipedLeftLeg.rotationPointX;
                    armorModel.bipedLeftLeg.rotationPointY = base.bipedLeftLeg.rotationPointY;
                    armorModel.bipedLeftLeg.rotationPointZ = base.bipedLeftLeg.rotationPointZ;
                }
                String matName = armorItem.getArmorMaterial().name().toLowerCase();
                String layer   = (i == 2) ? "2" : "1";
                String texPath = net.minecraftforge.client.ForgeHooksClient.getArmorTexture(
                        player, stack,
                        "textures/models/armor/" + matName + "_layer_" + layer + ".png",
                        i, null);
                net.minecraft.client.Minecraft.getMinecraft()
                        .getTextureManager().bindTexture(
                                new net.minecraft.util.ResourceLocation(texPath));
                armorModel.render(player, swingProgress, 0F, ageInTicks,
                        correctedHeadYaw, headPitch, scale);
            }
        }

        // ── Held item + baubles via func_77029_c ─────────────────────────
        // EntityLivingBase overload: fires RenderPlayerEvent.Specials (baubles)
        // and renders held item. Does NOT re-render the player body.
        // isRiding stays true so bipedBody.postRender() inside BaubleRenderHandler
        // positions baubles correctly on the sitting body.
        if (rp != null) {
            try {
                java.lang.reflect.Method equip = null;
                for (Class<?> cls = rp.getClass(); cls != null && equip == null;
                     cls = cls.getSuperclass()) {
                    try {
                        equip = cls.getDeclaredMethod("func_77029_c",
                                net.minecraft.entity.EntityLivingBase.class, float.class);
                    } catch (NoSuchMethodException ignored2) {}
                }
                if (equip != null) {
                    equip.setAccessible(true);
                    equip.invoke(rp, player, partialTicks);
                }
            } catch (Exception ignored) {}
        }

        if (playerModel instanceof net.minecraft.client.model.ModelBiped) {
            ((net.minecraft.client.model.ModelBiped) playerModel).isRiding = false;
        }

        GL11.glPopMatrix();
    }

















}
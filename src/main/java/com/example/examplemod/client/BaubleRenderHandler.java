package com.example.examplemod.client;

import baubles.api.BaublesApi;
import com.example.examplemod.Rendering.Item.ModelAmulet;
import com.example.examplemod.Rendering.Item.ModelPanicNecklace;

import com.example.examplemod.Rendering.armor.ModelBottledCloud;
import com.example.examplemod.Rendering.armor.ModelObsidianSkull;
import com.example.examplemod.item.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class BaubleRenderHandler {

    // --- Shared model and texture instances ---

    private static final ModelWings modelWings = new ModelWings();
    private static final ResourceLocation WINGS_TEXTURE =
            new ResourceLocation("aether_legacy", "textures/armor/wingsg.png");

    private static final ModelBiped modelPanicNecklaceProxy = new ModelBiped(0.0F);
    private static final ModelPanicNecklace modelPanicNecklace = new ModelPanicNecklace();
    private static final ResourceLocation PANIC_NECKLACE_TEXTURE =
            new ResourceLocation("examplemod", "textures/models/armor/panic_necklace.png");

    // Both ThornPendant and FlamePendant share ModelAmulet geometry but have
    // separate proxy instances (each proxy holds its own GL state) and textures.
    private static final ModelBiped modelThornPendantProxy = new ModelBiped(0.0F);
    private static final ModelAmulet modelThornPendant = new ModelAmulet();
    private static final ResourceLocation THORN_PENDANT_TEXTURE =
            new ResourceLocation("examplemod", "textures/models/armor/thorn_pendant.png");

    private static final ModelBiped modelFlamePendantProxy = new ModelBiped(0.0F);
    private static final ModelAmulet modelFlamePendant = new ModelAmulet();
    private static final ResourceLocation FLAME_PENDANT_TEXTURE =
            new ResourceLocation("examplemod", "textures/models/armor/flame_pendant.png");

    private static final ModelBiped modelVoidPendantProxy = new ModelBiped(0.0F);
    private static final ModelAmulet modelVoidPendant = new ModelAmulet();
    private static final ResourceLocation VOID_PENDANT_TEXTURE =
            new ResourceLocation("examplemod", "textures/models/armor/void_pendant.png");

    private static final ModelBiped modelCrossNecklace = new ModelBiped(1.0F);
    private static final ResourceLocation CROSS_NECKLACE_TEXTURE =
            new ResourceLocation("examplemod", "textures/models/armor/amulet_cross.png");

    private static final ModelBiped modelCloudProxy = new ModelBiped(0.0F);
    private static final ModelBottledCloud modelBottledCloud = new ModelBottledCloud();
    private static final ResourceLocation CLOUD_TEXTURE =
            new ResourceLocation("examplemod", "textures/models/armor/bottled_cloud.png");

    private static final ModelBiped modelObsidianSkullProxy = new ModelBiped(0.0F);
    private static final ModelObsidianSkull modelObsidianSkull = new ModelObsidianSkull();
    private static final ResourceLocation OBSIDIAN_SKULL_TEXTURE =
            new ResourceLocation("examplemod", "textures/models/armor/obsidian_skull.png");

    @SubscribeEvent
    public void onRenderSpecialsPre(RenderPlayerEvent.Specials.Pre event) {
        EntityPlayer player = event.entityPlayer;
        float partialTicks = event.partialRenderTick;

        float limbSwingAmount = player.prevLimbSwingAmount
                + (player.limbSwingAmount - player.prevLimbSwingAmount) * partialTicks;
        float limbSwing = player.limbSwing - player.limbSwingAmount * (1.0F - partialTicks);
        if (limbSwingAmount > 1.0F) limbSwingAmount = 1.0F;

        float ageInTicks = (float) player.ticksExisted + partialTicks;
        float netHeadYaw = interpolateRotation(
                player.prevRotationYawHead, player.rotationYawHead, partialTicks)
                - interpolateRotation(
                player.prevRenderYawOffset, player.renderYawOffset, partialTicks);
        float headPitch = interpolateRotation(
                player.prevRotationPitch, player.rotationPitch, partialTicks);

        for (int i = 0; i < BaublesApi.getBaubles(player).getSizeInventory(); i++) {
            ItemStack stack = BaublesApi.getBaubles(player).getStackInSlot(i);
            if (stack == null) continue;

            if (stack.getItem() instanceof ItemFlightWings) {
                renderWings(player, stack, partialTicks,
                        limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
            if (stack.getItem() instanceof ItemPanicNecklace) {
                renderProxyModel(player, modelPanicNecklaceProxy, modelPanicNecklace,
                        PANIC_NECKLACE_TEXTURE, partialTicks,
                        limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
            if (stack.getItem() instanceof ItemThornPendant) {
                renderProxyModel(player, modelThornPendantProxy, modelThornPendant,
                        THORN_PENDANT_TEXTURE, partialTicks,
                        limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
            if (stack.getItem() instanceof ItemFlamePendant) {
                renderProxyModel(player, modelFlamePendantProxy, modelFlamePendant,
                        FLAME_PENDANT_TEXTURE, partialTicks,
                        limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
            if (stack.getItem() instanceof voidCharm) {
                renderProxyModel(player, modelVoidPendantProxy, modelVoidPendant,
                        VOID_PENDANT_TEXTURE, partialTicks,
                        limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
            if (stack.getItem() instanceof ItemCrossNecklace) {
                renderBipedModel(player, modelCrossNecklace, CROSS_NECKLACE_TEXTURE,
                        partialTicks, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
            if (stack.getItem() instanceof ItemCloudInABottle) {
                renderProxyModel(player, modelCloudProxy, modelBottledCloud,
                        CLOUD_TEXTURE, partialTicks,
                        limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
            if (stack.getItem() instanceof ItemObsidianSkull) {
                renderProxyModel(player, modelObsidianSkullProxy, modelObsidianSkull,
                        OBSIDIAN_SKULL_TEXTURE, partialTicks,
                        limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
        }
    }

    // ---------------------------------------------------------------------------
    // Render methods
    // ---------------------------------------------------------------------------

    private void renderWings(EntityPlayer player, ItemStack stack, float partialTicks,
                             float limbSwing, float limbSwingAmount, float ageInTicks,
                             float netHeadYaw, float headPitch) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean isGuiOpen  = mc.currentScreen != null;
        boolean isJumpHeld = !isGuiOpen
                && Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode());
        ItemFlightWings item = (ItemFlightWings) stack.getItem();

        if (item.getFlightTime(player) < item.maxFlightDuration && isJumpHeld) {
            modelWings.sinage -= 0.1F;
        } else if (isJumpHeld) {
            modelWings.sinage = 0.0F;
        } else {
            modelWings.sinage = 1.0F;
        }

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(WINGS_TEXTURE);
        modelWings.setLivingAnimations(player, limbSwing, limbSwingAmount, partialTicks);
        modelWings.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, 0.0625F, player);
        modelWings.render(player, limbSwing, limbSwingAmount,
                ageInTicks, netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /**
     * For models that extend ModelBiped directly.
     */
    private void renderBipedModel(EntityPlayer player, ModelBiped model,
                                  ResourceLocation texture, float partialTicks,
                                  float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch) {
        model.isSneak  = player.isSneaking();
        model.isRiding = player.isRiding();
        model.isChild  = player.isChild();

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.setLivingAnimations(player, limbSwing, limbSwingAmount, partialTicks);
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, 0.0625F, player);
        model.bipedBody.postRender(0.0625F);
        model.bipedBody.render(0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /**
     * For models that do NOT extend ModelBiped (ModelPanicNecklace, ModelAmulet,
     * ModelBottledCloud, ModelObsidianSkull).  A plain ModelBiped proxy handles
     * pose computation and torso-space entry; the actual model renders inside
     * that space.
     */
    private void renderProxyModel(EntityPlayer player, ModelBiped proxy,
                                  ModelBase model, ResourceLocation texture,
                                  float partialTicks, float limbSwing, float limbSwingAmount,
                                  float ageInTicks, float netHeadYaw, float headPitch) {
        proxy.isSneak  = player.isSneaking();
        proxy.isRiding = player.isRiding();
        proxy.isChild  = player.isChild();

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        proxy.setLivingAnimations(player, limbSwing, limbSwingAmount, partialTicks);
        proxy.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, 0.0625F, player);
        proxy.bipedBody.postRender(0.0625F);
        model.render(player, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    // ---------------------------------------------------------------------------

    private static float interpolateRotation(float prev, float current, float partialTicks) {
        float delta = current - prev;
        while (delta < -180.0F) delta += 360.0F;
        while (delta >= 180.0F) delta -= 360.0F;
        return prev + partialTicks * delta;
    }
}
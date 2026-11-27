package com.example.examplemod.Rendering.Item;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityFireDragon;
import com.example.examplemod.entities.EntityIceDragon;
import com.example.examplemod.entities.EntityLightningDragon;
import com.example.examplemod.enums.EnumFireDragonAnimations;
import com.example.examplemod.enums.EnumIceDragonAnimations;
import com.example.examplemod.enums.EnumLightningDragonAnimations;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Renders a dragon skull item/block using the correct dragon model and texture.
 * dragonType: 0=fire, 1=ice, 2=lightning
 */
@SideOnly(Side.CLIENT)
public class ItemDragonSkullRenderer implements IItemRenderer {

    private static final float[][] GROWTH_STAGES = {
            { 1F,    3F    },
            { 3F,    7F    },
            { 7F,    12.5F },
            { 12.5F, 20F   },
            { 20F,   30F   },
    };

    private static final ResourceLocation[] FIRE_TEXTURES = {
            new ResourceLocation("examplemod", "textures/mob/firedragon/fire_skeleton_1.png"),
            new ResourceLocation("examplemod", "textures/mob/firedragon/fire_skeleton_2.png"),
            new ResourceLocation("examplemod", "textures/mob/firedragon/fire_skeleton_3.png"),
            new ResourceLocation("examplemod", "textures/mob/firedragon/fire_skeleton_4.png"),
            new ResourceLocation("examplemod", "textures/mob/firedragon/fire_skeleton_5.png"),
    };
    private static final ResourceLocation[] ICE_TEXTURES = {
            new ResourceLocation("examplemod", "textures/mob/icedragon/ice_skeleton_1.png"),
            new ResourceLocation("examplemod", "textures/mob/icedragon/ice_skeleton_2.png"),
            new ResourceLocation("examplemod", "textures/mob/icedragon/ice_skeleton_3.png"),
            new ResourceLocation("examplemod", "textures/mob/icedragon/ice_skeleton_4.png"),
            new ResourceLocation("examplemod", "textures/mob/icedragon/ice_skeleton_5.png"),
    };
    private static final ResourceLocation[] LIGHTNING_TEXTURES = {
            new ResourceLocation("examplemod", "textures/mob/lightningdragon/lightning_skeleton_1.png"),
            new ResourceLocation("examplemod", "textures/mob/lightningdragon/lightning_skeleton_2.png"),
            new ResourceLocation("examplemod", "textures/mob/lightningdragon/lightning_skeleton_3.png"),
            new ResourceLocation("examplemod", "textures/mob/lightningdragon/lightning_skeleton_4.png"),
            new ResourceLocation("examplemod", "textures/mob/lightningdragon/lightning_skeleton_5.png"),
    };

    private final int dragonType;

    /** dragonType: 0=fire, 1=ice, 2=lightning */
    public ItemDragonSkullRenderer(int dragonType) {
        this.dragonType = dragonType;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY
                || type == ItemRenderType.EQUIPPED
                || type == ItemRenderType.EQUIPPED_FIRST_PERSON
                || type == ItemRenderType.ENTITY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item,
                                         ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        AdvancedModelRenderer headCube = getHeadCube();
        if (headCube == null) return;

        int stage = 4, age = 75;
        if (stack.hasTagCompound()) {
            NBTTagCompound tag = stack.getTagCompound();
            stage = Math.max(1, Math.min(5, tag.getInteger("Stage")));
            age   = tag.getInteger("DragonAge");
        }

        ResourceLocation[] textures = dragonType == 1 ? ICE_TEXTURES
                : dragonType == 2 ? LIGHTNING_TEXTURES
                : FIRE_TEXTURES;
        Minecraft.getMinecraft().renderEngine.bindTexture(textures[stage - 1]);

        resetPose();
        float glScale = getRenderSize(stage, age) / 3F;

        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glScalef(1F, -1F, 1F);

        switch (type) {
            case INVENTORY:
                GL11.glTranslatef(0.5F, -0.7F, 0F);
                GL11.glScalef(glScale * 0.45F, glScale * 0.45F, glScale * 0.45F);
                GL11.glRotatef(35F, 0F, 1F, 0F);
                break;
            case EQUIPPED:
            case EQUIPPED_FIRST_PERSON:
                GL11.glTranslatef(0.5F, -0.3F, 0.5F);
                GL11.glScalef(glScale * 0.5F, glScale * 0.5F, glScale * 0.5F);
                GL11.glRotatef(180F, 0F, 1F, 0F);
                break;
            case ENTITY:
                GL11.glTranslatef(0F, -0.3F, 0F);
                GL11.glScalef(glScale * 0.45F, glScale * 0.45F, glScale * 0.45F);
                break;
            default: break;
        }

        headCube.rotateAngleX = 0F;
        headCube.rotateAngleY = 0F;
        headCube.rotateAngleZ = 0F;
        headCube.render(0.0625F);

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    private AdvancedModelRenderer getHeadCube() {
        if (dragonType == 1) {
            IceAndFireTabulaModel<EntityIceDragon> m = EnumIceDragonAnimations.GROUND.icedragon_model;
            return m != null ? m.getCube("Head") : null;
        } else if (dragonType == 2) {
            IceAndFireTabulaModel<EntityLightningDragon> m = EnumLightningDragonAnimations.GROUND.lightningdragon_model;
            return m != null ? m.getCube("Head") : null;
        } else {
            IceAndFireTabulaModel<EntityFireDragon> m = EnumFireDragonAnimations.GROUND.firedragon_model;
            return m != null ? m.getCube("Head") : null;
        }
    }

    private void resetPose() {
        if (dragonType == 1) {
            IceAndFireTabulaModel<EntityIceDragon> m = EnumIceDragonAnimations.GROUND.icedragon_model;
            if (m != null) m.resetToDefaultPose();
        } else if (dragonType == 2) {
            IceAndFireTabulaModel<EntityLightningDragon> m = EnumLightningDragonAnimations.GROUND.lightningdragon_model;
            if (m != null) m.resetToDefaultPose();
        } else {
            IceAndFireTabulaModel<EntityFireDragon> m = EnumFireDragonAnimations.GROUND.firedragon_model;
            if (m != null) m.resetToDefaultPose();
        }
    }

    private float getRenderSize(int stage, int age) {
        int idx = Math.max(0, Math.min(4, stage - 1));
        float[] range = GROWTH_STAGES[idx];
        float step = (range[1] - range[0]) / 25F;
        int ageFactor = stage > 1 ? age - (25 * (stage - 1)) : age;
        return range[0] + step * Math.max(0, Math.min(25, ageFactor));
    }
}
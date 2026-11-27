package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityDragonSkull;
import com.example.examplemod.entities.EntityFireDragon;
import com.example.examplemod.entities.EntityIceDragon;
import com.example.examplemod.entities.EntityLightningDragon;
import com.example.examplemod.enums.EnumFireDragonAnimations;
import com.example.examplemod.enums.EnumIceDragonAnimations;
import com.example.examplemod.enums.EnumLightningDragonAnimations;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * 1.7.10 port of I&F RenderDragonSkull.
 *
 * Now correctly selects fire vs ice model and texture based on EntityDragonSkull.dragonType:
 *   0 = fire dragon skull  → fire dragon model + fire_skeleton textures
 *   1 = ice dragon skull   → ice dragon model  + ice_skeleton textures
 */
public class RenderDragonSkull extends Render {

    private static final float[][] GROWTH_STAGES = {
            {  1F,    3F    },
            {  3F,    7F    },
            {  7F,    12.5F },
            { 12.5F,  20F   },
            { 20F,    30F   },
    };

    private static final ResourceLocation[] FIRE_SKULL_TEXTURES = {
            new ResourceLocation("iceandfire", "textures/models/firedragon/fire_skeleton_1.png"),
            new ResourceLocation("iceandfire", "textures/models/firedragon/fire_skeleton_2.png"),
            new ResourceLocation("iceandfire", "textures/models/firedragon/fire_skeleton_3.png"),
            new ResourceLocation("iceandfire", "textures/models/firedragon/fire_skeleton_4.png"),
            new ResourceLocation("iceandfire", "textures/models/firedragon/fire_skeleton_5.png"),
    };

    private static final ResourceLocation[] ICE_SKULL_TEXTURES = {
            new ResourceLocation("iceandfire", "textures/models/icedragon/ice_skeleton_1.png"),
            new ResourceLocation("iceandfire", "textures/models/icedragon/ice_skeleton_2.png"),
            new ResourceLocation("iceandfire", "textures/models/icedragon/ice_skeleton_3.png"),
            new ResourceLocation("iceandfire", "textures/models/icedragon/ice_skeleton_4.png"),
            new ResourceLocation("iceandfire", "textures/models/icedragon/ice_skeleton_5.png"),
    };

    private static final ResourceLocation[] LIGHTNING_SKULL_TEXTURES = {
            new ResourceLocation("iceandfire", "textures/models/lightningdragon/lightning_skeleton_1.png"),
            new ResourceLocation("iceandfire", "textures/models/lightningdragon/lightning_skeleton_2.png"),
            new ResourceLocation("iceandfire", "textures/models/lightningdragon/lightning_skeleton_3.png"),
            new ResourceLocation("iceandfire", "textures/models/lightningdragon/lightning_skeleton_4.png"),
            new ResourceLocation("iceandfire", "textures/models/lightningdragon/lightning_skeleton_5.png"),
    };

    public RenderDragonSkull() { this.shadowSize = 0F; }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float yaw, float partialTick) {
        EntityDragonSkull skull = (EntityDragonSkull) entity;
        int type = skull.getType(); // 0=fire, 1=ice, 2=lightning

        AdvancedModelRenderer headCube = getHeadCube(type);
        if (headCube == null) return;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(skull.getYaw(), 0F, -1F, 0F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(1F, -1F, 1F);

        bindEntityTexture(skull);

        float size = getRenderSize(skull) / 3F;
        GL11.glScalef(size, size, size);
        GL11.glTranslatef(0F, skull.isOnWall() ? -0.24F : -0.12F, 0.5F);

        // Reset pose
        if (type == 1) {
            IceAndFireTabulaModel<EntityIceDragon> m = EnumIceDragonAnimations.GROUND.icedragon_model;
            if (m != null) m.resetToDefaultPose();
        } else if (type == 2) {
            IceAndFireTabulaModel<EntityLightningDragon> m = EnumLightningDragonAnimations.GROUND.lightningdragon_model;
            if (m != null) m.resetToDefaultPose();
        } else {
            IceAndFireTabulaModel<EntityFireDragon> m = EnumFireDragonAnimations.GROUND.firedragon_model;
            if (m != null) m.resetToDefaultPose();
        }

        headCube.rotateAngleX = skull.isOnWall() ? (float) Math.toRadians(50F) : 0F;
        headCube.rotateAngleY = 0F;
        headCube.rotateAngleZ = 0F;
        headCube.render(0.0625F);

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    private AdvancedModelRenderer getHeadCube(int type) {
        if (type == 1) {
            IceAndFireTabulaModel<EntityIceDragon> m = EnumIceDragonAnimations.GROUND.icedragon_model;
            return m != null ? m.getCube("Head") : null;
        } else if (type == 2) {
            IceAndFireTabulaModel<EntityLightningDragon> m = EnumLightningDragonAnimations.GROUND.lightningdragon_model;
            return m != null ? m.getCube("Head") : null;
        } else {
            IceAndFireTabulaModel<EntityFireDragon> m = EnumFireDragonAnimations.GROUND.firedragon_model;
            return m != null ? m.getCube("Head") : null;
        }
    }

    private float getRenderSize(EntityDragonSkull skull) {
        int stageIdx = Math.max(0, Math.min(4, skull.getDragonStage() - 1));
        float[] range = GROWTH_STAGES[stageIdx];
        float step = (range[1] - range[0]) / 25F;
        int ageFactor = skull.getDragonStage() > 1
                ? skull.getDragonAge() - (25 * (skull.getDragonStage() - 1))
                : skull.getDragonAge();
        return range[0] + step * Math.max(0, Math.min(25, ageFactor));
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityDragonSkull skull = (EntityDragonSkull) entity;
        int stageIdx = Math.max(0, Math.min(4, skull.getDragonStage() - 1));
        if (skull.getType() == 1) return ICE_SKULL_TEXTURES[stageIdx];
        if (skull.getType() == 2) return LIGHTNING_SKULL_TEXTURES[stageIdx];
        return FIRE_SKULL_TEXTURES[stageIdx];
    }
}
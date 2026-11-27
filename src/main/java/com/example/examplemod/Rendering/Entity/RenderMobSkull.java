package com.example.examplemod.Rendering.Entity;


import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityMobSkull;
import com.example.examplemod.enums.EnumSkullType;
import com.google.common.collect.Maps;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Map;

public class RenderMobSkull extends Render {

    // Define GL_RESCALE_NORMAL for Forge 1.7.10.
    public static final int GL_RESCALE_NORMAL = 0x803A;

    // Workaround: Add a renderOutlines field since it is not defined in 1.7.10.
    protected boolean renderOutlines = false;

    // Cache for texture ResourceLocations.
    private static final Map<String, ResourceLocation> SKULL_TEXTURE_CACHE = Maps.newHashMap();

    //private final ModelHippogryph hippogryphModel;
    private final ModelCyclops cyclopsModel;
    //private final ModelCockatrice cockatriceModel;
    //private final ModelStymphalianBird stymphalianBirdModel;
    private final ModelTroll trollModel;
    //private final ModelAmphithere amphithereModel;
    private final ModelHydraHead hydraModel;
    //private final IceAndFireTabulaModel seaSerpentModel;

    /**
     * In 1.7.10 the constructor takes a shadow size instead of a RenderManager.
     */
    public RenderMobSkull(/*ModelBase seaSerpentModel*/) {
        super();
        //this.hippogryphModel = new ModelHippogryph();
        this.cyclopsModel = new ModelCyclops();
        //this.cockatriceModel = new ModelCockatrice();
        //this.stymphalianBirdModel = new ModelStymphalianBird();
        this.trollModel = new ModelTroll();
        //this.amphithereModel = new ModelAmphithere();
        //this.seaSerpentModel = (IceAndFireTabulaModel) seaSerpentModel;
        this.hydraModel = new ModelHydraHead(0);
    }

    /**
     * Helper to set rotation angles on a model cube.
     */
    private static void setRotationAngles(ModelRenderer cube, float rotX, float rotY, float rotZ) {
        cube.rotateAngleX = rotX;
        cube.rotateAngleY = rotY;
        cube.rotateAngleZ = rotZ;
    }

    /**
     * Render method using the Forge 1.7.10 signature.
     */
    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTick) {
        EntityMobSkull skullEntity = (EntityMobSkull) entity;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glRotatef(skullEntity.getYaw(), 0.0F, -1.0F, 0.0F);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        // Use the defined constant for rescale normals
        GL11.glEnable(GL_RESCALE_NORMAL);
        GL11.glScalef(1.0F, -1.0F, 1.0F);
        this.bindEntityTexture(skullEntity);

        // Outline rendering placeholder.
        if (this.renderOutlines) {
            GL11.glEnable(GL11.GL_COLOR_MATERIAL);
            // Custom outline rendering could be added here.
        }

        float size = 1.0F;
        GL11.glScalef(size, size, size);
        GL11.glTranslatef(0.0F, skullEntity.isOnWall() ? -0.24F : -0.12F, 0.5F);

        renderForEnum(skullEntity.getSkullType(), skullEntity.isOnWall());

        if (this.renderOutlines) {
            // End outline rendering placeholder.
            GL11.glDisable(GL11.GL_COLOR_MATERIAL);
        }
        GL11.glPopMatrix();
        //super.doRender(entity, x, y, z, entityYaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.getSkullTexture((EntityMobSkull) entity);
    }

    protected ResourceLocation getSkullTexture(EntityMobSkull entity) {
        String s = "examplemod:textures/mob/skulls/skull_" + entity.getSkullType().name().toLowerCase() + ".png";
        ResourceLocation resourcelocation = SKULL_TEXTURE_CACHE.get(s);
        if (resourcelocation == null) {
            resourcelocation = new ResourceLocation(s);
            SKULL_TEXTURE_CACHE.put(s, resourcelocation);
        }
        return resourcelocation;
    }

    /**
     * Renders the skull model based on its type.
     */
    private void renderForEnum(EnumSkullType skull, boolean onWall) {
        switch (skull) {
//            case HIPPOGRYPH:
//                GL11.glTranslatef(0.0F, -0.0F, -0.2F);
//                GL11.glScalef(1.2F, 1.2F, 1.2F);
//                hippogryphModel.resetToDefaultPose();
//                setRotationAngles(hippogryphModel.Head, onWall ? (float) Math.toRadians(50F) : (float) Math.toRadians(-5), 0.0F, 0.0F);
//                hippogryphModel.Head.render(0.0625F);
//                break;
            case CYCLOPS:
                GL11.glTranslatef(0.0F, 1.8F, -0.5F);
                GL11.glScalef(2.25F, 2.25F, 2.25F);
                cyclopsModel.resetToDefaultPose();
                setRotationAngles(cyclopsModel.Head, onWall ? (float) Math.toRadians(50F) : 0.0F, 0.0F, 0.0F);
                cyclopsModel.Head.render(0.0625F);
                break;
//            case COCKATRICE:
//                if (onWall) {
//                    GL11.glTranslatef(0.0F, 0.0F, 0.35F);
//                }
//                cockatriceModel.resetToDefaultPose();
//                setRotationAngles(cockatriceModel.head, onWall ? (float) Math.toRadians(50F) : 0.0F, 0.0F, 0.0F);
//                cockatriceModel.head.render(0.0625F);
//                break;
//            case STYMPHALIAN:
//                if (!onWall) {
//                    GL11.glTranslatef(0.0F, 0.0F, -0.35F);
//                }
//                stymphalianBirdModel.resetToDefaultPose();
//                setRotationAngles(stymphalianBirdModel.HeadBase, onWall ? (float) Math.toRadians(50F) : 0.0F, 0.0F, 0.0F);
//                stymphalianBirdModel.HeadBase.render(0.0625F);
//                break;
            case TROLL:
                GL11.glTranslatef(0.0F, 1.0F, -0.35F);
                if (onWall) {
                    GL11.glTranslatef(0.0F, 0.0F, 0.35F);
                }
                trollModel.resetToDefaultPose();
                setRotationAngles(trollModel.head, onWall ? (float) Math.toRadians(50F) : (float) Math.toRadians(-20), 0.0F, 0.0F);
                trollModel.head.render(0.0625F);
                break;
//            case AMPHITHERE:
//                GL11.glTranslatef(0.0F, -0.2F, 0.7F);
//                GL11.glScalef(2.0F, 2.0F, 2.0F);
//                amphithereModel.resetToDefaultPose();
//                setRotationAngles(amphithereModel.Head, onWall ? (float) Math.toRadians(50F) : 0.0F, 0.0F, 0.0F);
//                amphithereModel.Head.render(0.0625F);
//                break;
//            case SEASERPENT:
//                GL11.glTranslatef(0.0F, -0.5F, 0.8F);
//                GL11.glScalef(2.5F, 2.5F, 2.5F);
//                seaSerpentModel.resetToDefaultPose();
//                setRotationAngles(seaSerpentModel.getCube("Head"), onWall ? (float) Math.toRadians(50F) : 0.0F, 0.0F, 0.0F);
//                seaSerpentModel.getCube("Head").render(0.0625F);
//                break;
            case HYDRA:
                GL11.glTranslatef(0.0F, -0.2F, -0.1F);
                GL11.glScalef(2.0F, 2.0F, 2.0F);
                hydraModel.resetToDefaultPose();
                setRotationAngles(hydraModel.Head1, onWall ? (float) Math.toRadians(50F) : 0.0F, 0.0F, 0.0F);
                hydraModel.Head1.render(0.0625F);
                break;
        }
    }

}

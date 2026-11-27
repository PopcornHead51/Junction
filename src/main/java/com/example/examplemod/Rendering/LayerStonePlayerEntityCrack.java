//package com.example.examplemod.Rendering;
//
//
//import com.example.examplemod.Rendering.Entity.ILayerRenderer;
//import com.example.examplemod.Rendering.Entity.RenderStoneStatue;
//import com.example.examplemod.entities.EntityStoneStatue;
//import net.minecraft.util.ResourceLocation;
//import org.lwjgl.opengl.GL11;
//import net.minecraft.client.renderer.entity.RenderLiving;
//
///**
// * Custom layer to render crack (damage) effect on stone statues.
// */
//public class LayerStonePlayerEntityCrack implements ILayerRenderer<EntityStoneStatue> {
//
//    protected static final ResourceLocation[] DESTROY_STAGES = new ResourceLocation[] {
//            new ResourceLocation("textures/blocks/destroy_stage_0.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_1.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_2.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_3.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_4.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_5.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_6.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_7.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_8.png"),
//            new ResourceLocation("textures/blocks/destroy_stage_9.png")
//    };
//
//    private final RenderLiving renderer;
//
//    public LayerStonePlayerEntityCrack(RenderLiving renderer) {
//        this.renderer = renderer;
//    }
//
//    @Override
//    public void doRenderLayer(EntityStoneStatue entity, float limbSwing, float limbSwingAmount, float partialTicks,
//                              float ageInTicks, float netHeadYaw, float headPitch, float scale) {
//        // Cast our renderer to our custom renderer to access the public getMainModel() method.
//        RenderStoneStatue renderStone = (RenderStoneStatue) this.renderer;
//        // Use the model's texture dimensions to compute scale for the crack overlay.
//        float xScale = Math.max(renderStone.getMainModel().textureWidth, 1) / 16F;
//        float yScale = Math.max(renderStone.getMainModel().textureHeight, 1) / 16F;
//        int breakCount = entity.getCrackAmount();
//        if (breakCount > 0) {
//            GL11.glEnable(GL11.GL_NORMALIZE);
//            GL11.glEnable(GL11.GL_BLEND);
//            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
//            GL11.glEnable(GL11.GL_CULL_FACE);
//
//            // Bind the appropriate destruction stage texture.
//            this.renderer.bindTexture(DESTROY_STAGES[breakCount - 1]);
//
//            // Switch to the texture matrix and apply scaling.
//            GL11.glMatrixMode(GL11.GL_TEXTURE);
//            GL11.glLoadIdentity();
//            GL11.glScalef(xScale, yScale, 1F);
//            GL11.glMatrixMode(GL11.GL_MODELVIEW);
//
//            // Render the main model with the crack overlay.
//            renderStone.getMainModel().render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
//
//            // Reset texture matrix.
//            GL11.glMatrixMode(GL11.GL_TEXTURE);
//            GL11.glLoadIdentity();
//            GL11.glMatrixMode(GL11.GL_MODELVIEW);
//
//            GL11.glDisable(GL11.GL_BLEND);
//            GL11.glDisable(GL11.GL_NORMALIZE);
//        }
//    }
//
//    @Override
//    public boolean shouldCombineTextures() {
//        return false;
//    }
//}

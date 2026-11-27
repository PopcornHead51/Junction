package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityScarecrow;
import com.example.examplemod.entities.EntityWendigo;
import com.example.examplemod.mcCode.LightingUtil;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderScarecrow extends RenderLiving {

    protected ResourceLocation ScarecrowTexture ;
    protected ResourceLocation eyeTexture = new ResourceLocation("examplemod:textures/mob/scarecrow_eyes.png") ;
    protected ResourceLocation scarfTexture = new ResourceLocation("examplemod:textures/mob/scarecrow_scarf.png") ;

    public RenderScarecrow(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
        setRenderPassModel(new ModelScarecrow());
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackScarecrow((EntityScarecrow)entity, f);

    }

    protected void preRenderCallbackScarecrow(EntityScarecrow Scarecrow, float f) {}

    protected int setSwampHagEyeBrightness(EntityScarecrow entity, int pass, float partialTickTime) {
        if (pass == 1) {
            bindTexture(eyeTexture);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            LightingUtil.INSTANCE.setLighting(255);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            return 1;
        } else if (pass == 2) {
            LightingUtil.INSTANCE.revert();
            GL11.glDisable(GL11.GL_BLEND);
        }

        bindTexture(scarfTexture);
        return -1;
    }

    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTickTime) {
        return setSwampHagEyeBrightness((EntityScarecrow) entity, pass, partialTickTime);
    }

    protected void setEntityTexture() {

        ScarecrowTexture = new ResourceLocation("examplemod:textures/mob/scarecrow.png") ;

    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return ScarecrowTexture;
    }
}

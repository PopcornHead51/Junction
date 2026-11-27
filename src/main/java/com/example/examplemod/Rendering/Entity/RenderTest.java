package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityMultipart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderPainting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderTest extends Render {

    protected ResourceLocation DemonEyeTexture ;
    protected ModelBase mainModel;


    public RenderTest() {
        super();
        //this.mainModel = new ModelDemonEye();

        //setEntityTexture();
    }




    protected void preRenderCallbackDemonEye(EntityMultipart DemonEye, float f) {}

    protected void setEntityTexture() {

       // DemonEyeTexture = new ResourceLocation("examplemod:textures/mob/demoneye.png") ;


    }

    @Override
    public void doRender(Entity entity, double d1, double d2, double f1, float f2, float f3) {
       // this.mainModel.render(entity, 1f,1f,1f,1f,1f,1f);
       // this.renderModel((EntityLivingBase) entity, 1f,1f,1f,1f,1f,1f);
    }


    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return DemonEyeTexture;
    }
}

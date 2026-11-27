package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityHippocampus;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderHippocampus extends RenderLiving {

    private static final ResourceLocation[] VARIANTS = new ResourceLocation[]{
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_0.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_1.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_2.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_3.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_4.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_5.png")
    };

    private static final ResourceLocation[] VARIANTS_BLINK = new ResourceLocation[]{
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_0_blinking.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_1_blinking.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_2_blinking.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_3_blinking.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_4_blinking.png"),
            new ResourceLocation("iceandfire:textures/models/hippocampus/hippocampus_5_blinking.png")
    };

    public RenderHippocampus() {
        super(new ModelHippocampus(), 0.8F);
        this.setRenderPassModel(this.mainModel);
    }

    @Override
    protected ResourceLocation getEntityTexture(net.minecraft.entity.Entity entity) {
        EntityHippocampus hippo = (EntityHippocampus) entity;
        int variant = hippo.getVariant();
        return hippo.isBlinking() ? VARIANTS_BLINK[Math.max(0, Math.min(variant, 5))] : VARIANTS[Math.max(0, Math.min(variant, 5))];
    }

    @Override
    protected int shouldRenderPass(net.minecraft.entity.EntityLivingBase entity, int pass, float partialTickTime) {
        EntityHippocampus hippo = (EntityHippocampus) entity;
        if (pass == 0 && hippo.isSaddled()) {
            this.bindTexture(new ResourceLocation("iceandfire:textures/models/hippocampus/saddle.png"));
            return 1;
        } else if (pass == 1 && hippo.isSaddled() && hippo.riddenByEntity != null) {
            this.bindTexture(new ResourceLocation("iceandfire:textures/models/hippocampus/bridle.png"));
            return 1;
        } else if (pass == 2 && hippo.isChested()) {
            this.bindTexture(new ResourceLocation("iceandfire:textures/models/hippocampus/chest.png"));
            return 1;
        } else if (pass == 3 && hippo.getArmor() > 0) {
            switch (hippo.getArmor()) {
                case 1:
                    this.bindTexture(new ResourceLocation("iceandfire:textures/models/hippocampus/armor_iron.png"));
                    break;
                case 2:
                    this.bindTexture(new ResourceLocation("iceandfire:textures/models/hippocampus/armor_gold.png"));
                    break;
                case 3:
                    this.bindTexture(new ResourceLocation("iceandfire:textures/models/hippocampus/armor_diamond.png"));
                    break;
            }
            return 1;
        } else if (pass == 4 && hippo.hasCustomNameTag() && hippo.getCustomNameTag().toLowerCase().contains("rainbow")) {
            int i1 = 25;
            int i = hippo.ticksExisted / i1 + hippo.getEntityId();
            int j = EntitySheep.fleeceColorTable.length;
            int k = i % j;
            int l = (i + 1) % j;
            float[] afloat1 = EntitySheep.fleeceColorTable[k];
            float[] afloat2 = EntitySheep.fleeceColorTable[l];

            float f = ((float) (hippo.ticksExisted % i1) + partialTickTime) / (float) i1;

            GL11.glColor3f(afloat1[0] * (1.0F - f) + afloat2[0] * f,
                    afloat1[1] * (1.0F - f) + afloat2[1] * f,
                    afloat1[2] * (1.0F - f) + afloat2[2] * f);
            this.bindTexture(new ResourceLocation("iceandfire:textures/models/hippocampus/rainbow.png"));
            return 1;
        }
        return -1;
    }
}

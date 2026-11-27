package com.example.examplemod.Rendering.Entity;

import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.entity.Entity;

/**
 * 1.7.10 port of I&F ModelDreadLichSkull.
 * Uses AdvancedModelRenderer instead of HideableModelRenderer
 * (HideableModelRenderer extends AdvancedModelRenderer — same in 1.7.10).
 * No EntityArmorStand handling needed (doesn't exist in 1.7.10).
 */
public class ModelDreadLichSkull extends AdvancedModelBase {

    public AdvancedModelRenderer bipedHead;
    public AdvancedModelRenderer bipedHeadwear;

    public ModelDreadLichSkull() { this(0.0F); }

    public ModelDreadLichSkull(float modelSize) {
        textureHeight = 32;
        textureWidth  = 64;
        bipedHead = new AdvancedModelRenderer(this, 0, 0);
        bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, modelSize - 0.5F);
        bipedHead.setRotationPoint(0.0F, 0.0F, 0.0F);
        bipedHeadwear = new AdvancedModelRenderer(this, 32, 0);
        bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, modelSize);
        bipedHeadwear.setRotationPoint(0.0F, 0.0F, 0.0F);
        updateDefaultPose();
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount,
                       float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        resetToDefaultPose();
        bipedHead.render(scale);
        bipedHeadwear.render(scale);
    }
}

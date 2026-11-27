package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityMiniWorm;
import com.example.examplemod.entities.worm.EntityWormSegment;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;

public class ModelWormSegment extends ModelBase {

    public ModelWyrmSegmentHead  modelHead;
    public ModelWyrmSegmentEye   modelEye;
    public ModelWyrmSegmentMouth modelMouth;

    public ModelWormSegment() {
        this.textureWidth  = 64;
        this.textureHeight = 64;
        modelEye   = new ModelWyrmSegmentEye();
        modelHead  = new ModelWyrmSegmentHead();
        modelMouth = new ModelWyrmSegmentMouth();
    }

    // All rotation is now applied by the renderer (see RenderWormSegment), the
    // same way ModelTFNaga just picks which piece to render without touching
    // any rotateAngleY/X on the boxes.
    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scaleFactor) {

        modelEye.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scaleFactor, entity);
        modelHead.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scaleFactor, entity);
        modelMouth.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scaleFactor, entity);

        if (entity instanceof EntityWormSegment) {
            EntityWormSegment seg = (EntityWormSegment) entity;
            if (seg.isEyeSegmentPublic()) {
                modelEye.head.render(scaleFactor);
            } else if (seg.isMouthSegmentPublic()) {
                modelMouth.head.render(scaleFactor);
            } else {
                modelHead.head.render(scaleFactor);
            }
        } else if (entity instanceof EntityMiniWorm) {
            int n = ((EntityMiniWorm) entity).getSegNumber();
            if (n % 2 == 1) {
                modelMouth.head.render(scaleFactor);
            } else if (n > 0) {
                modelEye.head.render(scaleFactor);
            } else {
                modelHead.head.render(scaleFactor);
            }
        } else {
            // Fallback for any other entity type — render as eye.
            modelEye.head.render(scaleFactor);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        // Intentionally empty.
    }
}
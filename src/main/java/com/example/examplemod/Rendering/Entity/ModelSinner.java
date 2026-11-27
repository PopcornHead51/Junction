package com.example.examplemod.Rendering.Entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;

public class ModelSinner extends ModelBiped {
    @Override
    public void setRotationAngles(float f1, float f2, float f3, float f4, float f5, float f6, Entity entity) {
        super.setRotationAngles(f1, f2, f3, f4, f5, f6, entity);
        this.bipedHead.rotateAngleY = this.bipedHead.rotateAngleY + 180;
    }

}

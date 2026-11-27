package com.example.examplemod.Rendering.Entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;

public class ModelStonePlayer extends ModelBiped {

    public ModelStonePlayer(float modelSize, boolean smallArmsIn) {
        super();
    }

    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        super.setRotationAngles(0, 0, 0, 0, 0, 0.0625F, entityIn);
    }
}
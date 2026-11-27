package com.example.examplemod.Rendering.Entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * 1.7.10 port of I&F ModelLightningDragonArmor.
 * Identical geometry; EntityArmorStand branch removed (doesn't exist in 1.7.10).
 */
public class ModelLightningDragonArmor extends ModelBiped {

    public ModelRenderer HornL, HornR, HornL3, HornR3, Jaw, HornR4, HornL4;
    public ModelRenderer HeadFront, HornL2, HornR2;
    public ModelRenderer Teeth4, Teeth3, Teeth1, Teeth2;
    public ModelRenderer RightShoulderSpike1, RightShoulderSpike2;
    public ModelRenderer LeftLegSpike, LeftLegSpike2, LeftLegSpike3;
    public ModelRenderer BackSpike1, BackSpike2, BackSpike3;
    public ModelRenderer LeftShoulderSpike1, LeftShoulderSpike2;
    public ModelRenderer RightLegSpike, RightLegSpike2, RightLegSpike3;

    public ModelLightningDragonArmor(float modelSize, boolean legs) {
        super(modelSize, 0, 64, 64);
        textureWidth = 64; textureHeight = 64;

        RightLegSpike3 = new ModelRenderer(this, 0, 34);
        RightLegSpike3.setRotationPoint(-0.8F, 0.0F, -0.8F);
        RightLegSpike3.addBox(-0.5F, 0.0F, 0.0F, 1, 3, 1);
        setRotateAngle(RightLegSpike3, -1.2217304763960306F, 1.2217304763960306F, -0.17453292519943295F);
        HornR3 = new ModelRenderer(this, 47, 37); HornR3.mirror = true;
        HornR3.setRotationPoint(-4.0F, -3.0F, 0.7F);
        HornR3.addBox(-0.5F, -0.8F, -0.0F, 1, 2, 4);
        setRotateAngle(HornR3, -0.06981317007977318F, -0.4886921905584123F, -0.08726646259971647F);
        RightShoulderSpike2 = new ModelRenderer(this, 0, 34);
        RightShoulderSpike2.setRotationPoint(-1.8F, -0.1F, 0.0F);
        RightShoulderSpike2.addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1);
        setRotateAngle(RightShoulderSpike2, -3.141592653589793F, 0.0F, -0.2617993877991494F);
        RightLegSpike2 = new ModelRenderer(this, 0, 34);
        RightLegSpike2.setRotationPoint(-0.7F, 3.6F, -0.4F);
        RightLegSpike2.addBox(-0.5F, 0.0F, 0.0F, 1, 3, 1);
        setRotateAngle(RightLegSpike2, -1.4114477660878142F, 0.0F, 0.0F);
        HornL2 = new ModelRenderer(this, 46, 36); HornL2.mirror = true;
        HornL2.setRotationPoint(0.0F, 0.3F, 4.5F);
        HornL2.addBox(-0.5F, -0.8F, -0.0F, 1, 2, 5);
        setRotateAngle(HornL2, -0.07504915783575616F, -0.5009094953223726F, 0.0F);
        HornR4 = new ModelRenderer(this, 46, 36); HornR4.mirror = true;
        HornR4.setRotationPoint(-4.0F, -5.1F, 0.1F);
        HornR4.addBox(-0.5F, -0.8F, -0.0F, 1, 2, 5);
        setRotateAngle(HornR4, 0.12217304763960307F, -0.3141592653589793F, -0.03490658503988659F);
        Teeth4 = new ModelRenderer(this, 6, 34); Teeth4.mirror = true;
        Teeth4.setRotationPoint(0.0F, 3.0F, 1.4F);
        Teeth4.addBox(-0.4F, 0.1F, -8.9F, 4, 1, 5);
        LeftLegSpike = new ModelRenderer(this, 0, 34);
        LeftLegSpike.setRotationPoint(0.0F, 5.0F, 0.4F);
        LeftLegSpike.addBox(-0.5F, 0.0F, 0.0F, 1, 3, 1);
        setRotateAngle(LeftLegSpike, -1.4114477660878142F, 0.0F, 0.0F);
        HornL3 = new ModelRenderer(this, 47, 37); HornL3.mirror = true;
        HornL3.setRotationPoint(4.0F, -3.0F, 0.7F);
        HornL3.addBox(-0.5F, -0.8F, -0.0F, 1, 2, 4);
        setRotateAngle(HornL3, -0.06981317007977318F, 0.4886921905584123F, 0.08726646259971647F);
        HornL = new ModelRenderer(this, 48, 44); HornL.mirror = true;
        HornL.setRotationPoint(3.6F, -8.0F, 0.0F);
        HornL.addBox(-1.0F, -0.5F, 0.0F, 2, 3, 5);
        setRotateAngle(HornL, 0.4363323129985824F, 0.33161255787892263F, 0.19198621771937624F);
        BackSpike1 = new ModelRenderer(this, 0, 34);
        BackSpike1.setRotationPoint(0.0F, 0.9F, 0.2F);
        BackSpike1.addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1);
        setRotateAngle(BackSpike1, 1.1838568316277536F, 0.0F, 0.0F);
        LeftShoulderSpike2 = new ModelRenderer(this, 0, 34);
        LeftShoulderSpike2.setRotationPoint(1.8F, -0.1F, 0.0F);
        LeftShoulderSpike2.addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1);
        setRotateAngle(LeftShoulderSpike2, -3.141592653589793F, 0.0F, 0.2617993877991494F);
        HornR = new ModelRenderer(this, 48, 44);
        HornR.setRotationPoint(-3.6F, -8.0F, 0.0F);
        HornR.addBox(-1.0F, -0.5F, 0.0F, 2, 3, 5);
        setRotateAngle(HornR, 0.4363323129985824F, -0.33161255787892263F, -0.19198621771937624F);
        HornR2 = new ModelRenderer(this, 46, 36); HornR2.mirror = true;
        HornR2.setRotationPoint(0.0F, 0.3F, 4.5F);
        HornR2.addBox(-0.5F, -0.8F, -0.0F, 1, 2, 5);
        setRotateAngle(HornR2, -0.07504915783575616F, 0.5009094953223726F, 0.0F);
        RightLegSpike = new ModelRenderer(this, 0, 34);
        RightLegSpike.setRotationPoint(0.0F, 5.0F, 0.4F);
        RightLegSpike.addBox(-0.5F, 0.0F, 0.0F, 1, 3, 1);
        setRotateAngle(RightLegSpike, -1.4114477660878142F, 0.0F, 0.0F);
        LeftLegSpike3 = new ModelRenderer(this, 0, 34);
        LeftLegSpike3.setRotationPoint(0.8F, 0.0F, -0.8F);
        LeftLegSpike3.addBox(-0.5F, 0.0F, 0.0F, 1, 3, 1);
        setRotateAngle(LeftLegSpike3, -1.2217304763960306F, -1.2217304763960306F, 0.17453292519943295F);
        Teeth2 = new ModelRenderer(this, 6, 34); Teeth2.mirror = true;
        Teeth2.setRotationPoint(0.0F, -1.0F, 0.0F);
        Teeth2.addBox(-0.4F, 0.1F, -8.9F, 4, 1, 5);
        Teeth3 = new ModelRenderer(this, 6, 34);
        Teeth3.setRotationPoint(0.0F, 3.0F, 1.4F);
        Teeth3.addBox(-3.6F, 0.1F, -8.9F, 4, 1, 5);
        HeadFront = new ModelRenderer(this, 6, 44);
        HeadFront.setRotationPoint(0.0F, -5.6F, 0.0F);
        HeadFront.addBox(-3.5F, -2.8F, -8.8F, 7, 2, 5);
        setRotateAngle(HeadFront, 0.045553093477052F, 0.0F, 0.0F);
        LeftLegSpike2 = new ModelRenderer(this, 0, 34);
        LeftLegSpike2.setRotationPoint(0.7F, 3.6F, -0.4F);
        LeftLegSpike2.addBox(-0.5F, 0.0F, 0.0F, 1, 3, 1);
        setRotateAngle(LeftLegSpike2, -1.4114477660878142F, 0.0F, 0.0F);
        BackSpike3 = new ModelRenderer(this, 0, 34);
        BackSpike3.setRotationPoint(0.0F, 6.4F, 0.0F);
        BackSpike3.addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1);
        setRotateAngle(BackSpike3, 1.1838568316277536F, 0.0F, 0.0F);
        Teeth1 = new ModelRenderer(this, 6, 34);
        Teeth1.setRotationPoint(0.0F, -6.2F, 0.0F);
        Teeth1.addBox(-3.6F, 0.1F, -8.9F, 4, 1, 5);
        BackSpike2 = new ModelRenderer(this, 0, 34);
        BackSpike2.setRotationPoint(0.0F, 3.5F, 0.6F);
        BackSpike2.addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1);
        setRotateAngle(BackSpike2, 1.1838568316277536F, 0.0F, 0.0F);
        RightShoulderSpike1 = new ModelRenderer(this, 0, 34);
        RightShoulderSpike1.setRotationPoint(-0.5F, -1.2F, 0.0F);
        RightShoulderSpike1.addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1);
        setRotateAngle(RightShoulderSpike1, -3.141592653589793F, 0.0F, -0.17453292519943295F);
        HornL4 = new ModelRenderer(this, 46, 36); HornL4.mirror = true;
        HornL4.setRotationPoint(4.0F, -5.1F, -0.1F);
        HornL4.addBox(-0.5F, -0.8F, -0.0F, 1, 2, 5);
        setRotateAngle(HornL4, 0.12217304763960307F, 0.3141592653589793F, 0.03490658503988659F);
        Jaw = new ModelRenderer(this, 6, 51);
        Jaw.setRotationPoint(0.0F, -5.4F, 0.0F);
        Jaw.addBox(-3.5F, 4.0F, -7.4F, 7, 2, 5);
        setRotateAngle(Jaw, -0.091106186954104F, 0.0F, 0.0F);
        LeftShoulderSpike1 = new ModelRenderer(this, 0, 34);
        LeftShoulderSpike1.setRotationPoint(0.5F, -1.2F, 0.0F);
        LeftShoulderSpike1.addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1);
        setRotateAngle(LeftShoulderSpike1, -3.141592653589793F, 0.0F, 0.17453292519943295F);

        if (legs) {
            bipedRightLeg.addChild(RightLegSpike3);
            bipedRightLeg.addChild(RightLegSpike2);
            bipedLeftLeg.addChild(LeftLegSpike);
            bipedRightLeg.addChild(RightLegSpike);
            bipedLeftLeg.addChild(LeftLegSpike3);
            bipedLeftLeg.addChild(LeftLegSpike2);
        } else {
            bipedHead.addChild(HornR3);
            bipedRightArm.addChild(RightShoulderSpike2);
            HornL.addChild(HornL2);
            bipedHead.addChild(HornR4);
            Jaw.addChild(Teeth4);
            bipedHead.addChild(HornL3);
            bipedHead.addChild(HornL);
            bipedBody.addChild(BackSpike1);
            bipedLeftArm.addChild(LeftShoulderSpike2);
            bipedHead.addChild(HornR);
            HornR.addChild(HornR2);
            HeadFront.addChild(Teeth2);
            Jaw.addChild(Teeth3);
            bipedHead.addChild(HeadFront);
            bipedBody.addChild(BackSpike3);
            bipedHead.addChild(Teeth1);
            bipedBody.addChild(BackSpike2);
            bipedRightArm.addChild(RightShoulderSpike1);
            bipedHead.addChild(HornL4);
            bipedHead.addChild(Jaw);
            bipedLeftArm.addChild(LeftShoulderSpike1);
        }
    }

    private void setRotateAngle(ModelRenderer m, float x, float y, float z) {
        m.rotateAngleX = x; m.rotateAngleY = y; m.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                   float netHeadYaw, float headPitch, float scale, Entity entity) {
        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale, entity);
    }
}

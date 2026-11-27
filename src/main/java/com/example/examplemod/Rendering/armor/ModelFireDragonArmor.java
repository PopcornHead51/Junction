package com.example.examplemod.Rendering.armor;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelFireDragonArmor extends ModelBiped {

    public ModelRenderer HornL, HornR, HornL2, HornR2, HornL3, HornR3;
    public ModelRenderer HeadFront, Jaw, Teeth1, Teeth2;
    public ModelRenderer RightShoulderSpike1, RightShoulderSpike2;
    public ModelRenderer LeftShoulderSpike1, LeftShoulderSpike2;
    public ModelRenderer BackSpike1, BackSpike2, BackSpike3;
    public ModelRenderer LeftLegSpike, LeftLegSpike2, LeftLegSpike3;
    public ModelRenderer RightLegSpike, RightLegSpike2, RightLegSpike3;

    public ModelFireDragonArmor(float modelSize, boolean legs) {
        super(modelSize, 0, 64, 64);
        textureWidth = 64; textureHeight = 64;

        RightLegSpike3 = r(0,34); RightLegSpike3.setRotationPoint(-0.8F,0,-.8F); RightLegSpike3.addBox(-.5F,0,0,1,3,1,0); setRA(RightLegSpike3,-1.2217305F,1.2217305F,-.17453293F);
        LeftShoulderSpike2 = r(0,34); LeftShoulderSpike2.setRotationPoint(1.8F,-.1F,0); LeftShoulderSpike2.addBox(-.5F,0,-.5F,1,3,1,0); setRA(LeftShoulderSpike2,-3.1415927F,0,.2617994F);
        HornL2 = r(46,36); HornL2.mirror=true; HornL2.setRotationPoint(0,.3F,4.5F); HornL2.addBox(-.5F,-.8F,0,1,2,5,0); setRA(HornL2,-.07504916F,0,0);
        RightLegSpike = r(0,34); RightLegSpike.setRotationPoint(0,5,.4F); RightLegSpike.addBox(-.5F,0,0,1,3,1,0); setRA(RightLegSpike,-1.4114478F,0,0);
        HeadFront = r(6,44); HeadFront.setRotationPoint(0,-5.6F,0); HeadFront.addBox(-3.5F,-2.8F,-8.8F,7,2,5,0); setRA(HeadFront,.04555309F,0,0);
        HornL3 = r(46,36); HornL3.mirror=true; HornL3.setRotationPoint(4,-4,.7F); HornL3.addBox(-.5F,-.8F,0,1,2,5,0); setRA(HornL3,-.06981317F,.4886922F,.08726646F);
        LeftLegSpike = r(0,34); LeftLegSpike.setRotationPoint(0,5,.4F); LeftLegSpike.addBox(-.5F,0,0,1,3,1,0); setRA(LeftLegSpike,-1.4114478F,0,0);
        RightShoulderSpike1 = r(0,34); RightShoulderSpike1.setRotationPoint(-.5F,-1.2F,0); RightShoulderSpike1.addBox(-.5F,0,-.5F,1,3,1,0); setRA(RightShoulderSpike1,-3.1415927F,0,-.17453293F);
        HornL = r(48,44); HornL.mirror=true; HornL.setRotationPoint(3.6F,-8,1); HornL.addBox(-1,-.5F,0,2,3,5,0); setRA(HornL,.31415927F,.33161256F,.19198622F);
        HornR = r(48,44); HornR.setRotationPoint(-3.6F,-8,1); HornR.addBox(-1,-.5F,0,2,3,5,0); setRA(HornR,.31415927F,-.33161256F,-.19198622F);
        RightShoulderSpike2 = r(0,34); RightShoulderSpike2.setRotationPoint(-1.8F,-.1F,0); RightShoulderSpike2.addBox(-.5F,0,-.5F,1,3,1,0); setRA(RightShoulderSpike2,-3.1415927F,0,-.2617994F);
        Teeth2 = r(6,34); Teeth2.mirror=true; Teeth2.setRotationPoint(0,-1,0); Teeth2.addBox(-.4F,.1F,-8.9F,4,1,5,0);
        HornR3 = r(46,36); HornR3.mirror=true; HornR3.setRotationPoint(-4,-4,.7F); HornR3.addBox(-.5F,-.8F,0,1,2,5,0); setRA(HornR3,-.06981317F,-.4886922F,-.08726646F);
        BackSpike2 = r(0,34); BackSpike2.setRotationPoint(0,3.5F,.6F); BackSpike2.addBox(-.5F,0,-.5F,1,3,1,0); setRA(BackSpike2,1.1838568F,0,0);
        LeftLegSpike2 = r(0,34); LeftLegSpike2.setRotationPoint(.7F,3.6F,-.4F); LeftLegSpike2.addBox(-.5F,0,0,1,3,1,0); setRA(LeftLegSpike2,-1.4114478F,0,0);
        BackSpike1 = r(0,34); BackSpike1.setRotationPoint(0,.9F,.2F); BackSpike1.addBox(-.5F,0,-.5F,1,3,1,0); setRA(BackSpike1,1.1838568F,0,0);
        RightLegSpike2 = r(0,34); RightLegSpike2.setRotationPoint(-.7F,3.6F,-.4F); RightLegSpike2.addBox(-.5F,0,0,1,3,1,0); setRA(RightLegSpike2,-1.4114478F,0,0);
        BackSpike3 = r(0,34); BackSpike3.setRotationPoint(0,6.4F,0); BackSpike3.addBox(-.5F,0,-.5F,1,3,1,0); setRA(BackSpike3,1.1838568F,0,0);
        LeftShoulderSpike1 = r(0,34); LeftShoulderSpike1.setRotationPoint(.5F,-1.2F,0); LeftShoulderSpike1.addBox(-.5F,0,-.5F,1,3,1,0); setRA(LeftShoulderSpike1,-3.1415927F,0,.17453293F);
        Jaw = r(6,51); Jaw.setRotationPoint(0,-5.4F,0); Jaw.addBox(-3.5F,4,-7.4F,7,2,5,0); setRA(Jaw,-.09110619F,0,0);
        LeftLegSpike3 = r(0,34); LeftLegSpike3.setRotationPoint(.8F,0,-.8F); LeftLegSpike3.addBox(-.5F,0,0,1,3,1,0); setRA(LeftLegSpike3,-1.2217305F,-1.2217305F,.17453293F);
        HornR2 = r(46,36); HornR2.mirror=true; HornR2.setRotationPoint(0,.3F,4.5F); HornR2.addBox(-.5F,-.8F,0,1,2,5,0); setRA(HornR2,-.07504916F,0,0);
        Teeth1 = r(6,34); Teeth1.setRotationPoint(0,-1,0); Teeth1.addBox(-3.6F,.1F,-8.9F,4,1,5,0);

        if (legs) {
            bipedLeftLeg.addChild(LeftLegSpike3); bipedLeftLeg.addChild(LeftLegSpike2); bipedLeftLeg.addChild(LeftLegSpike);
            bipedRightLeg.addChild(RightLegSpike3); bipedRightLeg.addChild(RightLegSpike2); bipedRightLeg.addChild(RightLegSpike);
        } else {
            bipedLeftArm.addChild(LeftShoulderSpike2);
            HornL.addChild(HornL2);
            bipedHead.addChild(HeadFront); bipedHead.addChild(HornL3); bipedHead.addChild(HornL);
            bipedHead.addChild(HornR); bipedHead.addChild(HornR3); bipedHead.addChild(Jaw);
            bipedRightArm.addChild(RightShoulderSpike1); bipedRightArm.addChild(RightShoulderSpike2);
            HeadFront.addChild(Teeth2); HeadFront.addChild(Teeth1);
            bipedBody.addChild(BackSpike1); bipedBody.addChild(BackSpike2); bipedBody.addChild(BackSpike3);
            bipedLeftArm.addChild(LeftShoulderSpike1);
            HornR.addChild(HornR2);
        }
    }

    private ModelRenderer r(int u, int v) { return new ModelRenderer(this, u, v); }
    private void setRA(ModelRenderer m, float x, float y, float z) { m.rotateAngleX=x; m.rotateAngleY=y; m.rotateAngleZ=z; }

    @Override
    public void setRotationAngles(float ls, float lsa, float ait, float nhy, float hp, float sf, Entity e) {
        super.setRotationAngles(ls, lsa, ait, nhy, hp, sf, e);
    }
}
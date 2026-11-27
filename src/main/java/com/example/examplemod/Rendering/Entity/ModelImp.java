package com.example.examplemod.Rendering.Entity;

import net.minecraft.client.model.ModelRenderer;

public class ModelImp extends ModelFoglet {


    private final ModelRenderer horn0_l;
    private final ModelRenderer horn1_l;
    private final ModelRenderer horn2_l;
    private final ModelRenderer horn0_r;
    private final ModelRenderer horn1_r;
    private final ModelRenderer horn2_r;
    private final ModelRenderer tail0;
    private final ModelRenderer tail1;
    private final ModelRenderer tail2;

    public ModelImp() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.leg_r = new ModelRenderer(this, 8, 0);
        this.leg_r.setRotationPoint(-1.9F, 7.0F, 0.0F);
        this.leg_r.addBox(-1.0F, 0.0F, -1.0F, 2, 10, 2, 0.0F);
        this.setRotateAngle(leg_r, -0.5009094953223726F, 0.0F, 0.0F);
        this.head = new ModelRenderer(this, 16, 0);
        this.head.setRotationPoint(0.0F, 1.0F, 0.0F);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
        this.setRotateAngle(head, -0.5009094953223726F, 0.0F, 0.0F);
        this.arm_l = new ModelRenderer(this, 0, 0);
        this.arm_l.mirror = true;
        this.arm_l.setRotationPoint(3.0F, 3.0F, 0.0F);
        this.arm_l.addBox(0.0F, -1.0F, -1.0F, 2, 12, 2, 0.0F);
        this.setRotateAngle(arm_l, -0.9023352232810683F, 0.10000736613927509F, -0.10000736613927509F);
        this.head_ear_r = new ModelRenderer(this, 16, 0);
        this.head_ear_r.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.head_ear_r.addBox(-7.0F, -6.0F, 0.0F, 3, 4, 1, 0.0F);
        this.head_ear_l = new ModelRenderer(this, 16, 0);
        this.head_ear_l.mirror = true;
        this.head_ear_l.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.head_ear_l.addBox(4.0F, -6.0F, 0.0F, 3, 4, 1, 0.0F);
        this.leg_l = new ModelRenderer(this, 8, 0);
        this.leg_l.mirror = true;
        this.leg_l.setRotationPoint(1.9F, 7.0F, 0.0F);
        this.leg_l.addBox(-1.0F, 0.0F, -1.0F, 2, 10, 2, 0.0F);
        this.setRotateAngle(leg_l, -0.5009094953223726F, 0.0F, 0.0F);
        this.arm_r = new ModelRenderer(this, 0, 0);
        this.arm_r.setRotationPoint(-3.0F, 3.0F, 0.0F);
        this.arm_r.addBox(-2.0F, -1.0F, -1.0F, 2, 12, 2, 0.0F);
        this.setRotateAngle(arm_r, -0.9023352232810683F, -0.10000736613927509F, 0.10000736613927509F);
        this.torso = new ModelRenderer(this, 0, 14);
        this.torso.setRotationPoint(-0.0F, 8.0F, -3.0F);
        this.torso.addBox(-3.0F, 0.0F, -2.0F, 6, 8, 4, 0.0F);
        this.setRotateAngle(torso, 0.5009094953223726F, 0.0F, 0.0F);
        this.torso.addChild(this.leg_r);
        this.torso.addChild(this.head);
        this.torso.addChild(this.arm_l);
        this.head.addChild(this.head_ear_r);
        this.head.addChild(this.head_ear_l);
        this.torso.addChild(this.leg_l);
        this.torso.addChild(this.arm_r);

        this.horn0_l = new ModelRenderer(this);
        this.horn0_l.setRotationPoint(-2.0F, -7.0F, -3.0F);
        this.head.addChild(this.horn0_l);
        this.setRotateAngle(this.horn0_l, 0.821F, 0.0F, 0.0F);
        this.horn0_l.addBox(-1.0F, -3.0F, -1.0F, 2, 3, 2);

        this.horn1_l = new ModelRenderer(this);
        this.horn1_l.setRotationPoint(0.0F, -3.0F, -1.0F);
        this.horn0_l.addChild(this.horn1_l);
        this.setRotateAngle(this.horn1_l, -1.2901F, 0.0F, 0.0F);
        this.horn1_l.addBox(-1.0F, -3.0F, 0.0F, 2, 3, 2);

        this.horn2_l = new ModelRenderer(this);
        this.horn2_l.setRotationPoint(0.0F, -3.0F, 0.0F);
        this.horn1_l.addChild(this.horn2_l);
        this.setRotateAngle(this.horn2_l, -0.7037F, 0.0F, 0.0F);
        this.horn2_l.addBox(-0.5F, -3.0F, 0.0F, 1, 3, 1);

        this.horn0_r = new ModelRenderer(this);
        this.horn0_r.setRotationPoint(2.0F, -7.0F, -3.0F);
        this.head.addChild(this.horn0_r);
        this.setRotateAngle(this.horn0_r, 0.821F, 0.0F, 0.0F);
        this.horn0_r.addBox(-1.0F, -3.0F, -1.0F, 2, 3, 2);

        this.horn1_r = new ModelRenderer(this);
        this.horn1_r.setRotationPoint(0.0F, -3.0F, -1.0F);
        this.horn0_r.addChild(this.horn1_r);
        this.setRotateAngle(this.horn1_r, -1.2901F, 0.0F, 0.0F);
        this.horn1_r.addBox(-1.0F, -3.0F, 0.0F, 2, 3, 2);

        this.horn2_r = new ModelRenderer(this);
        this.horn2_r.setRotationPoint(0.0F, -3.0F, 0.0F);
        this.horn1_r.addChild(this.horn2_r);
        this.setRotateAngle(horn2_r, -0.7037F, 0.0F, 0.0F);
        this.horn2_r.addBox(-0.5F, -3.0F, 0.0F, 1, 3, 1);

        this.tail0 = new ModelRenderer(this);
        this.tail0.setRotationPoint(0.0F, 7.9F, 0.9F);
        this.torso.addChild(this.tail0);
        this.setRotateAngle(this.tail0, -2.1857F, 0.0F, 0.0F);
        this.tail0.addBox(-0.5F, -6.0F, -0.5F, 1, 6, 1);

        this.tail1 = new ModelRenderer(this);
        this.tail1.setRotationPoint(0.0F, -6.0F, 0.5F);
        this.tail0.addChild(this.tail1);
        this.setRotateAngle(this.tail1, 0.8994F, 0.0F, 0.0F);
        this.tail1.addBox(-0.5F, -5.0F, -1.0F, 1, 5, 1);

        this.tail2 = new ModelRenderer(this);
        this.tail2.setRotationPoint(0.0F, -5.0F, 0.0F);
        this.tail1.addChild(this.tail2);
        this.setRotateAngle(this.tail2, 0.939F, 0.0F, 0.0F);
        this.tail2.addBox(-0.5F, -4.0F, -1.0F, 1, 4, 1);
    }
}

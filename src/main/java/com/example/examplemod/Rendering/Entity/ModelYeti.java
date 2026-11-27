package com.example.examplemod.Rendering.Entity;

// Auto-converted from Blockbench export by bb_to_1710.py
// Target: Minecraft Forge 1.7.10
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelYeti extends ModelBase {

    public ModelRenderer base;
    public ModelRenderer arm3;
    public ModelRenderer part4;
    public ModelRenderer part7;
    public ModelRenderer part24;
    public ModelRenderer arm1;
    public ModelRenderer subarm;
    public ModelRenderer part5_r1;
    public ModelRenderer head;
    public ModelRenderer arms2;
    public ModelRenderer part28;
    public ModelRenderer subarm2;
    public ModelRenderer eye;
    public ModelRenderer part18_r1;
    public ModelRenderer arm4;
    public ModelRenderer part3;
    public ModelRenderer part6;
    public ModelRenderer part23;
    public ModelRenderer arm5;
    public ModelRenderer part17;
    public ModelRenderer part20;
    public ModelRenderer part20_r1;
    public ModelRenderer arm6;
    public ModelRenderer part14;
    public ModelRenderer part19;
    public ModelRenderer arm7;
    public ModelRenderer part16;
    public ModelRenderer part21;
    public ModelRenderer part21_r1;
    public ModelRenderer arm8;
    public ModelRenderer part9;
    public ModelRenderer part25;
    public ModelRenderer head2;
    public ModelRenderer part1_r1;

    public ModelYeti() {

        textureWidth = 128;
        textureHeight = 64;

        base = new ModelRenderer(this);
        base.setRotationPoint(0.0F, 24.0F, 0.0F);
        setAngle(base, 0.0F, -1.5708F, 0.0F);


        arm3 = new ModelRenderer(this);
        arm3.setRotationPoint(7.0F, -20.0F, -5.0F);
        base.addChild(arm3);
        arm3.cubeList.add(new ModelBox(arm3, 75, 35, 10.0F, 0.0F, 0.0F, -13, 2, 2, 0.0F));

        part4 = new ModelRenderer(this);
        part4.setRotationPoint(8.0F, 1.0F, 1.0F);
        arm3.addChild(part4);
        part4.cubeList.add(new ModelBox(part4, 75, 35, 0.0F, -22.0F, -1.0F, 2, 21, 2, 0.0F));

        part7 = new ModelRenderer(this);
        part7.setRotationPoint(0.0F, -20.0F, 0.0F);
        part4.addChild(part7);
        part7.cubeList.add(new ModelBox(part7, 75, 35, -13.0F, -2.0F, -1.0F, 13, 2, 2, 0.0F));

        part24 = new ModelRenderer(this);
        part24.setRotationPoint(-13.0F, -1.0F, 1.0F);
        part7.addChild(part24);
        setAngle(part24, 0.0F, 3.1416F, 0.0F);
        part24.cubeList.add(new ModelBox(part24, 0, 46, -1.0F, -3.0F, -2.0F, 6, 6, 6, 0.0F));

        arm1 = new ModelRenderer(this);
        arm1.setRotationPoint(0.0F, -25.0F, 0.0F);
        base.addChild(arm1);
        arm1.cubeList.add(new ModelBox(arm1, 75, 35, -1.0F, -8.0F, -1.0F, 2, 8, 2, 0.0F));

        subarm = new ModelRenderer(this);
        subarm.setRotationPoint(0.0F, -7.0F, 0.0F);
        arm1.addChild(subarm);
        setAngle(subarm, 0.0F, -1.5708F, 0.0F);


        part5_r1 = new ModelRenderer(this);
        part5_r1.setRotationPoint(0.0F, 32.0F, 0.0F);
        subarm.addChild(part5_r1);
        setAngle(part5_r1, 0.0F, 1.5708F, 0.0F);
        part5_r1.cubeList.add(new ModelBox(part5_r1, 75, 35, -14.0F, -33.0F, -1.0F, 13, 2, 2, 0.0F));

        head = new ModelRenderer(this);
        head.setRotationPoint(0.0F, -1.0F, 14.0F);
        subarm.addChild(head);
        setAngle(head, 0.0F, -1.5708F, 0.0F);
        head.cubeList.add(new ModelBox(head, 0, 46, 0.0F, -2.0F, -3.0F, 6, 6, 6, 0.0F));

        arms2 = new ModelRenderer(this);
        arms2.setRotationPoint(0.0F, 0.0F, 0.0F);
        base.addChild(arms2);


        part28 = new ModelRenderer(this);
        part28.setRotationPoint(-3.0F, -19.0F, -6.0F);
        arms2.addChild(part28);
        part28.cubeList.add(new ModelBox(part28, 75, 35, 0.0F, -1.0F, -7.0F, 2, 2, 7, 0.0F));

        subarm2 = new ModelRenderer(this);
        subarm2.setRotationPoint(0.0F, 0.0F, -6.0F);
        part28.addChild(subarm2);
        subarm2.cubeList.add(new ModelBox(subarm2, 75, 35, -11.0F, -1.0F, -1.0F, 11, 2, 2, 0.0F));

        eye = new ModelRenderer(this);
        eye.setRotationPoint(-11.0F, 0.0F, 0.0F);
        subarm2.addChild(eye);
        setAngle(eye, 0.0F, -1.5708F, 0.0F);


        part18_r1 = new ModelRenderer(this);
        part18_r1.setRotationPoint(2.0F, 0.0F, 26.0F);
        eye.addChild(part18_r1);
        setAngle(part18_r1, 0.0F, -1.5708F, 0.0F);
        part18_r1.cubeList.add(new ModelBox(part18_r1, 0, 46, -26.0F, -3.0F, -1.0F, 6, 6, 6, 0.0F));

        arm4 = new ModelRenderer(this);
        arm4.setRotationPoint(8.0F, -19.0F, 5.0F);
        base.addChild(arm4);
        arm4.cubeList.add(new ModelBox(arm4, 75, 35, 9.0F, -1.0F, -2.0F, -13, 2, 2, 0.0F));

        part3 = new ModelRenderer(this);
        part3.setRotationPoint(8.0F, -1.0F, -1.0F);
        arm4.addChild(part3);
        part3.cubeList.add(new ModelBox(part3, 75, 35, -1.0F, -21.0F, -1.0F, 2, 21, 2, 0.0F));

        part6 = new ModelRenderer(this);
        part6.setRotationPoint(0.0F, -20.0F, 0.0F);
        part3.addChild(part6);
        part6.cubeList.add(new ModelBox(part6, 75, 35, -14.0F, -1.0F, -1.0F, 13, 2, 2, 0.0F));

        part23 = new ModelRenderer(this);
        part23.setRotationPoint(-16.0F, 0.0F, 1.0F);
        part6.addChild(part23);
        setAngle(part23, 0.0F, 3.1416F, 0.0F);
        part23.cubeList.add(new ModelBox(part23, 0, 46, -2.0F, -3.0F, -2.0F, 6, 6, 6, 0.0F));

        arm5 = new ModelRenderer(this);
        arm5.setRotationPoint(2.0F, -23.0F, 6.0F);
        base.addChild(arm5);
        setAngle(arm5, 0.0F, 0.0F, 0.0F);
        arm5.cubeList.add(new ModelBox(arm5, 75, 35, -1.0F, 0.0F, 0.0F, 2, 2, 15, 0.0F));

        part17 = new ModelRenderer(this);
        part17.setRotationPoint(-1.0F, 1.0F, 14.0F);
        arm5.addChild(part17);
        part17.cubeList.add(new ModelBox(part17, 75, 35, -11.0F, -1.0F, -1.0F, 11, 2, 2, 0.0F));

        part20 = new ModelRenderer(this);
        part20.setRotationPoint(-9.0F, 0.0F, 0.0F);
        part17.addChild(part20);


        part20_r1 = new ModelRenderer(this);
        part20_r1.setRotationPoint(-3.0F, 0.0F, 0.0F);
        part20.addChild(part20_r1);
        setAngle(part20_r1, 0.0F, 3.1416F, 0.0F);
        part20_r1.cubeList.add(new ModelBox(part20_r1, 0, 46, -3.0F, -3.0F, -3.0F, 6, 6, 6, 0.0F));

        arm6 = new ModelRenderer(this);
        arm6.setRotationPoint(-2.0F, -19.0F, 6.0F);
        base.addChild(arm6);
        arm6.cubeList.add(new ModelBox(arm6, 75, 35, -1.0F, -1.0F, 0.0F, 2, 2, 7, 0.0F));

        part14 = new ModelRenderer(this);
        part14.setRotationPoint(-1.0F, 0.0F, 7.0F);
        arm6.addChild(part14);
        setAngle(part14, 0.0F, 0.0F, 0.0F);
        part14.cubeList.add(new ModelBox(part14, 75, 35, -11.0F, -1.0F, -2.0F, 11, 2, 2, 0.0F));

        part19 = new ModelRenderer(this);
        part19.setRotationPoint(-11.0F, 0.0F, 0.0F);
        part14.addChild(part19);
        setAngle(part19, 0.0F, 3.1416F, 0.0F);
        part19.cubeList.add(new ModelBox(part19, 0, 46, 0.0F, -3.0F, -2.0F, 6, 6, 6, 0.0F));

        arm7 = new ModelRenderer(this);
        arm7.setRotationPoint(2.0F, -22.0F, -7.0F);
        base.addChild(arm7);
        arm7.cubeList.add(new ModelBox(arm7, 75, 35, -1.0F, -1.0F, -14.0F, 2, 2, 15, 0.0F));

        part16 = new ModelRenderer(this);
        part16.setRotationPoint(0.0F, 0.0F, -13.0F);
        arm7.addChild(part16);
        part16.cubeList.add(new ModelBox(part16, 75, 35, -12.0F, -1.0F, -1.0F, 11, 2, 2, 0.0F));

        part21 = new ModelRenderer(this);
        part21.setRotationPoint(-10.0F, 0.0F, 0.0F);
        part16.addChild(part21);


        part21_r1 = new ModelRenderer(this);
        part21_r1.setRotationPoint(-3.0F, 1.0F, 0.0F);
        part21.addChild(part21_r1);
        setAngle(part21_r1, 0.0F, 3.1416F, 0.0F);
        part21_r1.cubeList.add(new ModelBox(part21_r1, 0, 46, -3.0F, -4.0F, -3.0F, 6, 6, 6, 0.0F));

        arm8 = new ModelRenderer(this);
        arm8.setRotationPoint(0.0F, -12.0F, 0.0F);
        base.addChild(arm8);
        arm8.cubeList.add(new ModelBox(arm8, 75, 35, -1.0F, -1.0F, -1.0F, 2, 8, 2, 0.0F));

        part9 = new ModelRenderer(this);
        part9.setRotationPoint(0.0F, 6.0F, 0.0F);
        arm8.addChild(part9);
        part9.cubeList.add(new ModelBox(part9, 75, 35, -14.0F, -1.0F, -1.0F, 13, 2, 2, 0.0F));

        part25 = new ModelRenderer(this);
        part25.setRotationPoint(-14.0F, 0.0F, 0.0F);
        part9.addChild(part25);
        setAngle(part25, 0.0F, 3.1416F, 0.0F);
        part25.cubeList.add(new ModelBox(part25, 0, 46, 0.0F, -3.0F, -3.0F, 6, 6, 6, 0.0F));

        head2 = new ModelRenderer(this);
        head2.setRotationPoint(0.0F, -19.0F, 0.0F);
        base.addChild(head2);


        part1_r1 = new ModelRenderer(this);
        part1_r1.setRotationPoint(0.0F, 19.0F, 0.0F);
        head2.addChild(part1_r1);
        setAngle(part1_r1, 0.0F, 3.1416F, 0.0F);
        part1_r1.cubeList.add(new ModelBox(part1_r1, 0, 0, -8.0F, -25.0F, -6.0F, 12, 12, 12, 0.0F));

    }

    @Override
    public void render(Entity entity, float f, float f1, float f2,
                       float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.base.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        float ageInTicks = f2;
        // --- arm1 ---
        this.arm1.rotateAngleZ = 0.0873F + MathHelper.sin(ageInTicks * 0.0393F + 0.3535F) * 1.1345F;
        // --- subarm ---
        this.subarm.rotateAngleX = 1.7191F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 2.1555F;
        this.subarm.rotateAngleY = 0.1813F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.1813F;
        this.subarm.rotateAngleZ = -1.0824F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 1.0824F;
        // --- head ---
        this.head.rotateAngleX = -1.1557F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 1.1557F;
        this.head.rotateAngleY = 0.3589F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.3589F;
        this.head.rotateAngleZ = 1.1317F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 1.1317F;
        // --- part3 ---
        this.part3.rotateAngleX = 0.1615F + MathHelper.sin(ageInTicks * 0.0393F + -0.6305F) * 0.1259F;
        this.part3.rotateAngleY = -0.1577F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.1577F;
        this.part3.rotateAngleZ = 0.0462F + MathHelper.sin(ageInTicks * 0.0393F + -0.1548F) * 0.2996F;
        // --- part4 ---
        this.part4.rotateAngleX = 0.1475F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.1475F;
        this.part4.rotateAngleY = 0.0243F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.0243F;
        this.part4.rotateAngleZ = 0.1819F + MathHelper.sin(ageInTicks * 0.0393F + -0.3470F) * 0.1501F;
        // --- part6 ---
        this.part6.rotateAngleX = -0.2985F + MathHelper.sin(ageInTicks * 0.0393F + -0.1433F) * 0.0483F;
        this.part6.rotateAngleY = -0.1790F + MathHelper.sin(ageInTicks * 0.0393F + 0.0206F) * 0.2165F;
        this.part6.rotateAngleZ = 0.2503F + MathHelper.sin(ageInTicks * 0.0393F + -0.7801F) * 0.3559F;
        // --- part7 ---
        this.part7.rotateAngleZ = 0.4800F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.2618F;
        // --- arm8 ---
        this.arm8.rotateAngleX = -0.1106F + MathHelper.sin(ageInTicks * 0.0393F + 0.3968F) * 0.3057F;
        this.arm8.rotateAngleY = -0.3346F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.3345F;
        this.arm8.rotateAngleZ = -0.5543F + MathHelper.sin(ageInTicks * 0.0393F + -0.3476F) * 0.3255F;
        // --- part9 ---
        this.part9.rotateAngleX = 0.1464F + MathHelper.sin(ageInTicks * 0.0393F + -0.3191F) * 0.4666F;
        this.part9.rotateAngleY = 0.3534F + MathHelper.sin(ageInTicks * 0.0393F + -1.1452F) * 0.3880F;
        this.part9.rotateAngleZ = -0.1547F + MathHelper.sin(ageInTicks * 0.0393F + 0.9807F) * 0.7113F;
        // --- arm6 ---
        this.arm6.rotateAngleX = -0.3179F + MathHelper.sin(ageInTicks * 0.0393F + 1.0473F) * 0.2992F;
        this.arm6.rotateAngleY = 0.6966F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.1886F;
        this.arm6.rotateAngleZ = -0.3108F + MathHelper.sin(ageInTicks * 0.0393F + 0.8412F) * 0.4317F;
        // --- arm7 ---
        this.arm7.rotateAngleX = -0.4511F + MathHelper.sin(ageInTicks * 0.0393F + 0.4185F) * 0.3413F;
        this.arm7.rotateAngleY = -0.3144F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.5223F;
        this.arm7.rotateAngleZ = 0.2385F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.3051F;
        // --- arm5 ---
        this.arm5.rotateAngleX = 0.6363F + MathHelper.sin(ageInTicks * 0.0393F + 0.1768F) * 0.5972F;
        this.arm5.rotateAngleY = -0.2916F + MathHelper.sin(ageInTicks * 0.0393F + -0.1898F) * 0.5089F;
        this.arm5.rotateAngleZ = -0.0379F + MathHelper.sin(ageInTicks * 0.0393F + -0.3166F) * 0.5318F;
        // --- part14 ---
        this.part14.rotateAngleX = -0.2128F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.2128F;
        this.part14.rotateAngleY = -0.2678F + MathHelper.sin(ageInTicks * 0.0393F + -0.5611F) * 0.3987F;
        this.part14.rotateAngleZ = -0.0295F + MathHelper.sin(ageInTicks * 0.0393F + 0.0510F) * 0.5781F;
        // --- subarm2 ---
        this.subarm2.rotateAngleX = -0.0888F + MathHelper.sin(ageInTicks * 0.0393F + -1.1230F) * 0.1848F;
        this.subarm2.rotateAngleY = 0.1599F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.4179F;
        this.subarm2.rotateAngleZ = -0.1054F + MathHelper.sin(ageInTicks * 0.0393F + 0.1007F) * 0.2819F;
        // --- part16 ---
        this.part16.rotateAngleX = 0.3175F + MathHelper.sin(ageInTicks * 0.0393F + -0.9987F) * 0.3776F;
        this.part16.rotateAngleY = -0.2748F + MathHelper.sin(ageInTicks * 0.0393F + 0.1873F) * 0.5384F;
        this.part16.rotateAngleZ = -0.1495F + MathHelper.sin(ageInTicks * 0.0393F + 0.4604F) * 0.3366F;
        // --- part17 ---
        this.part17.rotateAngleX = 0.0087F + MathHelper.sin(ageInTicks * 0.0393F + -0.0449F) * 0.1934F;
        this.part17.rotateAngleY = 0.1091F + MathHelper.sin(ageInTicks * 0.0393F + 0.3156F) * 0.6327F;
        this.part17.rotateAngleZ = -0.2941F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.2941F;
        // --- eye ---
        this.eye.rotateAngleX = -0.2120F + MathHelper.sin(ageInTicks * 0.0393F + 0.5068F) * 0.5248F;
        this.eye.rotateAngleY = 0.5472F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.3234F;
        this.eye.rotateAngleZ = 0.5244F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.5239F;
        // --- part19 ---
        this.part19.rotateAngleX = -0.6458F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.5149F;
        this.part19.rotateAngleY = -0.1745F + MathHelper.sin(ageInTicks * 0.0393F + -0.2014F) * 0.2618F;
        this.part19.rotateAngleZ = 0.2094F + MathHelper.sin(ageInTicks * 0.0393F + -0.3398F) * 0.5236F;
        // --- part20 ---
        this.part20.rotateAngleX = -0.6555F + MathHelper.sin(ageInTicks * 0.0393F + 0.0374F) * 0.4616F;
        this.part20.rotateAngleY = 0.0503F + MathHelper.sin(ageInTicks * 0.0393F + 0.3602F) * 0.2090F;
        this.part20.rotateAngleZ = -0.0907F + MathHelper.sin(ageInTicks * 0.0393F + 0.4443F) * 0.3527F;
        // --- part21 ---
        this.part21.rotateAngleX = -0.3033F + MathHelper.sin(ageInTicks * 0.0393F + 1.1854F) * 0.6845F;
        this.part21.rotateAngleY = 0.5037F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.4244F;
        this.part21.rotateAngleZ = -0.1652F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.3366F;
        // --- part23 ---
        this.part23.rotateAngleX = 2.9130F + MathHelper.sin(ageInTicks * 0.0393F + -0.0448F) * 0.6174F;
        this.part23.rotateAngleY = -3.3481F + MathHelper.sin(ageInTicks * 0.0393F + 0.3008F) * 0.4364F;
        this.part23.rotateAngleZ = -3.1281F + MathHelper.sin(ageInTicks * 0.0393F + 0.1028F) * 0.6300F;
        // --- part24 ---
        this.part24.rotateAngleX = 0.4276F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.4276F;
        this.part24.rotateAngleY = 0.0393F + MathHelper.sin(ageInTicks * 0.0393F + -0.4935F) * 0.0829F;
        this.part24.rotateAngleZ = -0.0654F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.0654F;
        // --- part25 ---
        this.part25.rotateAngleX = 0.0349F + MathHelper.sin(ageInTicks * 0.0393F + -0.2527F) * 0.1396F;
        this.part25.rotateAngleY = -0.0349F + MathHelper.sin(ageInTicks * 0.0393F + 0.2527F) * 0.1396F;
        this.part25.rotateAngleZ = 0.8214F + MathHelper.sin(ageInTicks * 0.0393F + -0.8771F) * 0.4440F;
        // --- arm3 ---
        this.arm3.rotateAngleX = 0.2470F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.2470F;
        this.arm3.rotateAngleY = 0.3207F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.3207F;
        this.arm3.rotateAngleZ = -0.6910F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.3419F;
        // --- arm4 ---
        this.arm4.rotateAngleX = -0.5369F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.3187F;
        this.arm4.rotateAngleY = -0.3997F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.3997F;
        this.arm4.rotateAngleZ = -0.3505F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.3505F;
        // --- part28 ---
        this.part28.rotateAngleX = 0.5094F + MathHelper.sin(ageInTicks * 0.0393F + -0.9009F) * 0.2772F;
        this.part28.rotateAngleY = -0.2967F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.4236F;
        this.part28.rotateAngleZ = -0.5349F + MathHelper.sin(ageInTicks * 0.0393F + 1.5708F) * 0.3391F;
        // --- head2 ---
        this.head2.rotateAngleX = 0.0065F + MathHelper.sin(ageInTicks * 0.0393F + -0.6594F) * 0.0107F;
        this.head2.rotateAngleY = -0.0636F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.1982F;
        this.head2.rotateAngleZ = 0.0660F + MathHelper.sin(ageInTicks * 0.0393F + -1.5708F) * 0.0660F;
    }

    public void setAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}

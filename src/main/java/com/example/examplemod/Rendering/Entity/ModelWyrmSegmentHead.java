package com.example.examplemod.Rendering.Entity;

// Auto-converted from Blockbench export by bb_to_1710.py
// Target: Minecraft Forge 1.7.10
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelWyrmSegmentHead extends ModelBase {

    public ModelRenderer head;
    public ModelRenderer topFlap;
    public ModelRenderer cube_r1;
    public ModelRenderer bottomFlap;
    public ModelRenderer cube_r2;
    public ModelRenderer mouth;
    public ModelRenderer cube_r3;
    public ModelRenderer submouth;
    public ModelRenderer cube_r4;
    public ModelRenderer mouth2;
    public ModelRenderer cube_r5;
    public ModelRenderer submouth2;
    public ModelRenderer cube_r6;
    public ModelRenderer mouth3;
    public ModelRenderer cube_r7;
    public ModelRenderer submouth3;
    public ModelRenderer cube_r8;
    public ModelRenderer mouth4;
    public ModelRenderer cube_r9;
    public ModelRenderer submouth4;
    public ModelRenderer cube_r10;
    public ModelRenderer smallmouth;
    public ModelRenderer cube_r11;
    public ModelRenderer smathmouth2;
    public ModelRenderer cube_r12;
    public ModelRenderer smallmouth3;
    public ModelRenderer cube_r13;

    public ModelWyrmSegmentHead() {

        textureWidth = 128;
        textureHeight = 128;

        head = new ModelRenderer(this);
        head.setRotationPoint(3.0F, 8.0F, 0.0F);
        head.cubeList.add(new ModelBox(head, 64, 70, -7.0F, 4.0F, 9.0F, 8, 8, 2, 0.0F));
        head.cubeList.add(new ModelBox(head, 72, 51, -7.0F, 4.0F, -9.0F, 8, 8, 2, 0.0F));
        head.cubeList.add(new ModelBox(head, 0, 32, -19.0F, 4.0F, -3.0F, 8, 8, 8, 0.0F));
        head.cubeList.add(new ModelBox(head, 0, 0, -11.0F, 0.0F, -7.0F, 16, 16, 16, 0.0F));

        topFlap = new ModelRenderer(this);
        topFlap.setRotationPoint(0.0F, 0.0F, 1.0F);
        head.addChild(topFlap);


        cube_r1 = new ModelRenderer(this);
        cube_r1.setRotationPoint(-3.0F, 0.0F, -1.0F);
        topFlap.addChild(cube_r1);
        setAngle(cube_r1, 0.0F, 0.0F, -0.9599F);
        cube_r1.cubeList.add(new ModelBox(cube_r1, 56, 32, -1.0F, -7.0F, -3.0F, 3, 11, 8, 0.0F));

        bottomFlap = new ModelRenderer(this);
        bottomFlap.setRotationPoint(1.0F, 16.0F, 1.0F);
        head.addChild(bottomFlap);


        cube_r2 = new ModelRenderer(this);
        cube_r2.setRotationPoint(-4.0F, 0.0F, -1.0F);
        bottomFlap.addChild(cube_r2);
        setAngle(cube_r2, 0.0F, 0.0F, 0.9599F);
        cube_r2.cubeList.add(new ModelBox(cube_r2, 64, 0, -1.0F, -4.0F, -3.0F, 3, 11, 8, 0.0F));

        mouth = new ModelRenderer(this);
        mouth.setRotationPoint(5.0F, 4.0F, 0.0F);
        head.addChild(mouth);


        cube_r3 = new ModelRenderer(this);
        cube_r3.setRotationPoint(-1.0F, 0.0F, 1.0F);
        mouth.addChild(cube_r3);
        setAngle(cube_r3, 0.0F, 0.0F, 0.7418F);
        cube_r3.cubeList.add(new ModelBox(cube_r3, 32, 32, -1.0F, -10.0F, -5.0F, 2, 10, 10, 0.0F));

        submouth = new ModelRenderer(this);
        submouth.setRotationPoint(5.0F, -7.0F, 0.0F);
        mouth.addChild(submouth);


        cube_r4 = new ModelRenderer(this);
        cube_r4.setRotationPoint(-1.0F, 2.0F, 1.0F);
        submouth.addChild(cube_r4);
        setAngle(cube_r4, 0.0F, 0.0F, 1.9199F);
        cube_r4.cubeList.add(new ModelBox(cube_r4, 24, 52, -3.0F, -9.0F, -5.0F, 2, 8, 10, 0.0F));

        mouth2 = new ModelRenderer(this);
        mouth2.setRotationPoint(5.0F, 13.0F, 1.0F);
        head.addChild(mouth2);


        cube_r5 = new ModelRenderer(this);
        cube_r5.setRotationPoint(0.0F, 0.0F, 0.0F);
        mouth2.addChild(cube_r5);
        setAngle(cube_r5, 0.0F, 0.0F, -0.7418F);
        cube_r5.cubeList.add(new ModelBox(cube_r5, 0, 48, -2.0F, 0.0F, -5.0F, 2, 10, 10, 0.0F));

        submouth2 = new ModelRenderer(this);
        submouth2.setRotationPoint(5.0F, 7.0F, 0.0F);
        mouth2.addChild(submouth2);


        cube_r6 = new ModelRenderer(this);
        cube_r6.setRotationPoint(1.0F, 0.0F, -1.0F);
        submouth2.addChild(cube_r6);
        setAngle(cube_r6, 0.0F, 0.0F, -1.8326F);
        cube_r6.cubeList.add(new ModelBox(cube_r6, 48, 52, -1.0F, -1.0F, -4.0F, 2, 8, 10, 0.0F));

        mouth3 = new ModelRenderer(this);
        mouth3.setRotationPoint(6.0F, 9.0F, -5.0F);
        head.addChild(mouth3);


        cube_r7 = new ModelRenderer(this);
        cube_r7.setRotationPoint(-1.0F, 0.0F, 0.0F);
        mouth3.addChild(cube_r7);
        setAngle(cube_r7, 0.0F, 0.7418F, 0.0F);
        cube_r7.cubeList.add(new ModelBox(cube_r7, 64, 19, 0.0F, -5.0F, -1.0F, 10, 10, 2, 0.0F));

        submouth3 = new ModelRenderer(this);
        submouth3.setRotationPoint(6.0F, 0.0F, -8.0F);
        mouth3.addChild(submouth3);


        cube_r8 = new ModelRenderer(this);
        cube_r8.setRotationPoint(0.0F, -3.0F, 1.0F);
        submouth3.addChild(cube_r8);
        setAngle(cube_r8, 0.0F, 1.1345F, 0.0F);
        cube_r8.cubeList.add(new ModelBox(cube_r8, 0, 68, -1.0F, -2.0F, 0.0F, 2, 10, 8, 0.0F));

        mouth4 = new ModelRenderer(this);
        mouth4.setRotationPoint(5.0F, 10.0F, 7.0F);
        head.addChild(mouth4);


        cube_r9 = new ModelRenderer(this);
        cube_r9.setRotationPoint(0.0F, -1.0F, 0.0F);
        mouth4.addChild(cube_r9);
        setAngle(cube_r9, 0.0F, -0.7418F, 0.0F);
        cube_r9.cubeList.add(new ModelBox(cube_r9, 20, 70, -1.0F, -5.0F, -1.0F, 10, 10, 2, 0.0F));

        submouth4 = new ModelRenderer(this);
        submouth4.setRotationPoint(7.0F, -1.0F, 6.0F);
        mouth4.addChild(submouth4);


        cube_r10 = new ModelRenderer(this);
        cube_r10.setRotationPoint(-1.0F, -1.0F, -1.0F);
        submouth4.addChild(cube_r10);
        setAngle(cube_r10, 0.0F, 0.3927F, 0.0F);
        cube_r10.cubeList.add(new ModelBox(cube_r10, 44, 70, 0.0F, -4.0F, 0.0F, 8, 10, 2, 0.0F));

        smallmouth = new ModelRenderer(this);
        smallmouth.setRotationPoint(6.0F, 8.0F, -2.0F);
        head.addChild(smallmouth);


        cube_r11 = new ModelRenderer(this);
        cube_r11.setRotationPoint(-1.0F, -1.0F, 1.0F);
        smallmouth.addChild(cube_r11);
        setAngle(cube_r11, -0.6109F, -0.2182F, 0.0F);
        cube_r11.cubeList.add(new ModelBox(cube_r11, 78, 31, -1.0F, -2.0F, -1.0F, 5, 5, 1, 0.0F));

        smathmouth2 = new ModelRenderer(this);
        smathmouth2.setRotationPoint(5.0F, 8.0F, 3.0F);
        head.addChild(smathmouth2);


        cube_r12 = new ModelRenderer(this);
        cube_r12.setRotationPoint(0.0F, -1.0F, -1.0F);
        smathmouth2.addChild(cube_r12);
        setAngle(cube_r12, 0.7418F, 0.1309F, 0.0436F);
        cube_r12.cubeList.add(new ModelBox(cube_r12, 78, 37, -1.0F, -2.0F, 0.0F, 5, 5, 1, 0.0F));

        smallmouth3 = new ModelRenderer(this);
        smallmouth3.setRotationPoint(5.0F, 11.0F, 0.0F);
        head.addChild(smallmouth3);


        cube_r13 = new ModelRenderer(this);
        cube_r13.setRotationPoint(0.0F, 0.0F, 0.5F);
        smallmouth3.addChild(cube_r13);
        setAngle(cube_r13, 0.0F, 0.0F, -0.48F);
        cube_r13.cubeList.add(new ModelBox(cube_r13, 72, 61, -1.0F, 0.0F, -3.0F, 5, 1, 6, 0.0F));

    }

    @Override
    public void render(Entity entity, float f, float f1, float f2,
                       float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.head.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        float ageInTicks = f2;
        // --- bottom flap ---
        this.bottomFlap.rotateAngleZ = 0.2400F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.2400F;
        // --- top flap ---
        this.topFlap.rotateAngleX = -0.0020F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.0020F;
        this.topFlap.rotateAngleY = 0.0192F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.0192F;
        this.topFlap.rotateAngleZ = -0.2484F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.2484F;
        // --- mouth ---
        this.mouth.rotateAngleZ = 0.1091F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.1091F;
        // --- submouth ---
        this.submouth.rotateAngleZ = -0.1309F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.3927F;
        // --- mouth2 ---
        this.mouth2.rotateAngleZ = -0.2400F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.2400F;
        // --- submouth2 ---
        this.submouth2.rotateAngleZ = 0.0218F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.3272F;
        // --- mouth3 ---
        this.mouth3.rotateAngleY = -0.2618F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.2618F;
        // --- submouth3 ---
        this.submouth3.rotateAngleY = 0.0654F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.3272F;
        // --- mouth4 ---
        this.mouth4.rotateAngleY = 0.0654F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.3272F;
        // --- submouth4 ---
        this.submouth4.rotateAngleY = 0.0654F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.3272F;
        // --- smallmouth ---
        this.smallmouth.rotateAngleX = -0.0860F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.0860F;
        this.smallmouth.rotateAngleY = 0.3974F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.3974F;
        this.smallmouth.rotateAngleZ = -0.4906F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.4906F;
        // --- smathmouth2 ---
        this.smathmouth2.rotateAngleX = 0.1141F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.1141F;
        this.smathmouth2.rotateAngleY = -0.3349F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.3349F;
        this.smathmouth2.rotateAngleZ = -0.4099F + MathHelper.sin(ageInTicks * 0.0785F + 1.5708F) * 0.4099F;
        // --- smallmouth3 ---
        this.smallmouth3.rotateAngleZ = 0.4363F + MathHelper.sin(ageInTicks * 0.0785F + -1.5708F) * 0.4363F;
    }

    public void setAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}

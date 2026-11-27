package com.example.examplemod.Rendering.Entity;

// Auto-converted from Blockbench export by bb_to_1710.py
// Target: Minecraft Forge 1.7.10
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelWyrmSegmentMouth extends ModelBase {

    public ModelRenderer head;
    public ModelRenderer cube_r1;
    public ModelRenderer cube_r2;
    public ModelRenderer cube_r3;
    public ModelRenderer cube_r4;
    public ModelRenderer cube_r5;
    public ModelRenderer cube_r6;
    public ModelRenderer cube_r7;
    public ModelRenderer cube_r8;
    public ModelRenderer cube_r9;
    public ModelRenderer cube_r10;
    public ModelRenderer cube_r11;
    public ModelRenderer cube_r12;
    public ModelRenderer cube_r13;
    public ModelRenderer cube_r14;
    public ModelRenderer cube_r15;
    public ModelRenderer cube_r16;
    public ModelRenderer topFlap;
    public ModelRenderer cube_r17;
    public ModelRenderer bottomFlap;
    public ModelRenderer cube_r18;

    public ModelWyrmSegmentMouth() {

        textureWidth = 128;
        textureHeight = 128;

        head = new ModelRenderer(this);
        head.setRotationPoint(3.0F, 8.0F, 0.0F);
        head.cubeList.add(new ModelBox(head, 0, 32, -19.0F, 4.0F, -3.0F, 8, 8, 8, 0.0F));
        head.cubeList.add(new ModelBox(head, 32, 32, 5.0F, 4.0F, -3.0F, 8, 8, 8, 0.0F));
        head.cubeList.add(new ModelBox(head, 0, 0, -11.0F, 0.0F, -7.0F, 16, 16, 16, 0.0F));

        cube_r1 = new ModelRenderer(this);
        cube_r1.setRotationPoint(-3.0F, 12.0F, 9.0F);
        head.addChild(cube_r1);
        setAngle(cube_r1, 0.3491F, 0.0F, 0.0F);
        cube_r1.cubeList.add(new ModelBox(cube_r1, 44, 58, -3.0F, 0.0F, 0.0F, 6, 0, 2, 0.0F));

        cube_r2 = new ModelRenderer(this);
        cube_r2.setRotationPoint(-7.0F, 8.0F, 9.0F);
        head.addChild(cube_r2);
        setAngle(cube_r2, 0.0F, 0.3491F, 0.0F);
        cube_r2.cubeList.add(new ModelBox(cube_r2, 64, 0, 0.0F, -3.0F, 0.0F, 0, 6, 2, 0.0F));

        cube_r3 = new ModelRenderer(this);
        cube_r3.setRotationPoint(1.0F, 8.0F, 9.0F);
        head.addChild(cube_r3);
        setAngle(cube_r3, 0.0F, -0.3491F, 0.0F);
        cube_r3.cubeList.add(new ModelBox(cube_r3, 56, 62, 0.0F, -3.0F, 0.0F, 0, 6, 2, 0.0F));

        cube_r4 = new ModelRenderer(this);
        cube_r4.setRotationPoint(-3.0F, 4.0F, 9.0F);
        head.addChild(cube_r4);
        setAngle(cube_r4, -0.3491F, 0.0F, 0.0F);
        cube_r4.cubeList.add(new ModelBox(cube_r4, 44, 56, -3.0F, 0.0F, 0.0F, 6, 0, 2, 0.0F));

        cube_r5 = new ModelRenderer(this);
        cube_r5.setRotationPoint(-9.0F, 8.0F, -9.0F);
        head.addChild(cube_r5);
        setAngle(cube_r5, 0.0F, -0.3054F, 0.0F);
        cube_r5.cubeList.add(new ModelBox(cube_r5, 48, 62, 0.0F, -5.0F, 0.0F, 0, 10, 2, 0.0F));

        cube_r6 = new ModelRenderer(this);
        cube_r6.setRotationPoint(-7.0F, 8.0F, -9.0F);
        head.addChild(cube_r6);
        setAngle(cube_r6, 0.0F, -0.3491F, 0.0F);
        cube_r6.cubeList.add(new ModelBox(cube_r6, 64, 8, 0.0F, -3.0F, 0.0F, 0, 6, 2, 0.0F));

        cube_r7 = new ModelRenderer(this);
        cube_r7.setRotationPoint(-3.0F, 14.0F, -9.0F);
        head.addChild(cube_r7);
        setAngle(cube_r7, -0.3054F, 0.0F, 0.0F);
        cube_r7.cubeList.add(new ModelBox(cube_r7, 44, 52, -5.0F, 0.0F, 0.0F, 10, 0, 2, 0.0F));

        cube_r8 = new ModelRenderer(this);
        cube_r8.setRotationPoint(-3.0F, 12.0F, -9.0F);
        head.addChild(cube_r8);
        setAngle(cube_r8, -0.3491F, 0.0F, 0.0F);
        cube_r8.cubeList.add(new ModelBox(cube_r8, 44, 60, -3.0F, 0.0F, 0.0F, 6, 0, 2, 0.0F));

        cube_r9 = new ModelRenderer(this);
        cube_r9.setRotationPoint(1.0F, 8.0F, -9.0F);
        head.addChild(cube_r9);
        setAngle(cube_r9, 0.0F, 0.3491F, 0.0F);
        cube_r9.cubeList.add(new ModelBox(cube_r9, 64, 16, 0.0F, -3.0F, 0.0F, 0, 6, 2, 0.0F));

        cube_r10 = new ModelRenderer(this);
        cube_r10.setRotationPoint(3.0F, 8.0F, -9.0F);
        head.addChild(cube_r10);
        setAngle(cube_r10, 0.0F, 0.3054F, 0.0F);
        cube_r10.cubeList.add(new ModelBox(cube_r10, 52, 62, 0.0F, -5.0F, 0.0F, 0, 10, 2, 0.0F));

        cube_r11 = new ModelRenderer(this);
        cube_r11.setRotationPoint(-3.0F, 2.0F, -9.0F);
        head.addChild(cube_r11);
        setAngle(cube_r11, 0.3054F, 0.0F, 0.0F);
        cube_r11.cubeList.add(new ModelBox(cube_r11, 44, 54, -5.0F, 0.0F, 0.0F, 10, 0, 2, 0.0F));

        cube_r12 = new ModelRenderer(this);
        cube_r12.setRotationPoint(-3.0F, 4.0F, -9.0F);
        head.addChild(cube_r12);
        setAngle(cube_r12, 0.3491F, 0.0F, 0.0F);
        cube_r12.cubeList.add(new ModelBox(cube_r12, 60, 56, -3.0F, 0.0F, 0.0F, 6, 0, 2, 0.0F));

        cube_r13 = new ModelRenderer(this);
        cube_r13.setRotationPoint(-9.0F, 8.0F, 9.0F);
        head.addChild(cube_r13);
        setAngle(cube_r13, 0.0F, 0.3054F, 0.0F);
        cube_r13.cubeList.add(new ModelBox(cube_r13, 60, 58, 0.0F, -5.0F, 0.0F, 0, 10, 2, 0.0F));

        cube_r14 = new ModelRenderer(this);
        cube_r14.setRotationPoint(3.0F, 8.0F, 9.0F);
        head.addChild(cube_r14);
        setAngle(cube_r14, 0.0F, -0.3054F, 0.0F);
        cube_r14.cubeList.add(new ModelBox(cube_r14, 44, 62, 0.0F, -5.0F, 0.0F, 0, 10, 2, 0.0F));

        cube_r15 = new ModelRenderer(this);
        cube_r15.setRotationPoint(-3.0F, 14.0F, 9.0F);
        head.addChild(cube_r15);
        setAngle(cube_r15, 0.3054F, 0.0F, 0.0F);
        cube_r15.cubeList.add(new ModelBox(cube_r15, 44, 50, -5.0F, 0.0F, 0.0F, 10, 0, 2, 0.0F));

        cube_r16 = new ModelRenderer(this);
        cube_r16.setRotationPoint(-3.0F, 2.0F, 9.0F);
        head.addChild(cube_r16);
        setAngle(cube_r16, -0.3054F, 0.0F, 0.0F);
        cube_r16.cubeList.add(new ModelBox(cube_r16, 44, 48, -5.0F, 0.0F, 0.0F, 10, 0, 2, 0.0F));

        topFlap = new ModelRenderer(this);
        topFlap.setRotationPoint(0.0F, 0.0F, 1.0F);
        head.addChild(topFlap);


        cube_r17 = new ModelRenderer(this);
        cube_r17.setRotationPoint(-3.0F, 0.0F, -1.0F);
        topFlap.addChild(cube_r17);
        setAngle(cube_r17, 0.0F, 0.0F, -0.9599F);
        cube_r17.cubeList.add(new ModelBox(cube_r17, 0, 48, -1.0F, -7.0F, -3.0F, 3, 11, 8, 0.0F));

        bottomFlap = new ModelRenderer(this);
        bottomFlap.setRotationPoint(1.0F, 16.0F, 1.0F);
        head.addChild(bottomFlap);


        cube_r18 = new ModelRenderer(this);
        cube_r18.setRotationPoint(-4.0F, 0.0F, -1.0F);
        bottomFlap.addChild(cube_r18);
        setAngle(cube_r18, 0.0F, 0.0F, 0.9599F);
        cube_r18.cubeList.add(new ModelBox(cube_r18, 22, 48, -1.0F, -4.0F, -3.0F, 3, 11, 8, 0.0F));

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
    }

    public void setAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}

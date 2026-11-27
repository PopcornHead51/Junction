package com.example.examplemod.Rendering.Entity;

// Auto-converted from Blockbench export by bb_to_1710.py
// Target: Minecraft Forge 1.7.10
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelWyrmSegmentEye extends ModelBase {

    public ModelRenderer head;
    public ModelRenderer topFlap;
    public ModelRenderer cube_r1;
    public ModelRenderer bottomFlap;
    public ModelRenderer cube_r2;

    public ModelWyrmSegmentEye() {

        textureWidth = 128;
        textureHeight = 128;

        head = new ModelRenderer(this);
        head.setRotationPoint(3.0F, 8.0F, 0.0F);
        head.cubeList.add(new ModelBox(head, 44, 48, -7.0F, 4.0F, 9.0F, 8, 8, 2, 0.0F));
        head.cubeList.add(new ModelBox(head, 44, 58, -7.0F, 4.0F, -9.0F, 8, 8, 2, 0.0F));
        head.cubeList.add(new ModelBox(head, 32, 32, -19.0F, 4.0F, -3.0F, 8, 8, 8, 0.0F));
        head.cubeList.add(new ModelBox(head, 0, 32, 5.0F, 4.0F, -3.0F, 8, 8, 8, 0.0F));
        head.cubeList.add(new ModelBox(head, 0, 0, -11.0F, 0.0F, -7.0F, 16, 16, 16, 0.0F));

        topFlap = new ModelRenderer(this);
        topFlap.setRotationPoint(0.0F, 0.0F, 1.0F);
        head.addChild(topFlap);


        cube_r1 = new ModelRenderer(this);
        cube_r1.setRotationPoint(-3.0F, 0.0F, -1.0F);
        topFlap.addChild(cube_r1);
        setAngle(cube_r1, 0.0F, 0.0F, -0.9599F);
        cube_r1.cubeList.add(new ModelBox(cube_r1, 0, 48, -1.0F, -7.0F, -3.0F, 3, 11, 8, 0.0F));

        bottomFlap = new ModelRenderer(this);
        bottomFlap.setRotationPoint(1.0F, 16.0F, 1.0F);
        head.addChild(bottomFlap);


        cube_r2 = new ModelRenderer(this);
        cube_r2.setRotationPoint(-4.0F, 0.0F, -1.0F);
        bottomFlap.addChild(cube_r2);
        setAngle(cube_r2, 0.0F, 0.0F, 0.9599F);
        cube_r2.cubeList.add(new ModelBox(cube_r2, 22, 48, -1.0F, -4.0F, -3.0F, 3, 11, 8, 0.0F));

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

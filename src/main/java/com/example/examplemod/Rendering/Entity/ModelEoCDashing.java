package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.IEntityDashing;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelEoCDashing extends ModelBase {
    final ModelRenderer head;
    private final ModelRenderer eyeback;
    private final ModelRenderer LowerMouth;
    private final ModelRenderer eyetop_r1;
    private final ModelRenderer TeethBottom;
    private final ModelRenderer cube_r1;
    private final ModelRenderer tail4;
    private final ModelRenderer tail3;
    private final ModelRenderer tail2;
    private final ModelRenderer tail1;
    private final ModelRenderer UpperMouth;
    private final ModelRenderer cube_r2;

    public ModelEoCDashing() {
        textureWidth = 64;
        textureHeight = 64;

        head = new ModelRenderer(this);
        head.setRotationPoint(0.0F, 20.0F, 3.0F);

        eyeback = new ModelRenderer(this);
        eyeback.setRotationPoint(-2.0F, -2.0F, 1.0F);
        head.addChild(eyeback);

        LowerMouth = new ModelRenderer(this);
        LowerMouth.setRotationPoint(0.0F, 0.0F, 1.0F);
        head.addChild(LowerMouth);
        setRotation(LowerMouth, 0.1193F, 0.0F, 0.0F);

        eyetop_r1 = new ModelRenderer(this);
        eyetop_r1.setRotationPoint(0.0F, 0.0F, -1.0F);
        LowerMouth.addChild(eyetop_r1);
        setRotation(eyetop_r1, 0.3491F, 0.0F, 0.0F);
        eyetop_r1.cubeList.add(new ModelBox(eyetop_r1, 18, 20, -2.0F, 3.0F, -5.0F, 4, 1, 5, 0.0F));
        eyetop_r1.cubeList.add(new ModelBox(eyetop_r1, 38, 31, -4.0F, 0.0F, -5.0F, 1, 2, 5, 0.0F));
        eyetop_r1.cubeList.add(new ModelBox(eyetop_r1, 38, 31, 3.0F, 0.0F, -5.0F, 1, 2, 5, 0.0F));
        eyetop_r1.cubeList.add(new ModelBox(eyetop_r1, 0, 10, -3.0F, 0.0F, -6.0F, 6, 3, 7, 0.0F));

        TeethBottom = new ModelRenderer(this);
        TeethBottom.setRotationPoint(0.0F, 4.0F, -4.0F);
        LowerMouth.addChild(TeethBottom);

        cube_r1 = new ModelRenderer(this);
        cube_r1.setRotationPoint(0.0F, -4.0F, 3.0F);
        TeethBottom.addChild(cube_r1);
        setRotation(cube_r1, 0.3491F, 0.0F, 0.0F);
        cube_r1.cubeList.add(new ModelBox(cube_r1, 0, 35, -3.0F, -2.0F, -6.0F, 0, 2, 6, 0.0F));
        cube_r1.cubeList.add(new ModelBox(cube_r1, 26, 34, 3.0F, -2.0F, -6.0F, 0, 2, 6, 0.0F));
        cube_r1.cubeList.add(new ModelBox(cube_r1, 40, 0, -3.0F, -2.0F, -6.0F, 6, 2, 0, 0.0F));

        tail4 = new ModelRenderer(this);
        tail4.setRotationPoint(-2.0F, 1.0F, 1.0F);
        head.addChild(tail4);
        tail4.cubeList.add(new ModelBox(tail4, 14, 34, 0.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        tail3 = new ModelRenderer(this);
        tail3.setRotationPoint(-2.0F, -3.0F, 1.0F);
        head.addChild(tail3);
        tail3.cubeList.add(new ModelBox(tail3, 26, 26, 0.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        tail2 = new ModelRenderer(this);
        tail2.setRotationPoint(2.0F, 1.0F, 1.0F);
        head.addChild(tail2);
        tail2.cubeList.add(new ModelBox(tail2, 14, 26, 0.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        tail1 = new ModelRenderer(this);
        tail1.setRotationPoint(3.0F, -3.0F, 1.0F);
        head.addChild(tail1);
        tail1.cubeList.add(new ModelBox(tail1, 26, 9, -1.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        UpperMouth = new ModelRenderer(this);
        UpperMouth.setRotationPoint(0.0F, -1.0F, 1.0F);
        head.addChild(UpperMouth);
        setRotation(UpperMouth, -0.0641F, 0.0F, 0.0F);

        cube_r2 = new ModelRenderer(this);
        cube_r2.setRotationPoint(0.0F, 0.0F, 0.0F);
        UpperMouth.addChild(cube_r2);
        setRotation(cube_r2, -0.1745F, 0.0F, 0.0F);
        cube_r2.cubeList.add(new ModelBox(cube_r2, 26, 0, -3.0F, 1.0F, -7.0F, 0, 2, 7, 0.0F));
        cube_r2.cubeList.add(new ModelBox(cube_r2, 0, 26, 3.0F, 1.0F, -7.0F, 0, 2, 7, 0.0F));
        cube_r2.cubeList.add(new ModelBox(cube_r2, 38, 9, 3.0F, -1.0F, -6.0F, 1, 2, 5, 0.0F));
        cube_r2.cubeList.add(new ModelBox(cube_r2, 36, 17, -4.0F, -1.0F, -6.0F, 1, 2, 5, 0.0F));
        cube_r2.cubeList.add(new ModelBox(cube_r2, 40, 2, -3.0F, 1.0F, -7.0F, 6, 2, 0, 0.0F));
        cube_r2.cubeList.add(new ModelBox(cube_r2, 0, 20, -2.0F, -3.0F, -6.0F, 4, 1, 5, 0.0F));
        cube_r2.cubeList.add(new ModelBox(cube_r2, 0, 0, -3.0F, -2.0F, -7.0F, 6, 3, 7, 0.0F));
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        // Update animation rotations before rendering.
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        head.render(f5);
    }

    /**
     * Updates the model's rotation angles.
     * If the entity is dashing, the dash pose is applied immediately.
     * Otherwise, a looping idle animation is applied.
     */
    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        // Check if entity is dashing.
        if (true) {
            IEntityDashing dashEntity = (IEntityDashing) entity;
            float fixedYaw = dashEntity.getFixedEyeYaw();
            float fixedPitch = dashEntity.getFixedEyePitch();
            if (fixedYaw != -999F && fixedPitch != -999F) {
                float fixedPitchRad = fixedPitch * 0.017453292F;
                UpperMouth.rotateAngleX = fixedPitchRad - 0.5236F; // fixed pitch minus 30°
                LowerMouth.rotateAngleX = fixedPitchRad + 0.5236F; // fixed pitch plus 30°
            } else {
                // Fallback dash pose.
//                UpperMouth.rotateAngleX = -0.5236F;
//                LowerMouth.rotateAngleX = 0.5236F;
            }
            // Early return to prevent idle animation from overriding the dash pose.
            return;
        }

        // Idle animation: cycle over 40 ticks (approx. 2 seconds).
        float cycle = (f2 % 40) / 40.0F;
        float angle = (float) (Math.sin(cycle * 2 * Math.PI) * 0.1745F);
        UpperMouth.rotateAngleX = angle;
        LowerMouth.rotateAngleX = -angle;
    }

    /**
     * Helper method to set rotation angles for model parts.
     */
    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }
}

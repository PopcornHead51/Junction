package com.example.examplemod.Rendering.Entity;// Made with Blockbench 4.12.3
// Exported for Minecraft version 1.7 - 1.12
// Paste this class into your mod and generate all required imports


import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

// Made with Blockbench 4.12.3
// Exported for Minecraft version 1.7 - 1.12
// Paste this class into your mod and generate all required imports


public class ModelDemonEye extends ModelBase {
    final ModelRenderer head;
    private final ModelRenderer eyeback;
    private final ModelRenderer tail2;
    private final ModelRenderer tail4;
    private final ModelRenderer tail1;
    private final ModelRenderer tail3;
    private final ModelRenderer eyeleft;
    private final ModelRenderer eyerigth;
    private final ModelRenderer eyefront;
    private final ModelRenderer eyebottom;
    private final ModelRenderer eye;
    private final ModelRenderer eyetop;

    public ModelDemonEye() {
        textureWidth = 64;
        textureHeight = 32;

        head = new ModelRenderer(this);
        head.setRotationPoint(0.0F, 20.0F, 1.0F);


        eyeback = new ModelRenderer(this);
        eyeback.setRotationPoint(-2.0F, -2.0F, 3.0F);
        head.addChild(eyeback);
        eyeback.cubeList.add(new ModelBox(eyeback, 0, 18, 0.0F, 0.0F, 0.0F, 4, 4, 1, 0.0F));

        tail2 = new ModelRenderer(this);
        tail2.setRotationPoint(2.0F, 1.0F, 3.0F);
        head.addChild(tail2);
        tail2.cubeList.add(new ModelBox(tail2, 0, 22, 0.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        tail4 = new ModelRenderer(this);
        tail4.setRotationPoint(-2.0F, 1.0F, 3.0F);
        head.addChild(tail4);
        tail4.cubeList.add(new ModelBox(tail4, 0, 22, 0.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        tail1 = new ModelRenderer(this);
        tail1.setRotationPoint(5.0F, -4.0F, 0.0F);
        tail4.addChild(tail1);
        tail1.cubeList.add(new ModelBox(tail1, 0, 24, -1.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        tail3 = new ModelRenderer(this);
        tail3.setRotationPoint(-2.0F, -3.0F, 3.0F);
        head.addChild(tail3);
        tail3.cubeList.add(new ModelBox(tail3, 0, 24, 0.0F, 0.0F, 0.0F, 0, 2, 6, 0.0F));

        eyeleft = new ModelRenderer(this);
        eyeleft.setRotationPoint(3.0F, 0.0F, -1.0F);
        head.addChild(eyeleft);
        eyeleft.cubeList.add(new ModelBox(eyeleft, 10, 13, 0.0F, -2.0F, -2.0F, 1, 4, 5, 0.0F));

        eyerigth = new ModelRenderer(this);
        eyerigth.setRotationPoint(-3.0F, 0.0F, -1.0F);
        head.addChild(eyerigth);
        eyerigth.cubeList.add(new ModelBox(eyerigth, 10, 13, -1.0F, -2.0F, -2.0F, 1, 4, 5, 0.0F));

        eyefront = new ModelRenderer(this);
        eyefront.setRotationPoint(0.0F, 0.0F, -4.0F);
        head.addChild(eyefront);
        eyefront.cubeList.add(new ModelBox(eyefront, 0, 13, -2.0F, -2.0F, -1.0F, 4, 4, 1, 0.0F));

        eyebottom = new ModelRenderer(this);
        eyebottom.setRotationPoint(-2.0F, 3.0F, -3.0F);
        head.addChild(eyebottom);
        eyebottom.cubeList.add(new ModelBox(eyebottom, 26, 0, 0.0F, 0.0F, 0.0F, 4, 1, 5, 0.0F));

        eye = new ModelRenderer(this);
        eye.setRotationPoint(-1.0F, -1.0F, -2.0F);
        head.addChild(eye);
        eye.cubeList.add(new ModelBox(eye, 0, 0, -2.0F, -2.0F, -2.0F, 6, 6, 7, 0.0F));

        eyetop = new ModelRenderer(this);
        eyetop.setRotationPoint(-1.0F, -4.0F, -3.0F);
        head.addChild(eyetop);
        eyetop.cubeList.add(new ModelBox(eyetop, 26, 0, -1.0F, 0.0F, 0.0F, 4, 1, 5, 0.0F));
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        head.render(f5);
    }

    public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}
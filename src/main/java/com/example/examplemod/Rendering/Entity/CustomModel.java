//package com.example.examplemod.Rendering.Entity;// Made with Blockbench 4.12.6
//// Exported for Minecraft version 1.7 - 1.12
//// Paste this class into your mod and generate all required imports
//
//
//import net.minecraft.client.model.ModelBase;
//import net.minecraft.client.model.ModelBox;
//import net.minecraft.client.model.ModelRenderer;
//import net.minecraft.entity.Entity;
//
//public class CustomModel extends ModelBase {
//	private final ModelRenderer bone;
//	private final ModelRenderer bone2;
//
//	public CustomModel() {
//		textureWidth = 16;
//		textureHeight = 16;
//
//		bone = new ModelRenderer(this);
//		bone.setRotationPoint(0.0F, 24.0F, 0.0F);
//		setRotationAngles(bone, 0.3021F, 0.026F, 0.4371F);
//		bone.cubeList.add(new ModelBox(bone, -4, -2, -3.0F, -4.0F, -1.0F, 4, 4, 4, 0.0F, false));
//
//		bone2 = new ModelRenderer(this);
//		bone2.setRotationPoint(0.0F, -5.0F, 0.0F);
//		bone.addChild(bone2);
//		setRotationAngles(bone2, 0.2599F, 0.0F, 0.4331F);
//		bone2.cubeList.add(new ModelBox(bone2, 0, 0, -1.0F, -4.0F, -1.0F, 2, 5, 2, 0.0F, false));
//	}
//
//	@Override
//	public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
//		bone.render(f5);
//	}
//
//	@Override
//	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
//		super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
//
//		// Convert Minecraft's ticks to animation time (20 ticks = 1 sec)
//		float time = (ageInTicks / 20.0F);
//
//		// Get interpolated rotation angles
//		float[] boneRot = CustomModelAnimation.getInterpolatedBoneRotation(time, 0.0F);
//		float[] bone2Rot = CustomModelAnimation.getInterpolatedBone2Rotation(time, 0.0F);
//
//		// Apply to model parts
//		this.bone.rotateAngleX = (float) Math.toRadians(boneRot[0]);
//		this.bone.rotateAngleY = (float) Math.toRadians(boneRot[1]);
//		this.bone.rotateAngleZ = (float) Math.toRadians(boneRot[2]);
//
//		this.bone2.rotateAngleX = (float) Math.toRadians(bone2Rot[0]);
//		this.bone2.rotateAngleY = (float) Math.toRadians(bone2Rot[1]);
//		this.bone2.rotateAngleZ = (float) Math.toRadians(bone2Rot[2]);
//	}
//
//}
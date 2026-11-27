package com.example.examplemod.Rendering.Entity;// Made with Blockbench 3.7.4
// Exported for Minecraft version 1.15
// Paste this class into your mod and generate all required imports


import com.example.examplemod.entities.EntityGorilla;

import com.example.examplemod.entities.EntityTrollager;
import com.google.common.collect.ImmutableList;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;



public class ModelGorilla extends ModelBase  {
	public final ModelRenderer  root;
	public final ModelRenderer  body;
	public final ModelRenderer  bodyfront;
	public final ModelRenderer  head;
	public final ModelRenderer  head_r1;
	public final ModelRenderer  forehead;
	public final ModelRenderer  forehead_r1;
	public final ModelRenderer  mouth;
	public final ModelRenderer  armL;
	public final ModelRenderer  armR;
	public final ModelRenderer  legL;
	public final ModelRenderer  legR;

	public ModelGorilla() {
		textureWidth = 64;
		textureHeight = 64;

		root = new ModelRenderer (this);
		root.setRotationPoint(0.0F, 24.0F, 0.0F);
		

		body = new ModelRenderer (this);
		body.setRotationPoint(0.0F, -10.0F, 0.0F);
		root.addChild(body);
		body.setTextureOffset(0, 17).addBox(-4.0F, -5.0F, 0.0F, 8, 7, 8);

		bodyfront = new ModelRenderer (this);
		bodyfront.setRotationPoint(0.0F, -2.0F, 0.0F);
		body.addChild(bodyfront);
		bodyfront.setTextureOffset(0, 0).addBox(-5.0F, -4.0F, -8.0F, 10, 8, 8);

		head = new ModelRenderer (this);
		head.setRotationPoint(0.0F, -3.6667F, -7.6667F);
		bodyfront.addChild(head);
		

		head_r1 = new ModelRenderer (this);
		head_r1.setRotationPoint(0.0F, -0.3333F, -1.3333F);
		head.addChild(head_r1);
		setRotationAngle(head_r1, 0.0F, 0.0436F, 0.0F);
		head_r1.setTextureOffset(27, 27).addBox(-3.0F, -4.0F, -2.0F, 6, 6, 6);

		forehead = new ModelRenderer (this);
		forehead.setRotationPoint(0.0F, -3.3333F, 0.6667F);
		head.addChild(forehead);
		

		forehead_r1 = new ModelRenderer (this);
		forehead_r1.setRotationPoint(0.0F, 1.182F, 0.4021F);
		forehead.addChild(forehead_r1);
		setRotationAngle(forehead_r1, 0.3142F, 0.0F, 0.0F);
		forehead_r1.setTextureOffset(31, 11).addBox(-2.0F, -3.0F, -3.0F, 4, 6, 6);

		mouth = new ModelRenderer (this);
		mouth.setRotationPoint(0.0F, 0.6667F, -3.3333F);
		head.addChild(mouth);
		mouth.setTextureOffset(37, 0).addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4);

		armL = new ModelRenderer (this);
		armL.setRotationPoint(5.0F, -1.5F, -7.0F);
		bodyfront.addChild(armL);
		armL.setTextureOffset(0, 33).addBox(-2.0F, -1.5F, -2.0F, 4, 15, 4);

		armR = new ModelRenderer (this);
		armR.setRotationPoint(-5.0F, -1.5F, -7.0F);
		bodyfront.addChild(armR);
		armR.setTextureOffset(0, 33).addBox(-2.0F, -1.5F, -2.0F, 4, 15, 4);

		legL = new ModelRenderer (this);
		legL.setRotationPoint(2.0F, 2.0F, 6.0F);
		body.addChild(legL);
		legL.setTextureOffset(17, 40).addBox(-1.0F, 0.0F, -2.0F, 3, 8, 4);

		legR = new ModelRenderer (this);
		legR.setRotationPoint(-2.0F, 2.0F, 6.0F);
		body.addChild(legR);
		legR.setTextureOffset(17, 40).addBox(-2.0F, 0.0F, -2.0F, 3, 8, 4);

	}



	public void render(final Entity entity, final float f, final float f1, final float f2, final float f3, final float f4, final float f5) {
		EntityGorilla zephyroo = ((EntityGorilla) entity);
		if(zephyroo.isChild()) {

			GL11.glScalef(1.0F / 2.0F, 1.0F / 2.0F, 1.0F / 2.0F);
			GL11.glTranslatef(0.0F, 24.0F * f5, 0.0F);

		}
		super.render(entity, f, f1, f2, f3, f4, f5);
		this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
		this.root.render(f5);
	}


	public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
		super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);

		EntityGorilla gorilla = (EntityGorilla) entity;

		float speed = 1f;

		head.rotateAngleX = f4 / (180F / (float)Math.PI);
		head.rotateAngleY = f3 / (180F / (float)Math.PI);

		legR.rotateAngleX = MathHelper.cos(f * 0.6662F + (float)Math.PI) * 0.8F * f1;
		legL.rotateAngleX = -MathHelper.cos(f * 0.6662F + (float)Math.PI) * 0.8F * f1;

		armL.rotateAngleX = MathHelper.cos(f * 0.6662F + (float)Math.PI) * 0.8F * f1;
		armR.rotateAngleX = -MathHelper.cos(f * 0.6662F + (float)Math.PI) * 0.8F * f1;
		armL.rotateAngleZ = 0.0f;
		armR.rotateAngleZ = 0.0f;
		body.rotateAngleX = 0.F;
		body.offsetY = 0F;
		armL.offsetY = 0F;
		armR.offsetY = 0F;
		head.offsetY = 0F;
		head.offsetZ = 0F;
	}


	public void setRotationAngle(ModelRenderer  ModelRenderer , float x, float y, float z) {
		ModelRenderer .rotateAngleX = x;
		ModelRenderer .rotateAngleY = y;
		ModelRenderer .rotateAngleZ = z;
	}


	public Iterable<ModelRenderer> getParts() {
		return ImmutableList.of(root);
	}

	public Iterable<ModelRenderer > getAllParts() {
		return ImmutableList.of(root, body, bodyfront, head, head_r1, forehead, forehead_r1, mouth, armL, armR, legR, legL);
	}

}
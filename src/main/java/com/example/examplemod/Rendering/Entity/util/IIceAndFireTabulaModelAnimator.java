package com.example.examplemod.Rendering.Entity.util;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;


/**
 * Code directly taken from 1.16 IaF, I own no rights over it.
 * 
 * @author gegy1000
 * @since 1.0.0
 */
@SideOnly(Side.CLIENT)
public interface IIceAndFireTabulaModelAnimator<T extends Entity> {
    void init(IceAndFireTabulaModel<T> model);
    void setRotationAngles(IceAndFireTabulaModel<T> model, T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float rotationYaw, float rotationPitch, float scale);
}
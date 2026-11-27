package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityFireDragonEgg;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;

/**
 * Faithful 1.7.10 port of I&F ModelDragonEgg.
 *
 * Geometry (from I&F source, unchanged):
 *   textureWidth = 64, textureHeight = 32
 *   Egg1 @ (0,12): rotation point (0, 19.6, 0), box (-3,-2.8,-3, 6,6,6)
 *   Egg3 @ (0,0):  rotation point (0, 0, 0),    box (-2.5,-4.6,-2.5, 5,5,5) — child of Egg1
 *   Egg2 @ (22,2): rotation point (0, 0, 0),    box (-2.5,-0.6,-2.5, 5,5,5) — child of Egg1
 *   Egg4 @ (28,16): rotation point (0,-0.9, 0), box (-2,-4.8,-2, 4,4,4)    — child of Egg3
 *
 * Animation: wobbles when sitting in fire (fire dragon egg).
 */
public class ModelDragonEgg extends AdvancedModelBase {

    public AdvancedModelRenderer Egg1;
    public AdvancedModelRenderer Egg2;
    public AdvancedModelRenderer Egg3;
    public AdvancedModelRenderer Egg4;

    public ModelDragonEgg() {
        textureWidth  = 64;
        textureHeight = 32;

        Egg3 = new AdvancedModelRenderer(this, 0, 0);
        Egg3.setRotationPoint(0F, 0F, 0F);
        Egg3.addBox(-2.5F, -4.6F, -2.5F, 5, 5, 5, 0F);

        Egg2 = new AdvancedModelRenderer(this, 22, 2);
        Egg2.setRotationPoint(0F, 0F, 0F);
        Egg2.addBox(-2.5F, -0.6F, -2.5F, 5, 5, 5, 0F);

        Egg1 = new AdvancedModelRenderer(this, 0, 12);
        Egg1.setRotationPoint(0F, 19.6F, 0F);
        Egg1.addBox(-3F, -2.8F, -3F, 6, 6, 6, 0F);

        Egg4 = new AdvancedModelRenderer(this, 28, 16);
        Egg4.setRotationPoint(0F, -0.9F, 0F);
        Egg4.addBox(-2F, -4.8F, -2F, 4, 4, 4, 0F);

        Egg1.addChild(Egg3);
        Egg1.addChild(Egg2);
        Egg3.addChild(Egg4);

        updateDefaultPose();
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
        setRotationAngles(f, f1, f2, f3, f4, scale, entity);
        // Only render root boxes (children are rendered recursively by parent)
        Egg1.render(scale);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float scale, Entity entity) {
        resetToDefaultPose();
        super.setRotationAngles(f, f1, f2, f3, f4, scale, entity);

        if (entity instanceof EntityFireDragonEgg) {
            EntityFireDragonEgg egg = (EntityFireDragonEgg) entity;
            // Wobble when sitting in fire (hatch condition active) — mirrors I&F FIRE type wobble
            boolean inFire = egg.worldObj.getBlock(
                    net.minecraft.util.MathHelper.floor_double(egg.posX),
                    net.minecraft.util.MathHelper.floor_double(egg.posY),
                    net.minecraft.util.MathHelper.floor_double(egg.posZ)) == Blocks.fire;
            if (inFire) {
                this.walk(Egg1,  0.3F, 0.3F, true,  1, 0, f2, 1);
                this.flap(Egg1,  0.3F, 0.3F, false, 0, 0, f2, 1);
            }
        }
    }
}

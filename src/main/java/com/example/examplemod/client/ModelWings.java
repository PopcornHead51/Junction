package com.example.examplemod.client;

import com.gildedgames.the_aether.client.models.attachments.ModelAetherWings;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;

/**
 * Wraps ModelAetherWings inside a ModelBiped.
 *
 * The problem with using ModelAetherWings directly is that it has no biped
 * bones, so it cannot inherit the player's body pose (elytra angle, swim
 * rotation, sneak, etc.).
 *
 * By extending ModelBiped and delegating render() to the Aether model,
 * ModelBiped.setRotationAngles() positions bipedBody for the current pose
 * first, then we apply that transform as a GL matrix before letting
 * ModelAetherWings draw its own geometry.  The wings therefore rotate and
 * pose correctly in every player state without us touching any GL rotation
 * code manually.
 *
 * sinage is forwarded to the inner Aether model each frame to drive the
 * flap animation.
 */
@SideOnly(Side.CLIENT)
public class ModelWings extends ModelBiped {

    private final ModelAetherWings innerModel = new ModelAetherWings();

    /** Flap animation driver. Updated each frame by BaubleRenderHandler. */
    public float sinage = 1.0F;

    public ModelWings() {
        super(0.0F);

        // Hide all standard biped geometry -- we only want the Aether wings visible.
        bipedHead.showModel     = false;
        bipedHeadwear.showModel = false;
        bipedBody.showModel     = false;
        bipedRightArm.showModel = false;
        bipedLeftArm.showModel  = false;
        bipedRightLeg.showModel = false;
        bipedLeftLeg.showModel  = false;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount,
                                  float ageInTicks, float netHeadYaw,
                                  float headPitch, float scaleFactor, Entity entity) {
        // This positions bipedBody for the current player pose (sneak, elytra, swim, etc.).
        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scaleFactor, entity);

        // Forward the flap state to the Aether model.
        innerModel.sinage = this.sinage;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount,
                       float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        // bipedBody.postRender() pushes the rotation and translation that
        // ModelBiped computed for the torso into the GL matrix stack.
        // This is exactly what RenderPlayer does before rendering the cape and
        // helmet items, so it correctly enters torso-relative space.
        // The Aether wing geometry then renders inside that space and inherits
        // the full body pose.
        bipedBody.postRender(scale);
        innerModel.render(entity, limbSwing, limbSwingAmount,
                ageInTicks, netHeadYaw, headPitch, scale);
    }
}
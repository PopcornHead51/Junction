package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.IEntityDashing;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class MergedModel extends ModelBase {
    // Hold instances of both models.
    public final ModelEoC modelEoC;
    public final ModelDemonEye modelDemonEye;
    public final ModelEoCDashing modelEocDash;

    public MergedModel() {
        // Use texture dimensions that cover both models.
        // ModelEoC uses 64x64 and ModelDemonEye uses 64x32.
        this.textureWidth = 64;
        this.textureHeight = 64;
        // Initialize both model instances.
        modelEoC = new ModelEoC();
        modelDemonEye = new ModelDemonEye();
        modelEocDash = new ModelEoCDashing();
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scaleFactor) {
        // Update the rotation angles for the active model.
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);

        if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entity;
            float maxHealth = living.getMaxHealth();
            float currentHealth = living.getHealth();
            // If health is below half, use ModelEoC; otherwise, use ModelDemonEye.
            if (currentHealth < maxHealth / 2) {
//                if (((IEntityDashing) entity).isDashing() == true){
//                    modelEocDash.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
//                }
                modelEoC.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
            } else {
                modelDemonEye.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
            }
        } else {
            // For non-living entities, default to DemonEye.
            modelDemonEye.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
        }
    }

    /**
     * Overrides setRotationAngles so that both sub-models update their animations
     * and then have their head parts set to face the player.
     * We use the entity’s own rotationYawHead and rotationPitch (adjusted by an offset)
     * so that the head aims at the player's eyes.
     */
    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        // Let each sub-model update its default animations.
        modelEoC.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
        modelDemonEye.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);

        // For living entities, override the head rotation.
        if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entity;
            // Use the entity's rotationYawHead (degrees) and rotationPitch (degrees).
            // Note: In 1.7.10, there is no separate rotationPitchHead, so we use rotationPitch.
            float yawDegrees = living.rotationYawHead;
            float pitchDegrees = living.rotationPitch;
            // Adjust pitch so the model looks at the player's eyes.
            // If the model appears to be looking at the feet, add an upward offset.
            float pitchOffset = 20.0F; // Adjust this offset (in degrees) as needed.
            float adjustedPitch = pitchDegrees + pitchOffset;

            // Convert to radians.
            float yawRadians = netHeadYaw * 0.017453292F;
            float pitchRadians = headPitch * 0.017453292F;

            pitchRadians -= 0.2F;

            if (entity instanceof IEntityDashing && ((IEntityDashing) entity).isDashing()) {
                IEntityDashing dashingEntity = (IEntityDashing) entity;
                // If no fixed rotations have been stored (using -999F as a flag), store the current head rotation.
                if (dashingEntity.getFixedEyeYaw() == -999F && dashingEntity.getFixedEyePitch() == -999F) {
                    dashingEntity.setFixedEyeRotation(living.rotationYawHead, living.rotationPitch);
                }
                yawDegrees = dashingEntity.getFixedEyeYaw();
                pitchDegrees = dashingEntity.getFixedEyePitch();
            } else {
                // Override the head rotation on ModelEoC.
                // Here we assume that UpperMouth is the head of ModelEoC.
                modelEoC.head.rotateAngleY = yawRadians;
                modelEoC.head.rotateAngleX = pitchRadians;
                // Optionally, if you want LowerMouth (the jaw) to also follow, set it similarly:
                // (Uncomment the following if desired)
                // modelEoC.LowerMouth.rotateAngleY = yawRadians;
                // modelEoC.LowerMouth.rotateAngleX = pitchRadians;

                // Also override the head rotation on ModelDemonEye.
                // Replace 'head' with the correct field if necessary.
                if (modelDemonEye.head != null) {
                    modelDemonEye.head.rotateAngleY = yawRadians;
                    modelDemonEye.head.rotateAngleX = pitchRadians;
                }
            }
        }
    }
}

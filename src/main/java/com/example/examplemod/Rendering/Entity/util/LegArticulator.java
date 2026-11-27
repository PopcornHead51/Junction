package com.example.examplemod.Rendering.Entity.util;

import com.example.examplemod.entities.EntityDragonBase;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;

/*
 * Port of I&F LegArticulator (originally from JurassiCraft by paul101, used with permission).
 *
 * One 1.7.10 change: MathHelper.clamp -> MathHelper.clamp_float (method renamed in 1.8+).
 * Everything else is identical to the original.
 */
public final class LegArticulator {

    public static void articulateQuadruped(
            EntityDragonBase entity, LegSolverQuadruped legs,
            AdvancedModelRenderer body,      AdvancedModelRenderer lowerBody, AdvancedModelRenderer neck,
            AdvancedModelRenderer backLeftThigh,  AdvancedModelRenderer backLeftCalf,  AdvancedModelRenderer[] backLeftFoot,
            AdvancedModelRenderer backRightThigh, AdvancedModelRenderer backRightCalf, AdvancedModelRenderer[] backRightFoot,
            AdvancedModelRenderer frontLeftThigh,  AdvancedModelRenderer frontLeftCalf,  AdvancedModelRenderer[] frontLeftFoot,
            AdvancedModelRenderer frontRightThigh, AdvancedModelRenderer frontRightCalf, AdvancedModelRenderer[] frontRightFoot,
            float rotBackThigh,  float rotBackCalf,  float rotBackFoot,
            float rotFrontThigh, float rotFrontCalf, float rotFrontFoot,
            float delta) {

        final float heightBackLeft   = legs.backLeft.getHeight(delta);
        final float heightBackRight  = legs.backRight.getHeight(delta);
        final float heightFrontLeft  = legs.frontLeft.getHeight(delta);
        final float heightFrontRight = legs.frontRight.getHeight(delta);

        if (heightBackLeft > 0 || heightBackRight > 0
                || heightFrontLeft > 0 || heightFrontRight > 0) {

            final float sc = getScale(entity);
            final float backAvg  = avg(heightBackLeft,  heightBackRight);
            final float frontAvg = avg(heightFrontLeft, heightFrontRight);

            final float bodyLength = Math.abs(
                    avg(legs.backLeft.forward,  legs.backRight.forward)
                    - avg(legs.frontLeft.forward, legs.frontRight.forward));

            // atan2 in 1.7.10 uses double — cast is fine
            final float tilt = (float)(Math.atan2(bodyLength * sc, backAvg - frontAvg)
                    - Math.PI / 2);

            body.rotationPointY     += 16 / sc * backAvg;
            body.rotateAngleX       += tilt;
            lowerBody.rotateAngleX  -= tilt;
            backLeftThigh.rotationPointY  += 16 / sc * tilt;
            backRightThigh.rotationPointY += 16 / sc * tilt;
            frontLeftThigh.rotateAngleX   -= tilt;
            frontRightThigh.rotateAngleX  -= tilt;
            neck.rotateAngleX -= tilt;

            articulateLegPair(sc,
                    heightBackLeft, heightBackRight, backAvg, -backAvg,
                    backLeftThigh,  backLeftCalf,  backLeftFoot,
                    backRightThigh, backRightCalf, backRightFoot,
                    rotBackThigh, rotBackCalf, rotBackFoot);

            articulateLegPair(sc,
                    heightFrontLeft, heightFrontRight, frontAvg, -frontAvg,
                    frontLeftThigh,  frontLeftCalf,  frontLeftFoot,
                    frontRightThigh, frontRightCalf, frontRightFoot,
                    rotFrontThigh, rotFrontCalf, rotFrontFoot);
        }
    }

    private static void articulateLegPair(
            float sc, float heightLeft, float heightRight, float avg, float offsetY,
            AdvancedModelRenderer leftThigh,  AdvancedModelRenderer leftCalf,  AdvancedModelRenderer[] leftFoot,
            AdvancedModelRenderer rightThigh, AdvancedModelRenderer rightCalf, AdvancedModelRenderer[] rightFoot,
            float rotThigh, float rotCalf, float rotFoot) {

        final float difLeft  = Math.max(0, heightRight - heightLeft);
        final float difRight = Math.max(0, heightLeft  - heightRight);

        leftThigh.rotationPointY  += 16 / sc * (Math.max(heightLeft,  avg) + offsetY);
        rightThigh.rotationPointY += 16 / sc * (Math.max(heightRight, avg) + offsetY);

        leftThigh.rotateAngleX  -= rotThigh * difLeft;
        leftCalf.rotateAngleX   += rotCalf  * difLeft;
        rightThigh.rotateAngleX -= rotThigh * difRight;
        rightCalf.rotateAngleX  += rotCalf  * difRight;

        for (AdvancedModelRenderer part : rightFoot) {
            part.rotateAngleX -= rotFoot * Math.min(0, heightRight - heightLeft);
        }
        for (AdvancedModelRenderer part : leftFoot) {
            part.rotateAngleX -= rotFoot * Math.min(0, heightLeft - heightRight);
        }
    }

    private static float avg(float a, float b) {
        return (a + b) / 2;
    }

    private static float getScale(EntityDragonBase entity) {
        return entity.getRenderSize() * 0.33F;
    }
}

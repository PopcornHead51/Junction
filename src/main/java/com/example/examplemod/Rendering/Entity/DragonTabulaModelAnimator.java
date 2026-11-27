package com.example.examplemod.Rendering.Entity;


import com.example.examplemod.Rendering.Entity.util.IIceAndFireTabulaModelAnimator;
import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModelAnimator;
import com.example.examplemod.Rendering.Entity.util.LegArticulator;
import com.example.examplemod.entities.StoneEntityProperties;
import com.example.examplemod.entities.EntityDragonBase;
import net.ilexiconn.llibrary.LLibrary;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.minecraft.util.MathHelper;

import java.util.List;

/**
 * Abstract base animator for all dragon types — direct port of I&F DragonTabulaModelAnimator.
 *
 * Concrete subclasses (FireDragonTabulaModelAnimator, IceDragonTabulaModelAnimator, …)
 * supply only:
 *   1. The walk/fly/swim pose lists in their constructor
 *   2. getModel(String poseName) — returns the correct pose model for that dragon type
 *
 * Pose name constants match the enum names in EnumFireDragonAnimations (and future
 * EnumIceDragonAnimations etc.) so the abstract method resolves them uniformly.
 *
 * Pose name strings used here (matching I&F EnumDragonPoses names):
 *   "GROUND"        "SLEEPING"     "HOVERING"     "FLYING"      "SITTING"
 *   "DEAD"          "STREAM_BREATH" "STREAM_CHARGE3"
 */
public abstract class DragonTabulaModelAnimator<T extends EntityDragonBase>
        extends IceAndFireTabulaModelAnimator
        implements IIceAndFireTabulaModelAnimator<T> {

    // Pose lists — set by concrete subclass constructor (protected, not final)
    protected List<IceAndFireTabulaModel<T>> walkPoses;
    protected List<IceAndFireTabulaModel<T>> flyPoses;
    protected List<IceAndFireTabulaModel<T>> swimPoses;

    // Part arrays — initialised on first init() call
    protected AdvancedModelRenderer[] neckParts;
    protected AdvancedModelRenderer[] tailParts;
    protected AdvancedModelRenderer[] tailPartsWBody;
    protected AdvancedModelRenderer[] toesPartsL;
    protected AdvancedModelRenderer[] toesPartsR;
    protected AdvancedModelRenderer[] clawL;
    protected AdvancedModelRenderer[] clawR;

    protected DragonTabulaModelAnimator(IceAndFireTabulaModel<?> baseModel) {
        super(baseModel);
    }

    // ── Abstract: subclass returns pose model by canonical pose name ──────────

    /**
     * Returns the TBL model for the given pose name for this dragon type.
     * Pose names match EnumDragonPoses in I&F:
     *   "GROUND", "SLEEPING", "HOVERING", "FLYING", "SITTING", "DEAD",
     *   "STREAM_BREATH", "STREAM_CHARGE3"
     */
    protected abstract IceAndFireTabulaModel<T> getModel(String poseName);

    // ── init — exact field assignments from I&F DragonTabulaModelAnimator ─────

    @Override
    public void init(IceAndFireTabulaModel<T> model) {
        // Neck3 duplicated intentionally — matches original
        neckParts = new AdvancedModelRenderer[]{
                model.getCube("Neck1"), model.getCube("Neck2"),
                model.getCube("Neck3"), model.getCube("Neck3"), model.getCube("Head")};
        tailParts = new AdvancedModelRenderer[]{
                model.getCube("Tail1"), model.getCube("Tail2"),
                model.getCube("Tail3"), model.getCube("Tail4")};
        tailPartsWBody = new AdvancedModelRenderer[]{
                model.getCube("BodyLower"),
                model.getCube("Tail1"), model.getCube("Tail2"),
                model.getCube("Tail3"), model.getCube("Tail4")};
        toesPartsL = new AdvancedModelRenderer[]{
                model.getCube("ToeL1"), model.getCube("ToeL2"), model.getCube("ToeL3")};
        toesPartsR = new AdvancedModelRenderer[]{
                model.getCube("ToeR1"), model.getCube("ToeR2"), model.getCube("ToeR3")};
        clawL = new AdvancedModelRenderer[]{model.getCube("ClawL")};
        clawR = new AdvancedModelRenderer[]{model.getCube("ClawR")};
    }

    // ── setRotationAngles — exact structure from original ─────────────────────

    @Override
    public void setRotationAngles(IceAndFireTabulaModel<T> model, T entity,
                                  float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float rotationYaw, float rotationPitch, float scale) {
        model.resetToDefaultPose();
        if (neckParts == null) init(model);

        StoneEntityProperties props = EntityPropertiesHandler.INSTANCE.getProperties(
                entity, com.example.examplemod.entities.StoneEntityProperties.class);
        if (props != null && props.isStone) return;

        animate(model, entity);

        // Pose cycle selection
        boolean walking  = !entity.isHovering() && !entity.isFlying()
                && entity.hoverProgress <= 0 && entity.flyProgress <= 0;
        boolean swimming = entity.isInWater() && entity.swimProgress > 0;

        int currentIndex = walking ? (entity.walkCycle / 10) : (entity.flightCycle / 10);
        if (swimming) currentIndex = entity.swimCycle / 10;

        int prevIndex = currentIndex - 1;
        if (prevIndex < 0) prevIndex = swimming ? swimPoses.size()-1 : walking ? walkPoses.size()-1 : flyPoses.size()-1;

        IceAndFireTabulaModel<T> currentPosition =
                swimming ? swimPoses.get(currentIndex % swimPoses.size())
                        : walking ? walkPoses.get(currentIndex % walkPoses.size())
                        : flyPoses.get(currentIndex % flyPoses.size());
        IceAndFireTabulaModel<T> prevPosition =
                swimming ? swimPoses.get(prevIndex)
                        : walking ? walkPoses.get(prevIndex)
                        : flyPoses.get(prevIndex);

        float delta = ((walking ? entity.walkCycle : entity.flightCycle) / 10.0F) % 1.0F;
        if (swimming) delta = (entity.swimCycle / 10.0F) % 1.0F;
        // Clamp deltaTicks to [0,1]: delta reaches up to ~0.999, and adding
        // partialTicks/10 (up to ~0.1) can push past 1.0, overshooting the
        // target pose angle and causing a visible snap at pose boundaries.
        float deltaTicks = Math.min(delta + (LLibrary.PROXY.getPartialTicks() / 10.0F), 1.0F);
        if (delta == 0) deltaTicks = 0;

        for (AdvancedModelRenderer cube : model.getCubes().values()) {
            setRotationsLoop(model, entity, limbSwingAmount, walking,
                    currentPosition, prevPosition, deltaTicks, cube);
        }

        // Procedural overlays
        float speed_walk  = 0.2F;
        float speed_idle  = entity.isSleeping() ? 0.025F : 0.05F;
        float speed_fly   = 0.2F;
        float degree_walk = 0.5F;
        float degree_idle = entity.isSleeping() ? 0.25F : 0.5F;
        float degree_fly  = 0.5F;

        if (!entity.isAIBlocked()) {
            if (!walking) {
                model.bob(model.getCube("BodyUpper"),  -speed_fly, degree_fly * 5,     false, ageInTicks, 1);
                model.walk(model.getCube("BodyUpper"), -speed_fly, degree_fly * 0.1F,  false, 0, 0, ageInTicks, 1);
                model.chainWave(tailPartsWBody, speed_fly, degree_fly * -0.1F, 0,  ageInTicks, 1);
                model.chainWave(neckParts,      speed_fly, degree_fly *  0.2F, -4, ageInTicks, 1);
                model.chainWave(toesPartsL,     speed_fly, degree_fly *  0.2F, -2, ageInTicks, 1);
                model.chainWave(toesPartsR,     speed_fly, degree_fly *  0.2F, -2, ageInTicks, 1);
                model.walk(model.getCube("ThighR"), -speed_fly, degree_fly * 0.1F, false, 0, 0, ageInTicks, 1);
                model.walk(model.getCube("ThighL"), -speed_fly, degree_fly * 0.1F, true,  0, 0, ageInTicks, 1);
            } else {
                model.bob(model.getCube("BodyUpper"), speed_walk * 2, degree_walk * 1.7F, false, limbSwing, limbSwingAmount);
                model.bob(model.getCube("ThighR"),    speed_walk,     degree_walk * 1.7F, false, limbSwing, limbSwingAmount);
                model.bob(model.getCube("ThighL"),    speed_walk,     degree_walk * 1.7F, false, limbSwing, limbSwingAmount);
                model.chainSwing(tailParts, speed_walk, degree_walk * 0.25F, -2, limbSwing, limbSwingAmount);
                model.chainWave(tailParts,  speed_walk, degree_walk * 0.15F,  2, limbSwing, limbSwingAmount);
                model.chainSwing(neckParts, speed_walk, degree_walk * 0.15F,  2, limbSwing, limbSwingAmount);
                model.chainWave(neckParts,  speed_walk, degree_walk * 0.05F, -2, limbSwing, limbSwingAmount);
                model.chainSwing(tailParts, speed_idle, degree_idle * 0.25F, -2, ageInTicks, 1);
                model.chainWave(tailParts,  speed_idle, degree_idle * 0.15F, -2, ageInTicks, 1);
                model.chainWave(neckParts,  speed_idle, degree_idle * -0.15F,-3, ageInTicks, 1);
                model.walk(model.getCube("Neck1"), speed_idle, degree_idle * 0.05F, false, 0, 0, ageInTicks, 1);
            }
            model.bob(model.getCube("BodyUpper"), speed_idle,  degree_idle * 1.3F,  false, ageInTicks, 1);
            model.bob(model.getCube("ThighR"),    speed_idle, -degree_idle * 1.3F,  false, ageInTicks, 1);
            model.bob(model.getCube("ThighL"),    speed_idle, -degree_idle * 1.3F,  false, ageInTicks, 1);
            model.bob(model.getCube("armR1"),     speed_idle, -degree_idle * 1.3F,  false, ageInTicks, 1);
            model.bob(model.getCube("armL1"),     speed_idle, -degree_idle * 1.3F,  false, ageInTicks, 1);

            if (entity.getAnimation() != EntityDragonBase.ANIMATION_SHAKEPREY
                    && entity.getAnimation() != EntityDragonBase.ANIMATION_ROAR) {
                model.faceTarget(rotationYaw, rotationPitch, 4, neckParts);
            }

            if (entity.isActuallyBreathingFire()) {
                model.chainFlap(neckParts,  0.7F,         0.1F,        2, ageInTicks, 1);
                model.chainSwing(neckParts, 0.7F * 0.65F, 0.1F * 0.1F, 1, ageInTicks, 1);
            }
        }

        if (!entity.isModelDead()) {
            // turn_buffer not ported (I&F 1.12 only) — tail_buffer drives tail sway
            if (entity.tail_buffer != null && !entity.isRiding()) {
                entity.tail_buffer.applyChainSwingBuffer(tailPartsWBody);
            }
        }

        // ── Leg IK — exact I&F DragonTabulaModelAnimator call, only on ground ──
        // Mirrors: if (entity.width >= 2 && entity.flyProgress == 0 && entity.hoverProgress == 0)
        if (entity.width >= 2
                && entity.flyProgress == 0 && entity.hoverProgress == 0
                && entity.legSolver != null) {
            LegArticulator.articulateQuadruped(
                    entity, entity.legSolver,
                    model.getCube("BodyUpper"), model.getCube("BodyLower"), model.getCube("Neck1"),
                    model.getCube("ThighL"), model.getCube("LegL"), toesPartsL,
                    model.getCube("ThighR"), model.getCube("LegR"), toesPartsR,
                    model.getCube("armL1"), model.getCube("armL2"), clawL,
                    model.getCube("armR1"), model.getCube("armR2"), clawR,
                    1.0F, 0.5F, 0.5F,   // back leg: thigh, calf, foot rotations
                    -0.15F, -0.15F, 0F, // front arm: thigh, calf, foot rotations
                    LLibrary.PROXY.getPartialTicks());
        }
    }

    // ── setRotationsLoop — exact port ─────────────────────────────────────────

    private void setRotationsLoop(IceAndFireTabulaModel<T> model, T entity,
                                  float limbSwingAmount, boolean walking,
                                  IceAndFireTabulaModel<T> currentPosition,
                                  IceAndFireTabulaModel<T> prevPosition,
                                  float deltaTicks, AdvancedModelRenderer cube) {

        if (walking && entity.flyProgress <= 0 && entity.hoverProgress <= 0
                && entity.modelDeadProgress <= 0) {
            IceAndFireTabulaModel<T> groundModel = getModel("GROUND");
            AdvancedModelRenderer walkPart        = groundModel != null ? groundModel.getCube(cube.boxName) : null;
            AdvancedModelRenderer prevPositionCube = prevPosition.getCube(cube.boxName);
            AdvancedModelRenderer currPositionCube = currentPosition.getCube(cube.boxName);
            if (prevPositionCube == null || currPositionCube == null) return;

            float prevX = prevPositionCube.rotateAngleX, prevY = prevPositionCube.rotateAngleY, prevZ = prevPositionCube.rotateAngleZ;
            float x     = currPositionCube.rotateAngleX, y     = currPositionCube.rotateAngleY, z     = currPositionCube.rotateAngleZ;

            if (walkPart != null && (isHorn(cube)
                    || (isWing(model, cube)
                    && (entity.getAnimation() == EntityDragonBase.ANIMATION_WINGBLAST
                    || entity.getAnimation() == EntityDragonBase.ANIMATION_EPIC_ROAR)))) {
                this.addToRotateAngle(cube, limbSwingAmount,
                        walkPart.rotateAngleX, walkPart.rotateAngleY, walkPart.rotateAngleZ);
            } else {
                this.addToRotateAngle(cube, limbSwingAmount,
                        prevX + deltaTicks * distance(prevX, x),
                        prevY + deltaTicks * distance(prevY, y),
                        prevZ + deltaTicks * distance(prevZ, z));
            }
        }

        if (entity.modelDeadProgress > 0) {
            IceAndFireTabulaModel<T> deadModel = getModel("DEAD");
            if (deadModel != null) {
                AdvancedModelRenderer deadCube = deadModel.getCube(cube.boxName);
                if (deadCube != null && !isPartEqual(cube, deadCube)) {
                    boolean isThigh = cube.boxName.equals("ThighR") || cube.boxName.equals("ThighL");
                    transitionTo(cube, deadCube, entity.modelDeadProgress, 20, isThigh);
                }
            }
        }

        if (entity.sleepProgress > 0) {
            IceAndFireTabulaModel<T> sleepModel = getModel("SLEEPING");
            if (sleepModel != null) {
                AdvancedModelRenderer sleepCube = sleepModel.getCube(cube.boxName);
                if (sleepCube != null && !isPartEqual(cube, sleepCube))
                    transitionTo(cube, sleepCube, entity.sleepProgress, 20, false);
            }
        }

        if (entity.hoverProgress > 0) {
            IceAndFireTabulaModel<T> hoverModel = getModel("HOVERING");
            if (hoverModel != null) {
                AdvancedModelRenderer hoverCube = hoverModel.getCube(cube.boxName);
                if (hoverCube != null && !isPartEqual(cube, hoverCube)
                        && !isWing(model, cube) && !cube.boxName.contains("Tail"))
                    transitionTo(cube, hoverCube, entity.hoverProgress, 20, false);
            }
        }

        if (entity.flyProgress > 0) {
            IceAndFireTabulaModel<T> flyModel = getModel("FLYING");
            if (flyModel != null) {
                AdvancedModelRenderer flyCube = flyModel.getCube(cube.boxName);
                if (flyCube != null && !isPartEqual(cube, flyCube))
                    transitionTo(cube, flyCube, entity.flyProgress - entity.diveProgress * 2, 20, false);
            }
        }

        if (entity.sitProgress > 0 && !entity.isRiding()) {
            IceAndFireTabulaModel<T> sitModel = getModel("SITTING");
            if (sitModel != null) {
                AdvancedModelRenderer sitCube = sitModel.getCube(cube.boxName);
                if (sitCube != null && !isPartEqual(cube, sitCube))
                    transitionTo(cube, sitCube, entity.sitProgress, 20, false);
            }
        }

        if (entity.fireBreathProgress > 0
                && !isWing(model, cube) && !cube.boxName.contains("Finger")) {
            IceAndFireTabulaModel<T> breathModel  = getModel("STREAM_BREATH");
            IceAndFireTabulaModel<T> charge3Model = getModel("STREAM_CHARGE3");
            if (breathModel != null) {
                AdvancedModelRenderer breathCube  = breathModel.getCube(cube.boxName);
                AdvancedModelRenderer chargeCube3 = charge3Model != null ? charge3Model.getCube(cube.boxName) : null;
                if (breathCube != null && !isPartEqual(cube, breathCube)) {
                    if (entity.prevFireBreathProgress <= entity.fireBreathProgress && chargeCube3 != null) {
                        transitionTo(cube, chargeCube3,
                                MathHelper.clamp_float(entity.fireBreathProgress, 0, 5), 5, false);
                    }
                    transitionTo(cube, breathCube,
                            MathHelper.clamp_float(entity.fireBreathProgress - 5, 0, 5), 5, false);
                }
            }
        }

        // Flight cycle wing flap — the critical block
        // Skip when dead (modelDeadProgress > 0): flightCycle is zeroed on death,
        // so without this guard wings would snap to FLIGHT1 and fight the dead pose.
        if (!walking && entity.modelDeadProgress <= 0) {
            IceAndFireTabulaModel<T> flyModel = getModel("FLYING");
            AdvancedModelRenderer flightPart       = flyModel != null ? flyModel.getCube(cube.boxName) : null;
            AdvancedModelRenderer prevPositionCube = prevPosition.getCube(cube.boxName);
            AdvancedModelRenderer currPositionCube = currentPosition.getCube(cube.boxName);
            if (flightPart == null || prevPositionCube == null || currPositionCube == null) return;

            float prevX = prevPositionCube.rotateAngleX, prevY = prevPositionCube.rotateAngleY, prevZ = prevPositionCube.rotateAngleZ;
            float x     = currPositionCube.rotateAngleX, y     = currPositionCube.rotateAngleY, z     = currPositionCube.rotateAngleZ;

            if (x != flightPart.rotateAngleX || y != flightPart.rotateAngleY || z != flightPart.rotateAngleZ) {
                this.setRotateAngle(cube, 1F,
                        prevX + deltaTicks * distance(prevX, x),
                        prevY + deltaTicks * distance(prevY, y),
                        prevZ + deltaTicks * distance(prevZ, z));
            }
        }
    }

    // ── animate — subclasses override to add dragon-type-specific keyframes ───

    /**
     * Triggered keyframe animations. Base implementation covers the animations
     * shared by all dragon types. Subclasses override and call super to add
     * type-specific animations (e.g. ice breath for ice dragon).
     */
    protected void animate(IceAndFireTabulaModel<T> model, T entity) {
        model.llibAnimator.update(entity);

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_FIRECHARGE)) {
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("STREAM_CHARGE1"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("STREAM_CHARGE2"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("STREAM_CHARGE3"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(5);
        }

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_SPEAK)) {
            model.llibAnimator.startKeyframe(5);
            model.llibAnimator.rotate(model.getCube("Jaw"), (float) Math.toRadians(18), 0, 0);
            model.llibAnimator.move(model.getCube("Jaw"), 0, 0, 0.2F);
            model.llibAnimator.endKeyframe();
            model.llibAnimator.setStaticKeyframe(5);
            model.llibAnimator.startKeyframe(5);
            model.llibAnimator.rotate(model.getCube("Jaw"), (float) Math.toRadians(18), 0, 0);
            model.llibAnimator.move(model.getCube("Jaw"), 0, 0, 0.2F);
            model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(5);
        }

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_BITE)) {
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("BITE1"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("BITE2"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("BITE3"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(10);
        }

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_SHAKEPREY)) {
            model.llibAnimator.startKeyframe(15);
            moveToPose(model, getModel("GRAB1"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("GRAB2"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("GRAB_SHAKE1"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("GRAB_SHAKE2"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("GRAB_SHAKE3"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(10);
        }

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_TAILWHACK)) {
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("TAIL1"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("TAIL2"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("TAIL3"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(10);
        }

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_WINGBLAST)) {
            AdvancedModelRenderer body = model.getCube("BodyUpper");
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("WING_BLAST3"));
            model.llibAnimator.move(body, 0, -4F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("WING_BLAST4"));
            model.llibAnimator.move(body, 0, -4F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("WING_BLAST3"));
            model.llibAnimator.move(body, 0, -4F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("WING_BLAST4"));
            model.llibAnimator.move(body, 0, -4F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("WING_BLAST5"));
            model.llibAnimator.move(body, 0, -4F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("WING_BLAST6"));
            model.llibAnimator.move(body, 0, -4F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(5);
            moveToPose(model, getModel("WING_BLAST7"));
            model.llibAnimator.move(body, 0, -4F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(10);
        }

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_ROAR)) {
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("ROAR1"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("ROAR2"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("ROAR3"));
            model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(10);
        }

        if (model.llibAnimator.setAnimation(EntityDragonBase.ANIMATION_EPIC_ROAR)) {
            AdvancedModelRenderer body = model.getCube("BodyUpper");
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("EPIC_ROAR1"));
            model.llibAnimator.move(body, 0, -6.8F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("EPIC_ROAR2"));
            model.llibAnimator.move(body, 0, -6.8F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("EPIC_ROAR3"));
            model.llibAnimator.move(body, 0, -6.8F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("EPIC_ROAR2"));
            model.llibAnimator.move(body, 0, -6.8F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.startKeyframe(10);
            moveToPose(model, getModel("EPIC_ROAR3"));
            model.llibAnimator.move(body, 0, -6.8F, 0); model.llibAnimator.endKeyframe();
            model.llibAnimator.resetKeyframe(10);
        }

        model.reset();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Reference-equality wing check matching I&F isWing() exactly.
     * Checks armL1/armR1 and their child models by object identity.
     */
    protected boolean isWing(IceAndFireTabulaModel<T> model, AdvancedModelRenderer modelRenderer) {
        AdvancedModelRenderer armL = model.getCube("armL1");
        AdvancedModelRenderer armR = model.getCube("armR1");
        return armL == modelRenderer || armR == modelRenderer
                || (armL != null && armL.childModels != null && armL.childModels.contains(modelRenderer))
                || (armR != null && armR.childModels != null && armR.childModels.contains(modelRenderer));
    }

    protected boolean isHorn(AdvancedModelRenderer modelRenderer) {
        return modelRenderer.boxName.contains("Horn");
    }
}
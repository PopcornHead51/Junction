package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityFireDragon;
import com.example.examplemod.enums.EnumFireDragonAnimations;

import java.util.Arrays;

/**
 * Fire dragon animator — exact mirror of I&F FireDragonTabulaModelAnimator.
 *
 * All logic is in DragonTabulaModelAnimator (the shared base).
 * This class only:
 *   1. Sets the walk/fly/swim pose lists in its constructor
 *   2. Implements getModel(String) by looking up EnumFireDragonAnimations by name
 *
 * When porting ice/lightning dragons, create identical siblings:
 *   IceDragonTabulaModelAnimator   — uses EnumIceDragonAnimations
 *   LightningDragonTabulaModelAnimator — uses EnumLightningDragonAnimations
 */
public class FireDragonTabulaModelAnimator extends DragonTabulaModelAnimator<EntityFireDragon> {

    public FireDragonTabulaModelAnimator() {
        super(EnumFireDragonAnimations.GROUND.firedragon_model);

        this.walkPoses = Arrays.asList(
                EnumFireDragonAnimations.WALK1.firedragon_model,
                EnumFireDragonAnimations.WALK2.firedragon_model,
                EnumFireDragonAnimations.WALK3.firedragon_model,
                EnumFireDragonAnimations.WALK4.firedragon_model);

        this.flyPoses = Arrays.asList(
                EnumFireDragonAnimations.FLIGHT1.firedragon_model,
                EnumFireDragonAnimations.FLIGHT2.firedragon_model,
                EnumFireDragonAnimations.FLIGHT3.firedragon_model,
                EnumFireDragonAnimations.FLIGHT4.firedragon_model,
                EnumFireDragonAnimations.FLIGHT5.firedragon_model,
                EnumFireDragonAnimations.FLIGHT6.firedragon_model);

        this.swimPoses = this.walkPoses; // fire dragons swim using walk poses
    }

    /**
     * Returns the fire dragon TBL model for the given pose name.
     * Pose names match EnumDragonPoses from I&F (e.g. "GROUND", "FLYING",
     * "STREAM_BREATH") and map to EnumFireDragonAnimations enum constants.
     *
     * Returns null for pose names that don't exist for the fire dragon
     * (e.g. ice-specific poses) — the base class handles null safely.
     */
    @Override
    protected IceAndFireTabulaModel<EntityFireDragon> getModel(String poseName) {
        try {
            return EnumFireDragonAnimations.valueOf(poseName).firedragon_model;
        } catch (IllegalArgumentException e) {
            return null; // pose not present for this dragon type
        }
    }
}
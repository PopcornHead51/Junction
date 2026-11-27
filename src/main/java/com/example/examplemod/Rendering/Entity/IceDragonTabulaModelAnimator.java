package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityIceDragon;
import com.example.examplemod.enums.EnumIceDragonAnimations;

import java.util.Arrays;

/**
 * 1.7.10 port of I&F IceDragonTabulaModelAnimator.
 *
 * Identical to FireDragonTabulaModelAnimator but:
 *  - Uses EnumIceDragonAnimations instead of EnumFireDragonAnimations
 *  - swimPoses uses SWIM1–5 (ice dragons have a dedicated swim cycle)
 */
public class IceDragonTabulaModelAnimator extends DragonTabulaModelAnimator<EntityIceDragon> {

    public IceDragonTabulaModelAnimator() {
        super(EnumIceDragonAnimations.GROUND.icedragon_model);

        this.walkPoses = Arrays.asList(
                EnumIceDragonAnimations.WALK1.icedragon_model,
                EnumIceDragonAnimations.WALK2.icedragon_model,
                EnumIceDragonAnimations.WALK3.icedragon_model,
                EnumIceDragonAnimations.WALK4.icedragon_model);

        this.flyPoses = Arrays.asList(
                EnumIceDragonAnimations.FLIGHT1.icedragon_model,
                EnumIceDragonAnimations.FLIGHT2.icedragon_model,
                EnumIceDragonAnimations.FLIGHT3.icedragon_model,
                EnumIceDragonAnimations.FLIGHT4.icedragon_model,
                EnumIceDragonAnimations.FLIGHT5.icedragon_model,
                EnumIceDragonAnimations.FLIGHT6.icedragon_model);

        // Ice dragon has a proper swim cycle (SWIM1–5)
        this.swimPoses = Arrays.asList(
                EnumIceDragonAnimations.SWIM1.icedragon_model,
                EnumIceDragonAnimations.SWIM2.icedragon_model,
                EnumIceDragonAnimations.SWIM3.icedragon_model,
                EnumIceDragonAnimations.SWIM4.icedragon_model,
                EnumIceDragonAnimations.SWIM5.icedragon_model);
    }

    @Override
    protected IceAndFireTabulaModel<EntityIceDragon> getModel(String poseName) {
        try {
            return EnumIceDragonAnimations.valueOf(poseName).icedragon_model;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

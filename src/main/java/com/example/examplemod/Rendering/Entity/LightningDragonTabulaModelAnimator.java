package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityLightningDragon;
import com.example.examplemod.enums.EnumLightningDragonAnimations;
import java.util.Arrays;

public class LightningDragonTabulaModelAnimator extends DragonTabulaModelAnimator<EntityLightningDragon> {

    public LightningDragonTabulaModelAnimator() {
        super(EnumLightningDragonAnimations.GROUND.lightningdragon_model);
        this.walkPoses = Arrays.asList(
                EnumLightningDragonAnimations.WALK1.lightningdragon_model,
                EnumLightningDragonAnimations.WALK2.lightningdragon_model,
                EnumLightningDragonAnimations.WALK3.lightningdragon_model,
                EnumLightningDragonAnimations.WALK4.lightningdragon_model);
        this.flyPoses = Arrays.asList(
                EnumLightningDragonAnimations.FLIGHT1.lightningdragon_model,
                EnumLightningDragonAnimations.FLIGHT2.lightningdragon_model,
                EnumLightningDragonAnimations.FLIGHT3.lightningdragon_model,
                EnumLightningDragonAnimations.FLIGHT4.lightningdragon_model,
                EnumLightningDragonAnimations.FLIGHT5.lightningdragon_model,
                EnumLightningDragonAnimations.FLIGHT6.lightningdragon_model);
        this.swimPoses = Arrays.asList(
                EnumLightningDragonAnimations.SWIM1.lightningdragon_model,
                EnumLightningDragonAnimations.SWIM2.lightningdragon_model,
                EnumLightningDragonAnimations.SWIM3.lightningdragon_model,
                EnumLightningDragonAnimations.SWIM4.lightningdragon_model,
                EnumLightningDragonAnimations.SWIM5.lightningdragon_model);
    }

    @Override
    protected IceAndFireTabulaModel<EntityLightningDragon> getModel(String poseName) {
        try { return EnumLightningDragonAnimations.valueOf(poseName).lightningdragon_model; }
        catch (IllegalArgumentException e) { return null; }
    }
}

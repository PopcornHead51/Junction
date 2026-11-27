package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityFireDragon;
import com.example.examplemod.entities.EntityTroll;
import com.example.examplemod.enums.EnumFireDragonAnimations;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderFireDragon extends RenderDragonBase {

    private static final int DRAGON_TYPE_FIRE = 0;

    public RenderFireDragon() {
        super(buildModel(), DRAGON_TYPE_FIRE);
    }

    private static IceAndFireTabulaModel<EntityFireDragon> buildModel() {
        IceAndFireTabulaModel<EntityFireDragon> base =
                EnumFireDragonAnimations.GROUND.firedragon_model;
        if (base == null) {
            throw new RuntimeException(
                    "[ExampleMod] RenderFireDragon: fire dragon tabula models not yet loaded.");
        }
        ((IceAndFireTabulaModel<EntityFireDragon>) base).tabulaAnimator =
                new FireDragonTabulaModelAnimator();
        return base;
    }
}
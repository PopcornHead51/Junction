package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityIceDragon;
import com.example.examplemod.enums.EnumIceDragonAnimations;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 1.7.10 port of I&F RenderDragonBase for EntityIceDragon.
 *
 * Exactly mirrors RenderFireDragon but:
 *  - dragonType = 1 (ICE) — used by RenderDragonBase / EnumDragonTextures
 *    for texture variant lookup (blue/white/sapphire/silver)
 *  - Loads the ice dragon tabula model via EnumIceDragonAnimations.GROUND
 *  - Attaches IceDragonTabulaModelAnimator for swim-aware pose blending
 *
 * I&F: ClientProxy registers EntityIceDragon with
 *   new RenderDragonBase(renderManager, ICE_DRAGON_MODEL, 1)
 * We follow the same pattern using RenderDragonBase as the base class.
 */
@SideOnly(Side.CLIENT)
public class RenderIceDragon extends RenderDragonBase {

    private static final int DRAGON_TYPE_ICE = 1;

    public RenderIceDragon() {
        super(buildModel(), DRAGON_TYPE_ICE);
    }

    private static IceAndFireTabulaModel<EntityIceDragon> buildModel() {
        IceAndFireTabulaModel<EntityIceDragon> base =
                EnumIceDragonAnimations.GROUND.icedragon_model;
        if (base == null) {
            throw new RuntimeException(
                    "[ExampleMod] RenderIceDragon: ice dragon tabula models not yet loaded. "
                    + "Ensure EnumIceDragonAnimations.initializeIceDragonModels() is called "
                    + "before registering entity renderers.");
        }
        base.tabulaAnimator = new IceDragonTabulaModelAnimator();
        return base;
    }
}

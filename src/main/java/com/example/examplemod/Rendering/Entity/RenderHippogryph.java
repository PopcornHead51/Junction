package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityHippogryph;
import com.example.examplemod.enums.EnumHippogryphTypes;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderHippogryph extends RenderLiving {

    // Pass indices used in shouldRenderPass
    private static final int PASS_SADDLE  = 0;
    private static final int PASS_BRIDLE  = 1;
    private static final int PASS_CHEST   = 2;
    private static final int PASS_ARMOR   = 3;

    public RenderHippogryph() {
        super(new ModelHippogryph(), 0.8F);
        this.setRenderPassModel(this.mainModel);
    }

    @Override
    protected ResourceLocation getEntityTexture(net.minecraft.entity.Entity entity) {
        EntityHippogryph hippo = (EntityHippogryph) entity;
        EnumHippogryphTypes variant = hippo.getEnumVariant();
        return hippo.isBlinking() ? variant.TEXTURE_BLINK : variant.TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTick) {
        GL11.glScalef(1.2F, 1.2F, 1.2F);
    }

    /**
     * In 1.7.10 RenderLiving, returning 1 from this method causes the model to be
     * re-rendered with whatever texture was bound in the same call.
     * Returning -1 skips the pass.
     */
    @Override
    protected int shouldRenderPass(EntityLivingBase entityliving, int pass, float partialTick) {
        EntityHippogryph hippo = (EntityHippogryph) entityliving;

        switch (pass) {
            case PASS_SADDLE:
                if (hippo.isSaddled()) {
                    this.bindTexture(new ResourceLocation(
                            "iceandfire:textures/models/hippogryph/saddle.png"));
                    return 1;
                }
                break;

            case PASS_BRIDLE:
                if (hippo.isSaddled() && hippo.riddenByEntity != null) {
                    this.bindTexture(new ResourceLocation(
                            "iceandfire:textures/models/hippogryph/bridle.png"));
                    return 1;
                }
                break;

            case PASS_CHEST:
                if (hippo.isChested()) {
                    this.bindTexture(new ResourceLocation(
                            "iceandfire:textures/models/hippogryph/chest.png"));
                    return 1;
                }
                break;

            case PASS_ARMOR:
                if (hippo.getArmor() > 0) {
                    String armorTex;
                    switch (hippo.getArmor()) {
                        case 1:  armorTex = "armor_iron";    break;
                        case 2:  armorTex = "armor_gold";    break;
                        case 3:  armorTex = "armor_diamond"; break;
                        default: armorTex = null;            break;
                    }
                    if (armorTex != null) {
                        this.bindTexture(new ResourceLocation(
                                "iceandfire:textures/models/hippogryph/" + armorTex + ".png"));
                        return 1;
                    }
                }
                break;

            default:
                break;
        }
        return -1;
    }
}

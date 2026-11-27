package com.example.examplemod.Rendering.armor;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class ModelCrossNecklace extends ModelBiped {
    public final ModelRenderer vertical;
    public final ModelRenderer horizontal;

    public ModelCrossNecklace() {
        super(0.0F, 0.0F, 64, 32);

        vertical = new ModelRenderer(this, 0, 0);
        vertical.addBox(-0.5F, 1.0F, -2.2F, 1, 3, 1);
        bipedBody.addChild(vertical);

        horizontal = new ModelRenderer(this, 4, 0);
        horizontal.addBox(-1.5F, 2.0F, -2.2F, 3, 1, 1);
        bipedBody.addChild(horizontal);
    }
}

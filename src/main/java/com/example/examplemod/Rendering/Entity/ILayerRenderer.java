package com.example.examplemod.Rendering.Entity;

public interface ILayerRenderer<T> {
    /**
     * Render the layer for the given entity.
     *
     * @param entity the entity instance
     * @param limbSwing swing value
     * @param limbSwingAmount swing amount
     * @param partialTicks partial ticks
     * @param ageInTicks age in ticks
     * @param netHeadYaw head yaw
     * @param headPitch head pitch
     * @param scale scale factor for rendering (e.g. 0.0625F)
     */
    void doRenderLayer(T entity, float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch, float scale);

    /**
     * Determine if the layer should combine its texture with the main model.
     */
    boolean shouldCombineTextures();
}

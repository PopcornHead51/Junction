package com.example.examplemod.Rendering.Block;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

/**
 * Custom renderer for BlockIceSpikes.
 *
 * In 1.7.10, renderAsNormalBlock()=false requires a registered
 * ISimpleBlockRenderingHandler or the block is invisible in the world.
 *
 * Renders the spike as a simple directional box using the block's pre-set
 * bounds (set by setBlockBoundsBasedOnState) and the block's icon on all faces.
 *
 * Registration in ClientProxy:
 *   IceSpikeRenderer handler = new IceSpikeRenderer();
 *   RenderingRegistry.registerBlockHandler(handler);
 *   BlockIceSpikes.RENDER_ID = handler.getRenderId();  // store for getRenderType()
 */
public class IceSpikeRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;

    public IceSpikeRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z,
                                     Block block, int modelId, RenderBlocks renderer) {
        // setBlockBoundsBasedOnState was called by RenderBlocks before this
        renderer.renderStandardBlock(block, x, y, z);
        return true;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId,
                                      RenderBlocks renderer) {
        block.setBlockBoundsForItemRender();
        renderer.setRenderBoundsFromBlock(block);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        renderer.renderBlockAsItem(block, metadata, 1.0F);
    }
}

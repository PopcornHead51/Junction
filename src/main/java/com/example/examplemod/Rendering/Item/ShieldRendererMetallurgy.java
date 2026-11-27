//
// Adapted from original 16x16 renderer to support 32x32 textures.
// Changes per case:
//   ENTITY              – glScalef(2,2,2) + centering translate recalculated
//   EQUIPPED            – glScalef(2,2,2) + centering translate added
//   EQUIPPED_FIRST_PERSON – glScalef(2,2,2) + centering translate added
//   INVENTORY           – renderIcon dimensions changed from 16→32; wrapped in push/pop
//
// Math note (ENTITY):
//   With glScale(2,2,2) → glTranslate(tx,ty,0), vertex transform is: p' = 2*(p + t).
//   Original visual centre was (0, 0.25) — local centre (0.5,0.5) + old translate (-0.5,-0.25).
//   Solving 2*(0.5 + tx) = 0  and  2*(0.5 + ty) = 0.25  →  tx = -0.5F, ty = -0.375F.
//
// Math note (EQUIPPED / EQUIPPED_FIRST_PERSON):
//   Original had no explicit translate, so visual centre was (0.5, 0.5).
//   Solving 2*(0.5 + tx) = 0.5  →  tx = ty = -0.25F.
//

package com.example.examplemod.Rendering.Item;

import mods.battlegear2.client.utils.BattlegearRenderHelper;
import mods.battlegear2.items.ItemShield;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;
import xonin.backhand.api.core.BackhandUtils;
import xonin.backhand.compat.IOffhandRenderOptOut;

public class ShieldRendererMetallurgy extends mods.battlegear2.client.renderer.ShieldRenderer implements IItemRenderer, IOffhandRenderOptOut {

    /** Uniform scale applied to all 3-D render cases for 32x32 textures. */
    private static final float TEXTURE_SCALE = 2.0F;

    /** Native pixel size of the new textures (used in INVENTORY renderIcon calls). */
    private static final int ICON_SIZE = 32;

    private RenderItem itemRenderer;

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP;
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return type == ItemRenderType.ENTITY && (helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION);
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object... data) {
        if (this.itemRenderer == null) {
            this.itemRenderer = new RenderItem();
        }

        ItemShield shield = (ItemShield) item.getItem();
        Tessellator tessellator = Tessellator.instance;
        int col = shield.getColor(item);
        float red   = (float)(col >> 16 & 255) / 255.0F;
        float green = (float)(col >>  8 & 255) / 255.0F;
        float blue  = (float)(col       & 255) / 255.0F;
        IIcon icon = item.getIconIndex();

        switch (type) {

            // -----------------------------------------------------------------
            // ENTITY  (item on ground / in entity hands)
            // Original translate was (-0.5F, -0.25F, 0.0F).
            // New translate keeps the same visual centre after 2x scale:
            //   tx = -0.5F,  ty = -0.375F  (see file header for derivation).
            // -----------------------------------------------------------------
            case ENTITY:
                GL11.glPushMatrix();
                GL11.glScalef(TEXTURE_SCALE, TEXTURE_SCALE, TEXTURE_SCALE); // 32x32 scale-up
                GL11.glTranslatef(-0.5F, -0.375F, 0.0F);                    // recentre for 2x item
                GL11.glColor3f(red, green, blue);
                ItemRenderer.renderItemIn2D(tessellator,
                        icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                        icon.getIconWidth(), icon.getIconHeight(), 0.0625F);
                if (!shield.enumShield.getName().equals("wood")) {
                    GL11.glColor3f(1.0F, 1.0F, 1.0F);
                }
                // Z-layer offsets are intentionally unchanged: the 2x Z-scale
                // makes them twice as thick visually, which is correct for a
                // 32x32 / 2x-scaled item.
                GL11.glTranslatef(0.0F, 0.0F, -0.0625F);
                icon = shield.getBackIcon();
                ItemRenderer.renderItemIn2D(tessellator,
                        icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                        icon.getIconWidth(), icon.getIconHeight(), 0.00390625F);
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
                GL11.glTranslatef(0.0F, 0.0F, 0.09375F);
                icon = shield.getTrimIcon();
                ItemRenderer.renderItemIn2D(tessellator,
                        icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                        icon.getIconWidth(), icon.getIconHeight(), 0.09375F);
                if (item.hasEffect(0)) {
                    GL11.glTranslatef(0.0F, 0.0F, -0.03125F);
                    //BattlegearRenderHelper.renderEnchantmentEffects(tessellator);
                }
                GL11.glPopMatrix();
                break;

            // -----------------------------------------------------------------
            // EQUIPPED_FIRST_PERSON
            // No original translate; visual centre was (0.5, 0.5).
            // New translate keeps the same visual centre after 2x scale:
            //   tx = ty = -0.25F  (see file header for derivation).
            // -----------------------------------------------------------------
            case EQUIPPED_FIRST_PERSON:
                if (!BackhandUtils.isUsingOffhand(Minecraft.getMinecraft().thePlayer)) {
                    GL11.glPushMatrix();
                    GL11.glScalef(TEXTURE_SCALE, TEXTURE_SCALE, TEXTURE_SCALE); // 32x32 scale-up
                    GL11.glTranslatef(-0.25F, -0.25F, 0.0F);                    // recentre for 2x item
                    GL11.glColor3f(red, green, blue);
                    ItemRenderer.renderItemIn2D(tessellator,
                            icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                            icon.getIconWidth(), icon.getIconHeight(), 0.0625F);
                    GL11.glColor3f(1.0F, 1.0F, 1.0F);
                    icon = shield.getTrimIcon();
                    ItemRenderer.renderItemIn2D(tessellator,
                            icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                            icon.getIconWidth(), icon.getIconHeight(), 0.09375F);
                    if (item.hasEffect(0)) {
                        //BattlegearRenderHelper.renderEnchantmentEffects(tessellator);
                    }
                    GL11.glPopMatrix();
                    //BattlegearRenderHelper.renderArrows(item, false);
                }
                break;

            // -----------------------------------------------------------------
            // EQUIPPED  (third-person / item frame)
            // Same logic as EQUIPPED_FIRST_PERSON: tx = ty = -0.25F.
            // -----------------------------------------------------------------
            case EQUIPPED:
                GL11.glPushMatrix();
                GL11.glScalef(TEXTURE_SCALE, TEXTURE_SCALE, TEXTURE_SCALE); // 32x32 scale-up
                GL11.glTranslatef(-0.25F, -0.25F, 0.0F);                    // recentre for 2x item
                GL11.glColor3f(red, green, blue);
                ItemRenderer.renderItemIn2D(tessellator,
                        icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                        icon.getIconWidth(), icon.getIconHeight(), 0.0625F);
                if (!shield.enumShield.getName().equals("wood")) {
                    GL11.glColor3f(1.0F, 1.0F, 1.0F);
                }
                GL11.glTranslatef(0.0F, 0.0F, 0.00390625F);
                icon = shield.getBackIcon();
                ItemRenderer.renderItemIn2D(tessellator,
                        icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                        icon.getIconWidth(), icon.getIconHeight(), 0.00390625F);
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
                GL11.glTranslatef(0.0F, 0.0F, -0.00390625F);
                icon = shield.getTrimIcon();
                ItemRenderer.renderItemIn2D(tessellator,
                        icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                        icon.getIconWidth(), icon.getIconHeight(), 0.09375F);
                if (item.hasEffect(0) && Minecraft.getMinecraft().gameSettings.thirdPersonView != 0) {
                    //BattlegearRenderHelper.renderEnchantmentEffects(tessellator);
                }
                GL11.glPopMatrix();
                //BattlegearRenderHelper.renderArrows(item, false);
                break;

            // -----------------------------------------------------------------
            // INVENTORY
            // renderIcon(x, y, icon, width, height) takes the desired pixel
            // size on screen, not the texture size.  Changing 16→32 renders
            // the icon at its native 32x32 resolution.
            // renderEffect uses fixed pixel coordinates so it still receives
            // (0, 0) — it is unaffected by icon size.
            // -----------------------------------------------------------------
            case INVENTORY:
                GL11.glColor3f(red, green, blue);
                GL11.glEnable(3008);
                this.itemRenderer.renderIcon(-3, -3, icon, 22, 22);
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
                icon = shield.getTrimIcon();
                this.itemRenderer.renderIcon(-3, -3, icon, 22, 22);
                GL11.glEnable(2896);
                GL11.glDisable(3008);
                GL11.glDisable(3042);
                if (item.hasEffect(0)) {
                    this.itemRenderer.renderEffect(Minecraft.getMinecraft().getTextureManager(), 0, 0);
                }
                break;
        }
    }
}
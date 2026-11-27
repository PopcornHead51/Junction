package com.example.examplemod.Rendering.Item;

import com.example.examplemod.Rendering.Entity.ModelGorgonHead;
import com.example.examplemod.Rendering.Entity.ModelGorgonHeadActive;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class DummyGorgonHeadItemRenderer implements IItemRenderer {

    private static final ResourceLocation ACTIVE_TEXTURE   = new ResourceLocation("examplemod:textures/mob/gorgon/head_active.png");
    private static final ResourceLocation INACTIVE_TEXTURE = new ResourceLocation("examplemod:textures/mob/gorgon/head_inactive.png");
    private static final ModelBase ACTIVE_MODEL   = new ModelGorgonHeadActive();
    private static final ModelBase INACTIVE_MODEL = new ModelGorgonHead();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    // Only apply Forge's helper transform for dropped ENTITY items (gives auto-rotation/bobbing).
    // For all other contexts we handle transforms ourselves.
    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return type == ItemRenderType.ENTITY;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        boolean active = item.getItemDamage() == 1;
        ModelBase model   = active ? ACTIVE_MODEL   : INACTIVE_MODEL;
        ResourceLocation tex = active ? ACTIVE_TEXTURE : INACTIVE_TEXTURE;

        GL11.glPushMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);

        switch (type) {
            case INVENTORY:
                GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                GL11.glScalef(1.2F, 1.2F, 1.2F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                break;
            case EQUIPPED:
            case EQUIPPED_FIRST_PERSON:
                GL11.glTranslatef(0.5F, 1.5F, 0.5F);
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(1.5F, 1.5F, 1.5F);
                break;
            case ENTITY:
                GL11.glTranslatef(0.0F, 0.5F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                break;
            default:
                break;
        }

        model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }
}
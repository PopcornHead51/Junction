package com.example.examplemod.Rendering.Item;


import com.example.examplemod.enums.EnumTroll;
import com.example.examplemod.item.ICustomRendered;
import com.example.examplemod.item.ItemTrollWeapon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderTrollWeapon implements IItemRenderer {
    private static final ModelBase MODEL = new ModelTrollWeapon();

    public void renderItemT(EnumTroll.Weapon weapon, double x, double y, double z, float f, int f1, float alpha, ItemRenderType type) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x + 0.5F, (float) y - 0.75F, (float) z + 0.5F);
        GL11.glPushMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(weapon.TEXTURE);
        GL11.glPushMatrix();
        MODEL.render(null, 0, 0, 0, 0, 0, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopMatrix();
        GL11.glPopMatrix();

    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        IIcon iicon = item.getItem().getIcon(item, -1);

        switch (type) {
            case INVENTORY:{
                GL11.glTranslatef(0.0F, 0.8F, 0.0F);
                GL11.glScalef(0.7F, .7F, .7F);
                RenderItem.getInstance().renderIcon(0, 0, iicon, 16, 16);

                break;}
            case EQUIPPED:

                GL11.glTranslatef(1F, 1F, -.4f);
                GL11.glScalef(2, 2, 2);
                GL11.glRotatef(180F, 1F, 0.0F, 1.0F);
                GL11.glRotatef(40,0,1,0);
                GL11.glRotatef(40,1,0,0);
                //GL11.glRotatef(40F, 1.0F, 0.0F, 0.0F);


                break;
            case EQUIPPED_FIRST_PERSON:
                GL11.glTranslatef(0.0F, 1.0F, 0.5F);
                GL11.glScalef(1.0F, 1.0F, 1.0F);
               GL11.glRotatef(180F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(40F, 0.0F, 1.0F, 0.0F);

                break;
            case ENTITY:
                GL11.glTranslatef(0.0F, 0.0F, 0.0F);
                GL11.glScalef(1.0F, 1.0F, 1.0F);
                GL11.glRotatef(180F, 0.0F, 0.0F, 0.0F);
                break;
            default:
                break;

        }

        renderItemT(((ItemTrollWeapon) item.getItem()).weapon,0,0,0,0,0,0 , type);
    }
}

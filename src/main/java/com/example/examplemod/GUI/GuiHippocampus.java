package com.example.examplemod.GUI;


import com.example.examplemod.entities.EntityHippocampus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class GuiHippocampus extends GuiContainer {
    private static final ResourceLocation TEXTURE = new ResourceLocation("examplemod:textures/GUI/hippogryph.png");
    private final IInventory playerInventory;
    private final IInventory hippogryphInv;
    private final EntityHippocampus hippocampus;
    private float mousePosX;
    private float mousePosY;

    public GuiHippocampus(IInventory playerInv, EntityHippocampus hippocampus) {
        super(new ContainerHippocampus(hippocampus, Minecraft.getMinecraft().thePlayer));
        this.playerInventory = playerInv;
        this.hippogryphInv = hippocampus.hippocampusInventory;
        this.hippocampus = hippocampus;
        this.allowUserInput = false;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString(this.hippogryphInv.getInventoryName(), 8, 6, 4210752);
        this.fontRendererObj.drawString(this.playerInventory.getInventoryName(), 8, this.ySize - 96 + 2, 4210752);
    }


    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int i = (this.width - this.xSize) / 2;
        int j = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(i, j, 0, 0, this.xSize, this.ySize);

        if (hippocampus.isChested()) {
            this.drawTexturedModalRect(i + 79, j + 17, 0, this.ySize, 5 * 18, 54);
        }

        drawEntityOnScreen(i + 51, j + 60, 17, (float)(i + 51) - this.mousePosX, (float)(j + 75 - 50) - this.mousePosY, this.hippocampus);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.mousePosX = (float) mouseX;
        this.mousePosY = (float) mouseY;
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        // renderHoveredToolTip does not exist in 1.7.10; tooltips shown via super
    }

    public static void drawEntityOnScreen(int posX, int posY, int scale, float yaw, float pitch, EntityLivingBase entity) {
        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glPushMatrix();
        GL11.glTranslatef(posX, posY, 50.0F);
        GL11.glScalef(-scale, scale, scale);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);

        float prevYawOffset = entity.renderYawOffset;
        float prevRotationYaw = entity.rotationYaw;
        float prevRotationPitch = entity.rotationPitch;
        float prevPrevRotationYawHead = entity.prevRotationYawHead;
        float prevRotationYawHead = entity.rotationYawHead;

        GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-((float)Math.atan(pitch / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        entity.renderYawOffset = (float)Math.atan(yaw / 40.0F) * 20.0F;
        entity.rotationYaw = (float)Math.atan(yaw / 40.0F) * 40.0F;
        entity.rotationPitch = -((float)Math.atan(pitch / 40.0F)) * 20.0F;
        entity.rotationYawHead = entity.rotationYaw;
        entity.prevRotationYawHead = entity.rotationYaw;

        GL11.glTranslatef(0.0F, entity.yOffset, 0.0F);
        RenderManager.instance.playerViewY = 180.0F;
        RenderManager.instance.renderEntityWithPosYaw(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F);

        entity.renderYawOffset = prevYawOffset;
        entity.rotationYaw = prevRotationYaw;
        entity.rotationPitch = prevRotationPitch;
        entity.prevRotationYawHead = prevPrevRotationYawHead;
        entity.rotationYawHead = prevRotationYawHead;

        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

}

package com.example.examplemod.GUI;

import com.example.examplemod.entities.EntityDragonBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Faithful 1.7.10 port of I&F GuiDragon.
 *
 * Texture: examplemod:textures/gui/dragon.png (same name as I&F, different domain)
 * ySize = 214 (matches I&F exactly)
 *
 * drawEntityOnScreen mirrors I&F exactly:
 *   - Divides scale by dragon's getRenderSize()/3 so all sizes look the same
 *   - Uses 135/-135 rotation trick for standard item lighting angle
 *   - Uses RenderManager.instance (1.7.10 singleton) instead of 1.12 getDereferenced RenderManager
 *   - GlStateManager → GL11/GL12/OpenGlHelper calls
 */
@SideOnly(Side.CLIENT)
public class GuiDragon extends GuiContainer {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("examplemod", "textures/GUI/dragon.png");

    private final EntityDragonBase dragon;
    private float mousePosX;
    private float mousePosY;

    public GuiDragon(IInventory playerInv, EntityDragonBase dragon) {
        super(new ContainerDragon(dragon, Minecraft.getMinecraft().thePlayer));
        this.dragon = dragon;
        this.allowUserInput = false;
        this.ySize = 214;
    }

    /**
     * Faithful port of I&F GuiDragon.drawEntityOnScreen().
     * Key addition vs generic GuiHippogryph: divides GL scale by (getRenderSize()/3)
     * so the dragon portrait is always the same visual size regardless of dragon stage.
     */
    public static void drawEntityOnScreen(int posX, int posY, int scale,
                                          float mouseX, float mouseY,
                                          EntityDragonBase entity) {
        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glPushMatrix();
        GL11.glTranslatef(posX, posY, 50.0F);
        GL11.glScalef(-scale, scale, scale);

        // I&F: divide by dragonscale so all dragon stages render at the same display size
        float dragonScale = entity.getRenderSize() / 3F;
        GL11.glScalef(1F / dragonScale, 1F / dragonScale, 1F / dragonScale);

        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);

        float prevYawOffset    = entity.renderYawOffset;
        float prevYaw          = entity.rotationYaw;
        float prevPitch        = entity.rotationPitch;
        float prevYawHead      = entity.rotationYawHead;
        float prevPrevYawHead  = entity.prevRotationYawHead;

        GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-((float) Math.atan(mouseY / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);

        entity.renderYawOffset    = (float) Math.atan(mouseX / 40.0F) * 20.0F;
        entity.rotationYaw        = (float) Math.atan(mouseX / 40.0F) * 40.0F;
        entity.rotationPitch      = -((float) Math.atan(mouseY / 40.0F)) * 20.0F;
        entity.rotationYawHead    = entity.rotationYaw;
        entity.prevRotationYawHead = entity.rotationYaw;

        GL11.glTranslatef(0.0F, entity.yOffset, 0.0F);
        RenderManager.instance.playerViewY = 180.0F;
        RenderManager.instance.renderEntityWithPosYaw(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F);

        entity.renderYawOffset    = prevYawOffset;
        entity.rotationYaw        = prevYaw;
        entity.rotationPitch      = prevPitch;
        entity.rotationYawHead    = prevYawHead;
        entity.prevRotationYawHead = prevPrevYawHead;

        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        // Dragon name centred at top — mirrors I&F
        String name = dragon.hasCustomNameTag() ? dragon.getCustomNameTag() : dragon.getCommandSenderName();
        this.fontRendererObj.drawString(name,
                this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 0x404040);

        // Stats panel — mirrors I&F label strings (no I18n dependency)
        int sx = this.xSize / 2;
        int y = 75;
        String nameTag = dragon.hasCustomNameTag() ? "Name: " + dragon.getCustomNameTag() : "Unnamed";
        drawCentred(nameTag, sx, y, 0xFFFFFF);
        drawCentred("Health: " + (int)dragon.getHealth() + "/" + (int)dragon.getMaxHealth(),
                sx, y += 9, 0xFFFFFF);
        drawCentred("Gender: " + (dragon.isMale() ? "Male" : "Female"), sx, y += 9, 0xFFFFFF);
        drawCentred("Hunger: " + dragon.getHunger() + "/100", sx, y += 9, 0xFFFFFF);
        drawCentred("Stage " + dragon.getDragonStage() + "  |  Day " + dragon.getAgeInDays(),
                sx, y += 9, 0xFFFFFF);
        String owner = dragon.getOwner() != null ? "Owner: " + dragon.getOwner().getCommandSenderName()
                : "Untamed";
        drawCentred(owner, sx, y + 9, 0xFFFFFF);
    }

    private void drawCentred(String text, int cx, int y, int colour) {
        this.fontRendererObj.drawString(text,
                cx - this.fontRendererObj.getStringWidth(text) / 2, y, colour);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int k = (this.width  - this.xSize) / 2;
        int l = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);

        // Dragon portrait — I&F: posX = k+88, posY = l + flyProgress*0.5 + 55, scale 23
        // mouseX/Y offsets mirror I&F: (k+51 - mousePosx) and (l+75-50 - mousePosY)
        drawEntityOnScreen(
                k + 88,
                l + (int)(0.5F * dragon.flyProgress) + 55,
                23,
                k + 51 - this.mousePosX,
                l + 25 - this.mousePosY,
                this.dragon);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.mousePosX = mouseX;
        this.mousePosY = mouseY;
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        // Slot hover tooltips shown automatically by super.drawScreen()
    }
}
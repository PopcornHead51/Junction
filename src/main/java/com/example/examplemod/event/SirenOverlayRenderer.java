package com.example.examplemod.event;

import com.example.examplemod.particle.SirenParticle;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.entity.player.EntityPlayer;
import com.example.examplemod.entities.EntitySiren;

import java.util.List;

@SideOnly(Side.CLIENT)
public class SirenOverlayRenderer {

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        // Only render during the HUD phase
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();

        // Get the closest Siren entity
        EntitySiren sirenEntity = getClosestSiren(mc);

        if (sirenEntity == null) {
            return;  // No Siren nearby, no need to render overlay
        }

        // Set the range for detecting nearby players (in blocks)
        double range = 40.0D;

        // Create an AxisAlignedBB around the Siren, similar to EntitySiren's range detection
        AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                sirenEntity.posX - range, sirenEntity.posY - range, sirenEntity.posZ - range,
                sirenEntity.posX + range, sirenEntity.posY + range, sirenEntity.posZ + range
        );

        // Get all entities within this bounding box
        List<EntityPlayer> entities = mc.theWorld.getEntitiesWithinAABB(EntityPlayer.class, aabb);


        // Loop through all nearby players and check if the player is affected by the Siren
        for (EntityPlayer entity : entities) {
            if (sirenEntity.isActuallySinging()  && entity == mc.thePlayer && !isWearingEarplugs(entity) && !entity.capabilities.isCreativeMode) {
                // Debug: Confirm the method is working

                // Proceed with drawing the overlay (only if conditions are met)
                drawSirenOverlay();

                // Trigger the particle effect for the player in range
                if (sirenEntity.isActuallySinging() && entity == mc.thePlayer && sirenEntity.ticksExisted % 75 == 0) {
                    mc.effectRenderer.addEffect(new SirenParticle(mc.theWorld, entity.posX, entity.posY, entity.posZ, (EntityClientPlayerMP) entity));
                }

                break;  // Only apply overlay once
            }


        }
    }

    // Method to draw the overlay when a player is affected
    private void drawSirenOverlay() {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution res = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int w = res.getScaledWidth();
        int h = res.getScaledHeight();

        // ---- BEGIN GL SETUP ----
        GL11.glPushMatrix();

        // Disable depth test and depth mask to make sure the overlay is drawn on top
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);

        // Disable textures; we only want a solid color for this overlay
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        // Enable blending for transparency
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        // Set the color to pink with 50% alpha (128/255)
        GL11.glColor4f(
                1.0f,   // Red   = 255/255
                0.4f,   // Green = 0/255
                0.6f,   // Blue  = 255/255
                0.2f    // Alpha = 128/255 (50% transparency)
        );
        // ---- END GL SETUP ----

        // Draw a full-screen quad to overlay the transparent color
        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        tess.addVertex(0,    h, 0.0D);
        tess.addVertex(w,    h, 0.0D);
        tess.addVertex(w,    0, 0.0D);
        tess.addVertex(0,    0, 0.0D);
        tess.draw();

        // ---- RESTORE GL STATE ----
        // Disable blending and restore the texture state
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_TEXTURE_2D);

        GL11.glDepthMask(true);  // Re-enable depth writing
        GL11.glEnable(GL11.GL_DEPTH_TEST);  // Re-enable depth testing

        GL11.glPopMatrix();
    }

    // Find the closest Siren entity to the player
    private EntitySiren getClosestSiren(Minecraft mc) {
        // Get all entities of type EntitySiren
        for (Object obj : mc.theWorld.loadedEntityList) {
            if (obj instanceof EntitySiren) {
                EntitySiren siren = (EntitySiren) obj;
                // If the Siren entity is close enough to the player
                double distance = mc.thePlayer.getDistanceToEntity(siren);
                if (distance <= 60.0D) {  // Check if the Siren is within range (60 blocks)
                    return siren;  // Return the closest Siren
                }
            }
        }
        return null;  // No Siren found
    }

    // Placeholder method to check if the player is wearing earplugs (adjust as needed)
    private boolean isWearingEarplugs(EntityPlayer player) {
        // Implement your earplug check logic here if needed
        return false;  // Returning false for now
    }
}

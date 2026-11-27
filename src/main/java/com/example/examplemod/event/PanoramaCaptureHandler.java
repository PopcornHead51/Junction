package com.example.examplemod.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ScreenShotHelper;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class PanoramaCaptureHandler {

    private static boolean capturing = false;
    private static int tickDelay = 0;
    private static int index = 0;

    private static float originalFov;
    private static boolean originalHideGui;

    private static final int DELAY_TICKS = 15;

    private static final float[][] ROTATIONS = {
            {0f, 0f},     // Front
            {90f, 0f},    // Right
            {180f, 0f},   // Back
            {270f, 0f},   // Left
            {0f, -90f},   // Down
            {0f, 90f}     // Up
    };

    /* ========================================= */
    /*                 START                     */
    /* ========================================= */

    public static void start() {
        if (capturing) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        originalFov = mc.gameSettings.fovSetting;
        originalHideGui = mc.gameSettings.hideGUI;

        mc.gameSettings.fovSetting = 90F;
        mc.gameSettings.hideGUI = true;

        capturing = true;
        tickDelay = 0;
        index = 0;

        mc.thePlayer.addChatMessage(
                new ChatComponentText("§aStarting panorama capture...")
        );
    }

    /* ========================================= */
    /*                 TICK                      */
    /* ========================================= */

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!capturing) return;
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        if (player == null) return;

        tickDelay++;
        if (tickDelay < DELAY_TICKS) return;
        tickDelay = 0;

        if (index >= ROTATIONS.length) {
            finish(mc);
            return;
        }

        // Freeze motion
        player.motionX = 0;
        player.motionY = 0;
        player.motionZ = 0;

        // Apply rotation
        player.rotationYaw = ROTATIONS[index][0];
        player.rotationPitch = ROTATIONS[index][1];

        // Force full render
        mc.entityRenderer.updateCameraAndRender(1.0F);

        takeAndCropScreenshot(mc, index);

        player.addChatMessage(
                new ChatComponentText("Captured panorama_" + index)
        );

        index++;
    }

    /* ========================================= */
    /*            SCREENSHOT + CROP              */
    /* ========================================= */

    private static void takeAndCropScreenshot(Minecraft mc, int num) {

        File screenshotsDir = new File(mc.mcDataDir, "screenshots");
        if (!screenshotsDir.exists()) screenshotsDir.mkdirs();

        // Take raw screenshot using Minecraft's internal pipeline
        ScreenShotHelper.saveScreenshot(
                screenshotsDir,
                mc.displayWidth,
                mc.displayHeight,
                mc.getFramebuffer()
        );

        try {

            // Find newest screenshot file
            File newest = null;
            long newestTime = Long.MIN_VALUE;

            for (File f : screenshotsDir.listFiles()) {
                if (!f.getName().endsWith(".png")) continue;
                if (f.lastModified() > newestTime) {
                    newestTime = f.lastModified();
                    newest = f;
                }
            }

            if (newest == null) return;

            BufferedImage full = ImageIO.read(newest);

            int squareSize = Math.min(full.getWidth(), full.getHeight());
            int xOffset = (full.getWidth() - squareSize) / 2;
            int yOffset = (full.getHeight() - squareSize) / 2;

            BufferedImage cropped = full.getSubimage(
                    xOffset,
                    yOffset,
                    squareSize,
                    squareSize
            );

            // 🔥 Fix cube orientation for top and bottom faces
            if (num == 4 || num == 5) {
                cropped = rotate180(cropped);
            }

            File panoramaFile = new File(screenshotsDir, "panorama_" + num + ".png");
            ImageIO.write(cropped, "png", panoramaFile);

            // Delete original raw screenshot
            newest.delete();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ========================================= */
    /*             ROTATE 180° FIX               */
    /* ========================================= */

    private static BufferedImage rotate180(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out.setRGB(w - 1 - x, h - 1 - y, img.getRGB(x, y));
            }
        }

        return out;
    }

    /* ========================================= */
    /*                FINISH                     */
    /* ========================================= */

    private static void finish(Minecraft mc) {

        mc.gameSettings.fovSetting = originalFov;
        mc.gameSettings.hideGUI = originalHideGui;

        capturing = false;

        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(
                    new ChatComponentText("§aPanorama complete!")
            );
        }
    }
}
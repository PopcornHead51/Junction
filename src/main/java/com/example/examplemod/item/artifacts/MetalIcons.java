package com.example.examplemod.item.artifacts;

import com.draco18s.artifacts.api.ArtifactsAPI;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Grayscale copies of every Artifacts icon, made while textures load, so they can be tinted in a metal's color.
 * Tinting the originals doesn't work because they are already colored (a gold ring tinted blue comes out green).
 */
@SideOnly(Side.CLIENT)
public class MetalIcons {

    /** Artifacts icon name, e.g. "sword1", to its grayscale copy. */
    private static final Map<String, IIcon> ICONS = new HashMap<String, IIcon>();

    /** Call from an item's registerIcons, which also runs again whenever resources are reloaded. */
    static void register(IIconRegister register) {
        ICONS.clear();
        if (!(register instanceof TextureMap)) return;

        // Our item may come before Artifacts' own, so make sure its icons exist. Doing this twice is harmless.
        ArtifactsAPI.itemicons.registerIcons(register);

        for (Object o : ArtifactsAPI.itemicons.icons.entrySet()) {
            Map.Entry entry = (Map.Entry) o;
            String key = (String) entry.getKey();
            if (key.startsWith("overlay_") || key.equals("radar")) continue;

            ICONS.put(key, registerGrayscale(register, "junction:metal_" + key, ((IIcon) entry.getValue()).getIconName()));
        }
    }

    /** Registers a grayscale copy of an item icon under a new name. */
    static IIcon registerGrayscale(IIconRegister register, String name, String sourceIcon) {
        if (!(register instanceof TextureMap)) return register.registerIcon(sourceIcon);
        TextureMap map = (TextureMap) register;
        map.setTextureEntry(name, new GrayscaleSprite(name, sourceIcon));
        return map.getTextureExtry(name); // sic, Forge's spelling
    }

    /** The grayscale copy for an artifact's "icon" tag, or null if there is none. */
    static IIcon get(String icon) {
        return ICONS.get(icon.toLowerCase());
    }

    private static class GrayscaleSprite extends TextureAtlasSprite {
        private final ResourceLocation source;

        GrayscaleSprite(String name, String sourceIcon) {
            super(name);
            ResourceLocation icon = new ResourceLocation(sourceIcon);
            source = new ResourceLocation(icon.getResourceDomain(), "textures/items/" + icon.getResourcePath() + ".png");
        }

        @Override
        public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
            return true;
        }

        @Override
        public boolean load(IResourceManager manager, ResourceLocation location) {
            BufferedImage image;
            try {
                InputStream in = manager.getResource(source).getInputStream();
                try {
                    image = toGrayscale(ImageIO.read(in));
                } finally {
                    in.close();
                }
            } catch (IOException e) {
                FMLLog.warning("[Junction] Could not read artifact icon %s", source);
                image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            }
            BufferedImage[] mipmaps = new BufferedImage[1 + Minecraft.getMinecraft().gameSettings.mipmapLevels];
            mipmaps[0] = image;
            loadSprite(mipmaps, null, false);
            return false; // false adds the icon to the texture sheet, whatever Forge's javadoc says
        }
    }

    /** Gray version of the first (square) frame, scaled so its brightest pixel is white and the tint stays vivid. */
    static BufferedImage toGrayscale(BufferedImage source) {
        int size = Math.min(source.getWidth(), source.getHeight());
        int brightest = 1;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = source.getRGB(x, y);
                if (argb >>> 24 != 0) brightest = Math.max(brightest, lightness(argb));
            }
        }

        BufferedImage gray = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = source.getRGB(x, y);
                if (argb >>> 24 == 0) continue;
                // The power lifts the midtones, otherwise dark metals turn nearly black
                int value = (int) (255 * Math.pow(lightness(argb) / (double) brightest, 0.7));
                gray.setRGB(x, y, argb & 0xFF000000 | value << 16 | value << 8 | value);
            }
        }
        return gray;
    }

    private static int lightness(int argb) {
        int r = argb >> 16 & 255;
        int g = argb >> 8 & 255;
        int b = argb & 255;
        return (Math.max(r, Math.max(g, b)) + Math.min(r, Math.min(g, b))) / 2;
    }
}

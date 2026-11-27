package com.example.examplemod.Rendering;

import com.example.examplemod.entities.EntityDragonBase;
import com.example.examplemod.entities.DragonType;
import com.example.examplemod.enums.EnumDragonTextures;
import com.google.common.collect.Maps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 1.7.10 port of I&F LayerDragonArmor.
 *
 * The dragon armor layer works by re-rendering the dragon's own main model
 * with a layered armor texture overlaid on top — no separate geometry.
 * This matches I&F exactly: LayerDragonArmor calls
 *   this.render.getMainModel().render(dragon, ...)
 * after binding the layered texture built from the equipped armor slots.
 *
 * dragonInventory slots: 0=saddle, 1=head, 2=neck, 3=body, 4=tail
 */
public class RenderDragonArmor {

    private static final Map<String, ResourceLocation> ARMOR_CACHE = Maps.newHashMap();

    /**
     * Called from RenderDragonBase#doRender after the main model is rendered.
     * @param model  the dragon's own main model — the same one already rendered
     */
    public static void render(ModelBase model,
                              EntityDragonBase dragon,
                              float limbSwing, float limbSwingAmount,
                              float ageInTicks, float netHeadYaw,
                              float headPitch, float scale) {

        if (dragon.dragonInventory == null) return;

        // dragonInventory: 0=saddle, 1=head, 2=neck, 3=body, 4=tail
        int armorHead = dragon.getArmorOrdinal(dragon.dragonInventory.getStackInSlot(1));
        int armorNeck = dragon.getArmorOrdinal(dragon.dragonInventory.getStackInSlot(2));
        int armorBody = dragon.getArmorOrdinal(dragon.dragonInventory.getStackInSlot(3));
        int armorTail = dragon.getArmorOrdinal(dragon.dragonInventory.getStackInSlot(4));

        if (armorHead == 0 && armorNeck == 0 && armorBody == 0 && armorTail == 0) return;

        String key = dragon.dragonType.getName()
                + "|" + armorHead + "|" + armorNeck + "|" + armorBody + "|" + armorTail;
        ResourceLocation texture = ARMOR_CACHE.get(key);

        if (texture == null) {
            List<String> layers = new ArrayList<>();
            layers.add(getArmorTex(dragon, 4)); // head
            layers.add(getArmorTex(dragon, 3)); // neck
            layers.add(getArmorTex(dragon, 2)); // body
            layers.add(getArmorTex(dragon, 1)); // tail

            texture = new ResourceLocation("examplemod:dragon_armor_" + key.replace("|", "_"));
            Minecraft.getMinecraft().getTextureManager()
                    .loadTexture(texture, new LayeredTexture(layers.toArray(new String[0])));
            ARMOR_CACHE.put(key, texture);
        }

        // Re-render the dragon's own model with the armor texture — identical to
        // I&F LayerDragonArmor: this.render.getMainModel().render(dragon, ...)
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.render(dragon, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GL11.glPopAttrib();
    }

    private static String getArmorTex(EntityDragonBase dragon, int invOrdinal) {
        EnumDragonTextures.Armor armor = EnumDragonTextures.Armor.getArmorForDragon(dragon, invOrdinal);
        if (dragon.dragonType == DragonType.FIRE) return armor.FIRETEXTURE.toString();
        if (dragon.dragonType == DragonType.ICE)  return armor.ICETEXTURE.toString();
        return armor.LIGHTNINGTEXTURE.toString();
    }

    public static void clearCache(String key) { ARMOR_CACHE.remove(key); }
}
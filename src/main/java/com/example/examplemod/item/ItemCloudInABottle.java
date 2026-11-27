package com.example.examplemod.item;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import baubles.api.BaubleType;
import com.example.examplemod.Rendering.armor.ModelBottledCloud;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class ItemCloudInABottle extends Item implements IBaubleExpanded {

    // The vertical boost given on double jump. Adjust as desired.
    private final double jumpBoost = 0.5;
    boolean wait;
    @SideOnly(Side.CLIENT)
    private static final ResourceLocation TEXTURE = new ResourceLocation("examplemod:textures/models/armor/bottled_cloud.png");

    @SideOnly(Side.CLIENT)
    private static final ModelBottledCloud MODEL = new ModelBottledCloud();


    public ItemCloudInABottle() {
        super();
        this.maxStackSize = 1;
        setUnlocalizedName("cloudInABottle");
        setTextureName("examplemod:bottled_cloud");
        // Optionally, set the texture name or creative tab here.
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("Allows the Wearer to Double-Jump");
        super.addInformation(stack,player,tooltip,false);
    }

    /**
     * For IBaubleExpanded, getBaubleType returns null and getBaubleTypes() defines the slot(s).
     */
    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return null;
    }

    /**
     * Tells Baubles Expanded to place this item in a slot named "amulet" (adjust if needed).
     */
    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[] {BaubleExpandedSlots.charmType};
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        World world = player.worldObj;
        NBTTagCompound tag = player.getEntityData();

        Minecraft mc = Minecraft.getMinecraft();
        boolean isGuiOpen = mc.currentScreen != null;
        boolean isJumpPressed = !isGuiOpen && Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode());

        // When the player is on the ground, reset the double jump flag and the airborne flag.
        if (player.onGround) {
            resetDoubleJump(player);
            tag.setBoolean("hasLeftGround", false);
            if (isJumpPressed) {
                wait = true;
            }

        } else {
            if (!isJumpPressed) {
                wait = false;
            }
            // Mark that the player has left the ground (airborne for at least one tick).
            if (!tag.getBoolean("hasLeftGround")) {
                tag.setBoolean("hasLeftGround", true);
            }
            // Process double jump only if the jump key is pressed,
            // the player has been airborne (hasLeftGround is true), and hasn't used the double jump.
            if (isJumpPressed && !wait) {
                if (tag.getBoolean("hasLeftGround") && !hasDoubleJumped(player)) {
                    // Apply the upward boost.
                    player.motionY = jumpBoost;
                    player.fallDistance = 0;
                    player.worldObj.playSound(player.posX, player.posY, player.posZ, "examplemod:Cloud", 1, 1, false);

                    // Spawn several cloud-like particles beneath the player.
                    for (int i = 0; i < 10; i++) {
                        double offsetX = (world.rand.nextDouble() - 0.5) * 0.2;
                        double offsetY = -0.1;
                        double offsetZ = (world.rand.nextDouble() - 0.5) * 0.2;
                        world.spawnParticle("cloud",
                                player.posX,
                                player.posY - 1.0,
                                player.posZ,
                                offsetX,
                                offsetY,
                                offsetZ);
                    }
                    // Mark that the player has used their double jump.
                    setDoubleJumped(player);
                }
            }
        }
    }

    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase entity) {
        // Optional: behavior on equip.
    }

    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {
        // Optional: behavior on unequip.
    }

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    // ----------------------
    // Helper methods for tracking double jump status.
    // ----------------------
    private boolean hasDoubleJumped(EntityPlayer player) {
        NBTTagCompound tag = player.getEntityData();
        return tag.getBoolean("doubleJumped");
    }

    private void setDoubleJumped(EntityPlayer player) {
        NBTTagCompound tag = player.getEntityData();
        tag.setBoolean("doubleJumped", true);
    }

    private void resetDoubleJump(EntityPlayer player) {
        player.getEntityData().setBoolean("doubleJumped", false);
    }

    @SideOnly(Side.CLIENT)
    public void renderBauble(ItemStack stack, EntityPlayer player, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(TEXTURE);

        GL11.glPushMatrix();

        // Move to chest height (slightly behind front)
        GL11.glRotatef(-player.renderYawOffset, 0.0F, 1.0F, 0.0F);
//        GL11.glTranslatef(0.0F, -player.height + 1.6F, 0F);
        GL11.glScalef(1.0F / 16.0F, -1.0F / 16.0F, -1.0F / 16.0F);
//        GL11.glScalef(0.5F, 0.5F, 0.5F); // compact it down
//        GL11.glTranslatef(0.0F, 4.5F, 3.5F); // position on front hip/charm area

        MODEL.render(player, partialTicks, 0, 0, 0, 0, 1.0F);

        GL11.glPopMatrix();
    }


}
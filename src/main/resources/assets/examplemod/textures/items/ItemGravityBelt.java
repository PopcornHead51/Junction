package assets.examplemod.textures.items;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import baubles.api.BaubleType;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class ItemGravityBelt extends Item implements IBaubleExpanded {

    // The vertical boost given on double jump. Adjust as desired.
    private final double jumpBoost = 0.5;
    boolean wait;

    public ItemGravityBelt() {
        super();
        this.maxStackSize = 1;
        setUnlocalizedName("gravityBelt");
        setTextureName("examplemod:gravity_belt");
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("Allows the Wearer to Move Freely in Water");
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
        return new String[] {BaubleExpandedSlots.beltType};
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {

        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;
        World world = player.worldObj;

        if (player.isInWater()) {
            player.fallDistance = 0.0F;

            Minecraft mc = Minecraft.getMinecraft();
            boolean isGuiOpen = mc.currentScreen != null;

            // Input state — ignore all key input while a menu is open
            boolean isJumping = !isGuiOpen && Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode());
            boolean standingOnBlock = isTouchingSolidBlock(player, world);

            // Allow a land-like jump if standing on block
            if (isJumping && standingOnBlock && player.motionY <= 0.0D) {
                player.motionY = 0.62D;
            }

            // Apply gravity regardless
            player.motionY -= 0.08D;
            player.motionY *= 0.98D;

            // If holding jump but not grounded, remove only excess upward momentum caused by swimming
            if (isJumping && !standingOnBlock && player.motionY > 0.62D) {
                // Preserve the jump, cancel vanilla swim acceleration
                player.motionY = 0.62D;
            }

            // WASD movement underwater — skipped entirely if a GUI is open
            if (!isGuiOpen) {
                double xDir = 0.0;
                double zDir = 0.0;
                float yaw = player.rotationYaw;

                if (Keyboard.isKeyDown(Keyboard.KEY_W)) {
                    xDir -= Math.sin(Math.toRadians(yaw));
                    zDir += Math.cos(Math.toRadians(yaw));
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_S)) {
                    xDir += Math.sin(Math.toRadians(yaw));
                    zDir -= Math.cos(Math.toRadians(yaw));
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_A)) {
                    xDir -= Math.sin(Math.toRadians(yaw - 90));
                    zDir += Math.cos(Math.toRadians(yaw - 90));
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_D)) {
                    xDir -= Math.sin(Math.toRadians(yaw + 90));
                    zDir += Math.cos(Math.toRadians(yaw + 90));
                }

                double magnitude = Math.sqrt(xDir * xDir + zDir * zDir);
                if (magnitude > 0) {
                    xDir /= magnitude;
                    zDir /= magnitude;

                    double speed = player.isSprinting() ? 0.15D : 0.08D;
                    player.motionX += xDir * speed;
                    player.motionZ += zDir * speed;

                    double horSpeed = Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ);
                    double maxSpeed = player.isSprinting() ? 0.35D : 0.22D;
                    if (horSpeed > maxSpeed) {
                        double scale = maxSpeed / horSpeed;
                        player.motionX *= scale;
                        player.motionZ *= scale;
                    }
                }
            }
        }
    }

    private boolean isTouchingSolidBlock(EntityPlayer player, World world) {
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.boundingBox.minY - 0.01);
        int z = MathHelper.floor_double(player.posZ);
        Block block = world.getBlock(x, y, z);
        return !block.isAir(world, x, y, z) && block.getMaterial().isSolid();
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

}
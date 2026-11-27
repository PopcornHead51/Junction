package com.example.examplemod.item;

import com.example.examplemod.entities.ai.StatueCreator;
import com.example.examplemod.entities.util.IsImmune;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

public class ItemGorgonHead extends Item {

    public ItemGorgonHead() {
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setUnlocalizedName("gorgon_head");
        this.maxStackSize = 1;
    }

    @Override
    public void onCreated(ItemStack itemStack, World world, EntityPlayer player) {
        if (itemStack.getTagCompound() == null) {
            itemStack.setTagCompound(new NBTTagCompound());
        }
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    /**
     * When the player releases the gorgon head after charging, perform a
     * ray-trace to find a target. If the target is generally facing the player,
     * spawn an EntityStoneStatue at its position and kill it.
     */
    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int itemInUseCount) {
        if (world.isRemote) return; // statue spawning is server-side only

        double dist = 32D;
        Vec3 vecStart = Vec3.createVectorHelper(
                player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 lookVec = player.getLook(1.0F);
        Vec3 vecEnd   = vecStart.addVector(
                lookVec.xCoord * dist, lookVec.yCoord * dist, lookVec.zCoord * dist);

        AxisAlignedBB aabb = player.boundingBox.expand(dist, dist, dist);
        List<Entity> entityList = world.getEntitiesWithinAABBExcludingEntity(player, aabb);

        double closestDistance = dist;
        Entity pointedEntity  = null;

        for (Entity entity : entityList) {
            boolean skip = false;
            if (entity instanceof EntityLiving) {
                if (((EntityLiving) entity).isPotionActive(Potion.blindness)) skip = true;
            }
            if (IsImmune.toStone(entity)) skip = true;

            if (!skip && entity.canBeCollidedWith()
                    && (entity instanceof EntityPlayer || entity instanceof EntityLiving)) {
                AxisAlignedBB entityBB = entity.boundingBox.expand(
                        entity.getCollisionBorderSize(),
                        entity.getCollisionBorderSize(),
                        entity.getCollisionBorderSize());
                MovingObjectPosition mop = entityBB.calculateIntercept(vecStart, vecEnd);
                if (entityBB.isVecInside(vecStart)) {
                    if (closestDistance >= 0.0D) {
                        pointedEntity   = entity;
                        closestDistance = 0.0D;
                    }
                } else if (mop != null) {
                    double d = vecStart.distanceTo(mop.hitVec);
                    if (d < closestDistance || closestDistance == 0.0D) {
                        pointedEntity   = entity;
                        closestDistance = d;
                    }
                }
            }
        }

        if (pointedEntity instanceof EntityLivingBase) {
            EntityLivingBase target = (EntityLivingBase) pointedEntity;

            // Facing check: target must be looking roughly toward the player
            double dx = player.posX - target.posX;
            double dz = player.posZ - target.posZ;
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

            boolean facingCheckPasses = false;
            if (horizontalDistance < 0.5) {
                // Directly above/below — pass automatically
                facingCheckPasses = true;
            } else {
                float yawRadians  = (float) Math.toRadians(target.rotationYaw);
                Vec3 targetFacing = Vec3.createVectorHelper(
                        -MathHelper.sin(yawRadians), 0, MathHelper.cos(yawRadians)).normalize();
                Vec3 targetToPlayer = Vec3.createVectorHelper(dx, 0, dz).normalize();
                double dot = targetFacing.dotProduct(targetToPlayer);
                // 0.3 ≈ within a 72° cone
                facingCheckPasses = dot >= 0.3;
            }

            if (!facingCheckPasses) {
                player.addChatMessage(new ChatComponentText(
                        I18n.format("message.statuePlacement.notFacing")));
                stack.setItemDamage(0);
                return;
            }

            // Snap the target to face the player
            float newYaw = (float) (Math.atan2(dx, dz) * (180D / Math.PI));
            target.rotationYaw     = newYaw;
            target.rotationYawHead = newYaw;

            // Spawn EntityStoneStatue and kill the target
            StatueCreator creator = new StatueCreator(target);
            if (creator.isSuccess()) {
                player.playSound("examplemod:GORGON_TURN_STONE", 1.0F, 1.0F);
                if (!player.capabilities.isCreativeMode) {
                    stack.stackSize--;
                }
            } else {
                player.addChatMessage(new ChatComponentText(
                        I18n.format("message.statuePlacement.failed")));
            }
        }

        stack.setItemDamage(0);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            int useTime = this.getMaxItemUseDuration(stack) - player.getItemInUseCount();
            if (useTime > 20 && stack.getItemDamage() == 0) {
                stack.setItemDamage(1);
            }
        }
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(StatCollector.translateToLocal("item.iceandfire.legendary_weapon.desc"));
    }
}
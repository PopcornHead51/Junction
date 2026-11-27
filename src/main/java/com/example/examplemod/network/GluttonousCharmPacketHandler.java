//package com.example.examplemod.network;
//
//import cpw.mods.fml.common.network.simpleimpl.IMessage;
//import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
//import cpw.mods.fml.common.network.simpleimpl.MessageContext;
//import net.minecraft.entity.player.EntityPlayerMP;
//import net.minecraft.item.ItemFood;
//import net.minecraft.item.ItemStack;
//import net.minecraft.world.World;
//import com.example.examplemod.event.GluttonousCharmEventHandler;
//
//public class GluttonousCharmPacketHandler implements IMessageHandler<GluttonousCharmPacket, IMessage> {
//
//    @Override
//    public IMessage onMessage(GluttonousCharmPacket message, MessageContext ctx) {
//        // Execute on the main server thread
//        EntityPlayerMP player = ctx.getServerHandler().playerEntity;
//        World world = player.worldObj;
//        // Double-check that the player is wearing the Gluttonous Charm
//        if (GluttonousCharmEventHandler.isWearingEdibleBauble(player)) {
//            ItemStack held = player.getHeldItem();
//            if (held != null && held.getItem() instanceof ItemFood) {
//                ItemFood food = (ItemFood) held.getItem();
//                // Only simulate consumption if the player is not allowed to eat normally
//                if (!player.canEat(false)) {
//                    player.setItemInUse(held, food.getMaxItemUseDuration(held));
//                    if (!player.capabilities.isCreativeMode) {
//                        held.stackSize--;
//                        if (held.stackSize <= 0) {
//                            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
//                        }
//                    }
//                    // Play the burp sound and swing the item to simulate eating
//                    world.playSoundAtEntity(player, "random.burp", 1.0F, 1.0F);
//                    player.swingItem();
//                }
//            }
//        }
//        return null;
//    }
//}

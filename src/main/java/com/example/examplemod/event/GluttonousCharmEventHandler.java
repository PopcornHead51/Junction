//package com.example.examplemod.event;
//
//import baubles.api.BaublesApi;
//import com.example.examplemod.item.ItemGluttonousCharm;
//import cpw.mods.fml.common.eventhandler.SubscribeEvent;
//import cpw.mods.fml.common.gameevent.TickEvent;
//import cpw.mods.fml.relauncher.Side;
//import cpw.mods.fml.relauncher.SideOnly;
//import com.example.examplemod.network.GluttonousCharmPacket;
//import com.example.examplemod.packed.ExampleMod; // Your main mod class containing the network wrapper
//import net.minecraft.client.Minecraft;
//import net.minecraft.entity.player.EntityPlayer;
//import org.lwjgl.input.Mouse;
//
//public class GluttonousCharmEventHandler {
//
//    // Counter to manage repeated actions while button is held.
//    private int holdTickCounter = 0;
//    // Number of ticks to wait between sending packets (adjust as needed)
//    private static final int TICKS_BETWEEN_ACTIONS = 10;
//
//    /**
//     * Called every tick on the client for the local player.
//     * It polls the right mouse button and, if held long enough, sends a packet
//     * to the server to simulate food consumption.
//     */
//    @SideOnly(Side.CLIENT)
//    @SubscribeEvent
//    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
//        // Ensure this runs only on the client side for the local player.
//        if (event.side != Side.CLIENT) return;
//        EntityPlayer player = event.player;
//        if (player != Minecraft.getMinecraft().thePlayer) return;
//
//        // Poll the right mouse button (index 1 is right-click)
//        boolean isRightButtonDown = Mouse.isButtonDown(1);
//        if (isRightButtonDown) {
//            holdTickCounter++;
//            if (holdTickCounter >= TICKS_BETWEEN_ACTIONS) {
//                // If the player is wearing the edible bauble, send a packet to the server.
//                if (isWearingEdibleBauble(player)) {
//                    ExampleMod.network.sendToServer(new GluttonousCharmPacket());
//                }
//                // Reset counter so it only fires at the defined interval
//                holdTickCounter = 0;
//            }
//        } else {
//            holdTickCounter = 0;
//        }
//    }
//
//    /**
//     * Checks whether the player is wearing the Gluttonous Charm in any bauble slot.
//     */
//    public static boolean isWearingEdibleBauble(EntityPlayer player) {
//        for (int i = 0; i < BaublesApi.getBaubles(player).getSizeInventory(); i++) {
//            if (BaublesApi.getBaubles(player).getStackInSlot(i) != null &&
//                    BaublesApi.getBaubles(player).getStackInSlot(i).getItem() instanceof ItemGluttonousCharm) {
//                return true;
//            }
//        }
//        return false;
//    }
//}

package com.example.examplemod.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.world.World;

public class FluteHandler {

    @SubscribeEvent
  public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        System.out.println("IMAFAG");


        // Perform actions every tick (e.g., passify mobs)
        // Add your own logic here (e.g., apply passive effect)
    }
}

package com.example.examplemod.event;

import com.example.examplemod.dimension.TeleporterDepths;
import com.example.examplemod.dimension.TeleporterUpToVoid;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeeperDimensionHandler {
	public static Map<UUID, Boolean> voidFlag = new HashMap<UUID, Boolean>();
	public static Map<UUID, Integer> nearvoid_counter = new HashMap<UUID, Integer>();

	@SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		System.out.println("j");
    		try
        	{
				EntityPlayerMP player = (EntityPlayerMP)event.player;
				System.out.println("t");

				if(player.dimension == ExampleMod.dimensionIDAbyss && event.player.posY <= -8D)
	        	{
					System.out.println("k1");
	        		player.mcServer.getConfigurationManager().transferPlayerToDimension(player, 1, new TeleporterDepths(player.mcServer.worldServerForDimension(1)));
					player.timeUntilPortal = 60 ;
				}


	        	else{}
        	}
        	catch(ClassCastException e)
        	{
        		return; //not a player
        	}
    		try
        	{
				System.out.println('s');
	        	EntityPlayerMP player = (EntityPlayerMP)event.player;

				if(player.dimension == ExampleMod.dimensionIDAbyss && event.player.posY <= -8D)
				{
					System.out.println("k1");
					player.mcServer.getConfigurationManager().transferPlayerToDimension(player, 1, new TeleporterDepths(player.mcServer.worldServerForDimension(1)));
					player.timeUntilPortal = 60 ;
				}

	        	else{}
        	}
        	catch(ClassCastException e)
        	{
        		//do nothing, not a player
        	}
//    		try
//            {
//            EntityPlayerMP player = (EntityPlayerMP)event.player;
//            boolean voidFlag = ((DeeperDimensionHandler.voidFlag.get(player.getUniqueID()) != null) ? DeeperDimensionHandler.voidFlag.get(player.getUniqueID()) : false);
//
//            int nearvoid_counter = ((DeeperDimensionHandler.nearvoid_counter.get(player.getUniqueID()) != null) ? DeeperDimensionHandler.nearvoid_counter.get(player.getUniqueID()) : 0);
//			if(event.player.posY <= 240.0D && player.dimension == DeeperCaves.worldgen.nearVoidDimID)
//            {
//	    		if(!voidFlag)
//	    		{
//	    			if(nearvoid_counter == 200)
//	    			{
//	    				player.attackEntityFrom(DamageSource.outOfWorld, 0.5F);
//	    				nearvoid_counter = 0;
//						DeeperCaves.instance.nearvoid_counter.put(player.getUniqueID(), nearvoid_counter);
//	    			}
//	    			else
//	    			{
//	    				nearvoid_counter++;
//						DeeperCaves.instance.nearvoid_counter.put(player.getUniqueID(), nearvoid_counter);
//	    			}
//
//	    		}
//            }
//            }
//            catch(ClassCastException e)
//            {
//            	return; //not a player
//            }
//
    }
}

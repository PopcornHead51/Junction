package com.example.examplemod.message;

import com.example.examplemod.entities.EntitySiren;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;


/**
 * In 1.7.10 we implement IMessage and IMessageHandler in one class.
 * Register it via:
 *
 *   INSTANCE.registerMessage(MessageSirenSong.class, MessageSirenSong.class,
 *                            discriminator, Side.CLIENT);
 *   INSTANCE.registerMessage(MessageSirenSong.class, MessageSirenSong.class,
 *                            discriminator, Side.SERVER);
 */
public class MessageSirenSong implements IMessage, IMessageHandler<MessageSirenSong, IMessage> {

    private int sirenId;
    private boolean isSinging;

    public MessageSirenSong() {}

    public MessageSirenSong(int sirenId, boolean isSinging) {
        this.sirenId = sirenId;
        this.isSinging = isSinging;
    }

    // Serialize data to send
    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(sirenId);
        buf.writeBoolean(isSinging);
    }

    // Deserialize received data
    @Override
    public void fromBytes(ByteBuf buf) {
        this.sirenId   = buf.readInt();
        this.isSinging = buf.readBoolean();
    }

    /**
     * Called when this message is received.
     * We dispatch to client or server logic based on context.side.
     */
    @Override
    public IMessage onMessage(MessageSirenSong message, MessageContext ctx) {
        if (ctx.side == Side.CLIENT) {
            handleClient(message);
        } else {
            handleServer(message, ctx);
        }
        return null; // no response
    }

    @SideOnly(Side.CLIENT)
    private void handleClient(MessageSirenSong msg) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return;
        Entity e = mc.theWorld.getEntityByID(msg.sirenId);
        if (e instanceof EntitySiren) {
            ((EntitySiren) e).setSinging(msg.isSinging);
        }
    }

    private void handleServer(MessageSirenSong msg, MessageContext ctx) {
        EntityPlayerMP player = ctx.getServerHandler().playerEntity;
        if (player.worldObj == null) return;
        Entity e = player.worldObj.getEntityByID(msg.sirenId);
        if (e instanceof EntitySiren) {
            ((EntitySiren) e).setSinging(msg.isSinging);
        }
    }

    // ------------------------------------------------------------------------
    // Example of how you'd register this packet in your common proxy:
    // ------------------------------------------------------------------------
    //
    // public class CommonProxy {
    //     public static final SimpleNetworkWrapper NET = NetworkRegistry.INSTANCE
    //             .newSimpleChannel("iceandfire");
    //
    //     public void registerMessages() {
    //         NET.registerMessage(MessageSirenSong.class,
    //                             MessageSirenSong.class,
    //                             0, Side.CLIENT);
    //         NET.registerMessage(MessageSirenSong.class,
    //                             MessageSirenSong.class,
    //                             0, Side.SERVER);
    //     }
    // }
}

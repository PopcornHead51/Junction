package com.example.examplemod.event;

import com.example.examplemod.network.ModNetwork;
import com.example.examplemod.network.PlayerLevelPacket;
import com.example.examplemod.packed.ExampleMod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

public class PlayerLevelProperties implements IExtendedEntityProperties {

    public static final String ID = "player_dimension_progress";

    // Bit flags used for compact network sync. Order must stay stable.
    private static final int FLAG_CAVERNS = 1;
    private static final int FLAG_DEPTHS  = 2;
    private static final int FLAG_INFERNO = 4;
    private static final int FLAG_PIT     = 8;

    private final EntityPlayer player;

    private boolean visitedCaverns = false;
    private boolean visitedDepths  = false;
    private boolean visitedInferno = false;
    private boolean visitedPit     = false;

    public PlayerLevelProperties(EntityPlayer player) {
        this.player = player;
    }

    public static PlayerLevelProperties get(EntityPlayer player) {
        return (PlayerLevelProperties) player.getExtendedProperties(ID);
    }

    public static void register(EntityPlayer player) {
        player.registerExtendedProperties(ID, new PlayerLevelProperties(player));
    }

    // -------------------------
    //         LEVEL LOGIC
    // -------------------------
    public int getLevel() {
        if (visitedPit) return 4;
        if (visitedInferno) return 3;
        if (visitedDepths) return 2;
        if (visitedCaverns) return 1;
        return 0;
    }

    /**
     * Records a dimension visit. Only meaningful on the server; the client
     * receives the result via {@link #sync()}.
     *
     * @return true if this call actually changed anything
     */
    public boolean onEnterDimension(int dim) {
        int before = getFlags();

        if (dim == ExampleMod.dimensionIDVoid)    visitedCaverns = true;
        if (dim == ExampleMod.dimensionIDDepths)  visitedDepths  = true;
        if (dim == ExampleMod.dimensionIDInferno) visitedInferno = true;
        if (dim == ExampleMod.dimensionIDPit)     visitedPit     = true;

        return getFlags() != before;
    }

    // -------------------------
    //      FLAGS / COPYING
    // -------------------------
    public int getFlags() {
        int flags = 0;
        if (visitedCaverns) flags |= FLAG_CAVERNS;
        if (visitedDepths)  flags |= FLAG_DEPTHS;
        if (visitedInferno) flags |= FLAG_INFERNO;
        if (visitedPit)     flags |= FLAG_PIT;
        return flags;
    }

    public void setFlags(int flags) {
        visitedCaverns = (flags & FLAG_CAVERNS) != 0;
        visitedDepths  = (flags & FLAG_DEPTHS)  != 0;
        visitedInferno = (flags & FLAG_INFERNO) != 0;
        visitedPit     = (flags & FLAG_PIT)     != 0;
    }

    /**
     * Copies progression from a previous player entity. Called from
     * PlayerEvent.Clone, which fires on death-respawn and on returning
     * from the End -- both of which build a brand new EntityPlayerMP.
     */
    public void copyFrom(PlayerLevelProperties other) {
        if (other == null) return;
        setFlags(other.getFlags());
    }

    // -------------------------
    //           SYNC
    // -------------------------
    /** Server -> owning client. No-op anywhere else. */
    public void sync() {
        if (player instanceof EntityPlayerMP) {
            ModNetwork.INSTANCE.sendTo(new PlayerLevelPacket(getFlags()), (EntityPlayerMP) player);
        }
    }

    // -------------------------
    //         NBT SAVE/LOAD
    // -------------------------
    @Override
    public void saveNBTData(NBTTagCompound compound) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean("visitedCaverns", visitedCaverns);
        tag.setBoolean("visitedDepths",  visitedDepths);
        tag.setBoolean("visitedInferno", visitedInferno);
        tag.setBoolean("visitedPit",     visitedPit);
        compound.setTag(ID, tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound compound) {
        NBTTagCompound tag = compound.getCompoundTag(ID);
        visitedCaverns = tag.getBoolean("visitedCaverns");
        visitedDepths  = tag.getBoolean("visitedDepths");
        visitedInferno = tag.getBoolean("visitedInferno");
        visitedPit     = tag.getBoolean("visitedPit");
    }

    @Override
    public void init(Entity entity, World world) {}
}
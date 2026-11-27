package com.example.examplemod.event;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class WorldProgressionData extends WorldSavedData {

    public static final String ID = "examplemod_world_dimension_progress";

    private boolean visitedCaverns = false;
    private boolean visitedDepths = false;
    private boolean visitedInferno = false;
    private boolean visitedPit = false;

    public WorldProgressionData() {
        super(ID);
    }

    public WorldProgressionData(String name) {
        super(name);
    }

    /* -------------------------
       ACCESS
       ------------------------- */

    public static WorldProgressionData get(World world) {
        WorldProgressionData data =
                (WorldProgressionData) world.mapStorage.loadData(WorldProgressionData.class, ID);

        if (data == null) {
            data = new WorldProgressionData();
            world.mapStorage.setData(ID, data);
        }

        return data;
    }

    /* -------------------------
       LEVEL LOGIC
       ------------------------- */

    public int getLevel() {
        if (visitedPit) return 4;
        if (visitedInferno) return 3;
        if (visitedDepths) return 2;
        if (visitedCaverns) return 1;
        return 0;
    }

    /**
     * Call this when ANY player enters a dimension.
     * Progression only ever increases.
     */
    public void onEnterDimension(int dim) {
        boolean changed = false;
        System.out.println("World Prog: "+this.getLevel());

        if (dim == ExampleMod.dimensionIDVoid && !visitedCaverns) {
            visitedCaverns = true;
            changed = true;
        }

        if (dim == ExampleMod.dimensionIDDepths && !visitedDepths) {
            visitedDepths = true;
            changed = true;
        }

        if (dim == ExampleMod.dimensionIDInferno && !visitedInferno) {
            visitedInferno = true;
            changed = true;
        }

        if (dim == ExampleMod.dimensionIDPit && !visitedPit) {
            visitedPit = true;
            changed = true;
        }

        if (changed) {
            markDirty(); // VERY IMPORTANT – tells Minecraft to save
        }
    }

    /* -------------------------
       NBT SAVE / LOAD
       ------------------------- */

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        visitedCaverns = nbt.getBoolean("visitedCaverns");
        visitedDepths = nbt.getBoolean("visitedDepths");
        visitedInferno = nbt.getBoolean("visitedInferno");
        visitedPit = nbt.getBoolean("visitedPit");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        nbt.setBoolean("visitedCaverns", visitedCaverns);
        nbt.setBoolean("visitedDepths", visitedDepths);
        nbt.setBoolean("visitedInferno", visitedInferno);
        nbt.setBoolean("visitedPit", visitedPit);
    }
}

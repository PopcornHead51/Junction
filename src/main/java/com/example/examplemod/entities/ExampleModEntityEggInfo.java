package com.example.examplemod.entities;

/**
 * Mirrors TFEntityEggInfo — stores the mod-local entity ID and egg colours.
 * The mod-local ID is the value passed to EntityRegistry.registerModEntity()
 * as the per-mod unique ID, NOT the global EntityList ID.
 */
public class ExampleModEntityEggInfo {

    /** Mod-local entity ID (used as ItemStack damage value) */
    public final int spawnedID;
    public final int primaryColor;
    public final int secondaryColor;

    public ExampleModEntityEggInfo(int spawnedID, int primaryColor, int secondaryColor) {
        this.spawnedID   = spawnedID;
        this.primaryColor   = primaryColor;
        this.secondaryColor = secondaryColor;
    }
}

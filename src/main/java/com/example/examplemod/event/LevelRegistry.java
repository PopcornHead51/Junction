package com.example.examplemod.event;

import java.util.HashMap;
import java.util.Map;

public class LevelRegistry {

    private static final Map<Integer, Level> LEVELS = new HashMap<>();

    public static void register(Level level) {
        LEVELS.put(level.getId(), level);
    }

    public static Level get(int id) {
        return LEVELS.get(id);
    }
}

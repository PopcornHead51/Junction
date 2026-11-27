package com.example.examplemod.entities.util;

import net.minecraft.entity.Entity;

public class IsImmune {

	// Constants for immune entity defaults as per IceAndFireConfig's default values.
	private static final String[] DRAGON_ICE_IMMUNE_ENTITIES = new String[0];
	private static final String[] DRAGON_FIRE_IMMUNE_ENTITIES = new String[0];
	private static final String[] DRAGON_LIGHTNING_IMMUNE_ENTITIES = new String[0];
	private static final String[] STONE_IMMUNE_ENTITIES = new String[0];
	private static final String[] CHAIN_IMMUNE_ENTITIES = new String[0];

	public static boolean toDragonIce(Entity entity) {
		return isEntityInList(entity, DRAGON_ICE_IMMUNE_ENTITIES);
	}

	public static boolean toDragonFire(Entity entity) {
		return isEntityInList(entity, DRAGON_FIRE_IMMUNE_ENTITIES);
	}

	public static boolean toDragonLightning(Entity entity) {
		return isEntityInList(entity, DRAGON_LIGHTNING_IMMUNE_ENTITIES);
	}

	public static boolean toStone(Entity entity) {
		return isEntityInList(entity, STONE_IMMUNE_ENTITIES);
	}

	public static boolean toChains(Entity entity) {
		return isEntityInList(entity, CHAIN_IMMUNE_ENTITIES);
	}

	/**
	 * Helper method that checks if the given entity's class is an instance of any of the classes
	 * whose fully qualified names are provided in the entityNames array.
	 */
	private static boolean isEntityInList(Entity entity, String[] entityNames) {
		for (String name : entityNames) {
			Class entityClass = getEntityClassByName(name);
			if (entityClass != null && entityClass.isInstance(entity)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Attempts to load and return a Class object based on the given fully-qualified name.
	 * If the class is not found, it prints an error message and returns null.
	 */
	@SuppressWarnings("unchecked")
	private static Class getEntityClassByName(String name) {
		try {
			return Class.forName(name);
		} catch (ClassNotFoundException e) {
			System.err.println("Could not find entity class for name: " + name);
			return null;
		}
	}
}

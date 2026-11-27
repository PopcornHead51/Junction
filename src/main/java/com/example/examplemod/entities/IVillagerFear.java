package com.example.examplemod.entities;

public interface IVillagerFear {

    default boolean shouldFear() {
        return true;
    }
}
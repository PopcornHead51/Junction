package com.example.examplemod.entities;

public interface IEntityDashing {
    boolean isDashing();
    float getFixedEyeYaw();
    float getFixedEyePitch();
    void setFixedEyeRotation(float yaw, float pitch);
}

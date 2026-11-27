package com.example.examplemod.event;

import net.minecraft.entity.EntityLiving;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import cpw.mods.fml.common.eventhandler.Cancelable;

/**
 * GenericGriefEvent is fired right before a non-Dragon destroys or modifies blocks in some aspect.
 *
 * Fields:
 *   - targetX: x coordinate being targeted for modification.
 *   - targetY: y coordinate being targeted for modification.
 *   - targetZ: z coordinate being targeted for modification.
 *
 * This event is {@link Cancelable}.
 * If this event is canceled, no block destruction or explosion will follow.
 *
 * This event does not have a result.
 *
 *
 * This event is fired on the {@link MinecraftForge#EVENT_BUS}.
 */
@Cancelable
public class GenericGriefEvent extends LivingEvent {
    private final double targetX;
    private final double targetY;
    private final double targetZ;

    public GenericGriefEvent(EntityLiving griefer, double targetX, double targetY, double targetZ) {
        super(griefer);
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
    }

    public double getTargetX() {
        return targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public double getTargetZ() {
        return targetZ;
    }
}

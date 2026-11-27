    package com.example.examplemod.entities;

    import com.example.examplemod.Rendering.Entity.IEntityDemonEye;
    import net.minecraft.entity.SharedMonsterAttributes;
    import net.minecraft.entity.boss.IBossDisplayData;
    import net.minecraft.entity.monster.EntityMob;
    import net.minecraft.entity.player.EntityPlayer;
    import net.minecraft.util.MathHelper;
    import net.minecraft.world.World;
    import org.lwjgl.Sys;

    public class EntityEoC extends EntityMob implements IBossDisplayData, IEntityDashing {

        // Timer to control when to spawn demon eyes.
        private int spawnTimer = 0;
        // Timer to count ticks until a dash should be triggered.
        private int dashTimer = 0;
        // Dash duration in ticks (once dash is triggered).
        private int dashDuration = 15;
        // The tick at which the dash started; -1 means no dash is active.
        private int dashStartTick = -1;

        // Fields to store fixed eye rotation while dashing.
        // -999F indicates that no fixed rotation is stored.
        private float fixedEyeYaw = -999F;
        private float fixedEyePitch = -999F;
        boolean dashing;

        // Basic constructor.
        public EntityEoC(World world) {
            super(world);
          //  System.out.println("EntityEoC constructor called");
            // Set the hitbox size to 5x5.
            this.setSize(5.0F, 5.0F);
            // Allow the boss to phase through blocks.
            this.noClip = true;
            this.tasks.addTask(1, new net.minecraft.entity.ai.EntityAIWatchClosest(this, EntityPlayer.class, 64.0F));
            this.tasks.addTask(2, new net.minecraft.entity.ai.EntityAILookIdle(this));
        }

        // Additional constructor that sets the initial position.
        public EntityEoC(World world, double x, double y, double z) {
            this(world);
            setPosition(x, y, z);
        }

        @Override
        protected void applyEntityAttributes() {
            super.applyEntityAttributes();
            // Set max health to 200 and movement speed to 0.3.
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(200.0D);
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        }

        @Override
        protected void entityInit() {
            super.entityInit();
            // Health is initialized on the first tick.
        }

        @Override
        public void onLivingUpdate() {
            // On the first tick, set current health to max health.
            if (this.ticksExisted == 1) {
                this.setHealth((float) this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getAttributeValue());
            }

            // --- Process Dash State ---
            if (dashStartTick != -1) {
                // A dash has started. Check if the dash period is over.
                if (this.ticksExisted - dashStartTick >= dashDuration) {
                    // Dash period is over: clear dash state.
                    dashStartTick = -1;
                    setFixedEyeRotation(-999F, -999F);
                }
            } else {
                // No dash is active; increment dash timer.
                dashTimer++;
                dashing=false;
                if (dashTimer >= 400) {
                    dashTimer = 0;
                    // Trigger dash: record the current tick.
                    dashStartTick = this.ticksExisted;
                    // Immediately fix the eye rotation.
                    setFixedEyeRotation(this.rotationYawHead, this.rotationPitch);

                    // Attempt to dash toward the closest player.
                    EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, 64.0D);
                    if (player != null) {
                        double dX = player.posX - this.posX;
                        double dY = player.posY - this.posY;
                        double dZ = player.posZ - this.posZ;
                        double distance = MathHelper.sqrt_double(dX * dX + dY * dY + dZ * dZ);
                        if (distance > 0) {
                            double dashSpeed = 1.6D; // Pronounced dash speed.
                            this.motionX = (dX / distance) * dashSpeed;
                            this.motionY = (dY / distance) * dashSpeed;
                            this.motionZ = (dZ / distance) * dashSpeed;
                            if (!this.worldObj.isRemote) {
                                this.playSound("examplemod:EoC.dash", 1.0F, 1.0F);
                            }
                            dashing=true;
                            System.out.println("dashing set true");
                        }
                    }
                }
            }
            // --- End Dash State Processing ---

            if (this.worldObj.isRemote) {
                net.minecraft.entity.boss.BossStatus.setBossStatus(this, true);
            }

            super.onLivingUpdate();
            //System.out.println("EntityEoC onLivingUpdate tick: " + this.ticksExisted);

            // Process facing and motion adjustments.
            EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, 64.0D);
            if (player != null) {
                facePlayer(player);
                // Only apply slow follow if not dashing.
                if (!isDashing()) {
                    double horizontalFollowFactor = 0.02D;
                    double verticalFollowFactor = 0.05D;
                    double xDiff = player.posX - this.posX;
                    double yDiff = player.posY - this.posY;
                    double zDiff = player.posZ - this.posZ;
                    this.motionX = xDiff * horizontalFollowFactor;
                    this.motionY = yDiff * verticalFollowFactor;
                    this.motionZ = zDiff * horizontalFollowFactor;
                }
            } else {
                this.motionX = 0.0D;
                this.motionY = 0.0D;
                this.motionZ = 0.0D;
            }

            // Spawn demon eye every 20 ticks.
            spawnTimer++;
            if (spawnTimer >= 20) {
                spawnTimer = 0;
                if (!this.worldObj.isRemote) {
                    EntityDemonEye demonEye = new EntityDemonEye(this.worldObj);
                    demonEye.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
                    this.worldObj.spawnEntityInWorld(demonEye);
                 //   System.out.println("Spawned EntityDemonEye");
                }
            }
        }

        /**
         * Makes the boss face the closest player both horizontally and vertically.
         */
        private void facePlayer(EntityPlayer player) {
            double diffX = player.posX - this.posX;
            double diffZ = player.posZ - this.posZ;
            float newYaw = (float)(Math.atan2(diffZ, diffX) * 180.0D / Math.PI) - 90.0F;
            double diffY = (player.posY + player.getEyeHeight()) - (this.posY + this.getEyeHeight());
            double horizontalDistance = MathHelper.sqrt_double(diffX * diffX + diffZ * diffZ);
            float newPitch = (float)(-Math.atan2(diffY, horizontalDistance) * 180.0D / Math.PI);

            this.rotationYaw = newYaw;
            this.rotationPitch = newPitch;
            this.rotationYawHead = newYaw;
            this.renderYawOffset = newYaw;
        }

        @Override
        protected boolean isAIEnabled() {
            return true;
        }

        // IEntityDashing implementation.
        // isDashing returns true if a dash is active (i.e. dashStartTick has been set and the dash duration has not passed).
        @Override
        public boolean isDashing() {
            return dashing;
        }

        @Override
        public float getFixedEyeYaw() {
            return fixedEyeYaw;
        }

        @Override
        public float getFixedEyePitch() {
            return fixedEyePitch;
        }

        @Override
        public void setFixedEyeRotation(float yaw, float pitch) {
            fixedEyeYaw = yaw;
            fixedEyePitch = pitch;
        }

        @Override
        public boolean isEntityInsideOpaqueBlock() {
            return false;
        }

        protected String getHurtSound() {
            return "examplemod:DemonEye.hurt";
        }

        protected String getDeathSound() {
            return "examplemod:DemonEye.death";
        }
    }

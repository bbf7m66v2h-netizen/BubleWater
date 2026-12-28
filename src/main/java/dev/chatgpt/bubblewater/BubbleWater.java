package dev.chatgpt.bubblewater;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;

public final class BubbleWater implements ModInitializer {
    private static final double UPWARD_SPEED = 0.75;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerLevel level : server.getAllLevels()) {
                for (ServerPlayer player : level.players()) {
                    if (!player.isInWater()) continue;

                    Vec3 velocity = player.getDeltaMovement();

                    player.setDeltaMovement(
                        velocity.x,
                        Math.max(velocity.y, UPWARD_SPEED),
                        velocity.z
                    );

                    player.hurtMarked = true;

                    if (level.getGameTime() % 3 == 0) {
                        BlockPos pos = player.blockPosition();

                        if (level.getFluidState(pos).is(FluidTags.WATER)) {
                            level.sendParticles(
                                ParticleTypes.BUBBLE,
                                player.getX(),
                                player.getY(),
                                player.getZ(),
                                15,
                                0.4,
                                0.5,
                                0.4,
                                0.03
                            );
                        }
                    }
                }
            }
        });
    }
}

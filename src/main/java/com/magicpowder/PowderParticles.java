package com.magicpowder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import org.joml.Vector3f;

/** Particles are sent from the server, so every nearby player sees them. */
public final class PowderParticles {
    private static final DustParticleOptions WHITE_DUST =
            new DustParticleOptions(new Vector3f(0.95F, 0.95F, 1.0F), 0.7F);

    public static void spawn(ServerLevel level, BlockPos pos, int count) {
        level.sendParticles(WHITE_DUST,
                pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
                count, 0.18, 0.08, 0.18, 0.01);
    }

    private PowderParticles() {
    }
}

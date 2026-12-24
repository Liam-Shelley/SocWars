package com.soc.entities.util;

import com.soc.entities.BWFireballEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

@FunctionalInterface
public interface ExplodeFunction {
    void explode(ServerWorld serverWorld, Vec3d pos, float explosionPower, BWFireballEntity fireball, Entity owner);
}

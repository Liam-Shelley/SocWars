package com.soc.util;

import com.soc.entities.util.PreExplosion;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;

import static com.soc.game.manager.AbstractGameManager.getBlockDamagePredicate;
import static com.soc.lib.SocWarsLib.damageSource;
import static com.soc.lib.SocWarsLib.iterateInSphere;

public class SphereExplosion {
    private SphereExplosion() {}

    public static void explode(World world, Vec3d centre, float explosionRadius, float explosionVariance, float damageFactor, float knockbackFactor, boolean blockDamage, @Nullable Entity causingEntity, @Nullable RegistryKey<DamageType> damageType) {
        explode(world, centre, explosionRadius, explosionVariance, damageFactor, knockbackFactor, blockDamage, causingEntity, causingEntity, damageType);
    }

    public static void explode(World world, Vec3d centre, float explosionRadius, float explosionVariance, float damageFactor, float knockbackFactor, boolean blockDamage, @Nullable Entity sourceEntity, @Nullable Entity causingEntity, @Nullable RegistryKey<DamageType> damageType) {
        final BiPredicate<BlockPos, BlockState> baseDamage = getBlockDamagePredicate(world, blockDamage, causingEntity);

        final BiPredicate<BlockPos, BlockState> damage;
        if (explosionRadius > 50f) {
            damage = (a, b) -> true;
        } else if (explosionRadius > 10f) {
            damage = baseDamage.or((blockPos, blockState) -> !blockState.getFluidState().isEmpty());
        } else {
            damage = baseDamage;
        }

        iterateInSphere(BlockPos.ofFloored(centre), explosionRadius, explosionVariance, pos -> {
                final BlockState currentState = world.getBlockState(pos);

                if (!currentState.getFluidState().isEmpty()) trySpawnSteam(world, pos, explosionRadius);

                if (damage.test(pos, currentState)) world.setBlockState(pos, Blocks.AIR.getDefaultState());
        });

        applyDamageAndKnockback(world, centre, explosionRadius, damageFactor, knockbackFactor, damageSource(world, damageType == null ? ModDamageTypes.SPHERE_EXPLOSION : damageType, sourceEntity, causingEntity));
    }

    private static void applyDamageAndKnockback(World world, Vec3d centre, float explosionRadius, float damageFactor, float knockbackFactor, DamageSource source) {
        final Box box = Box.of(centre, explosionRadius * 2f, explosionRadius * 2f, explosionRadius * 2f);
        PreExplosion.applyForWorld(world, box);

        final List<Entity> nearbyEntities = world.getOtherEntities(null, box);
        final Set<PlayerEntity> knockbackAppliedPlayers = new HashSet<>();

        nearbyEntities.forEach(entity -> {
            final Vec3d pos = entity.getPos();
            final float distance = (float)pos.squaredDistanceTo(centre);

            if (distance > explosionRadius * 2f) return;

            //TODO: Check obstruction
            final float intensity = Math.min(1f / (float)Math.pow(distance, 0.25d), 1.5f) * explosionRadius;

            final Vec3d knockback = pos.subtract(centre.subtract(0d, 0.5d, 0d)).normalize().multiply(intensity * knockbackFactor * 0.25f);
            if (entity instanceof ServerPlayerEntity serverPlayer) {
                serverPlayer.networkHandler.sendPacket(new ExplosionS2CPacket(centre, Optional.of(knockback), ParticleTypes.EXPLOSION, SoundEvents.ENTITY_GENERIC_EXPLODE));
                knockbackAppliedPlayers.add(serverPlayer);
            } else {
                entity.addVelocity(knockback);
            }

            if (world instanceof ServerWorld serverWorld) {
                entity.damage(serverWorld, source, intensity * damageFactor);
            }

            entity.onExplodedBy(source.getSource()); //TODO: Check whether this should be changed to getAttacker();
        });

        if (world instanceof ServerWorld serverWorld) {
            serverWorld.getPlayers().forEach(player -> {
               if (player.getPos().isInRange(centre, 250) && !knockbackAppliedPlayers.contains(player)) {
                   player.networkHandler.sendPacket(new ExplosionS2CPacket(centre, Optional.empty(), ParticleTypes.EXPLOSION, SoundEvents.ENTITY_GENERIC_EXPLODE));
               }
            });
        }
    }

    private static void trySpawnSteam(World world, float x, float y, float z, float explosionRadius) {
        final float threshold = explosionRadius < 25f ? 0.6f : 0.15f;

        final float random = world.random.nextFloat();
        if (random < threshold) return;
        world.addParticleClient(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0f, random - 0.5f, 0f);
    }

    private static void trySpawnSteam(World world, Vec3i pos, float explosionRadius) {
        trySpawnSteam(world, pos.getX(), pos.getY(), pos.getZ(), explosionRadius);
    }

    public static void fireExplosion(World world, BlockPos centre, float radius, float fireChance, Entity owner) {
        final BiPredicate<BlockPos, BlockState> damage = getBlockDamagePredicate(world, true, owner);

        if (world.isClient) return;
        iterateInSphere(centre, radius, 0f, pos -> {
                if (world.random.nextFloat() < fireChance && AbstractFireBlock.canPlaceAt(world, pos, Direction.DOWN) && damage.test(pos, world.getBlockState(pos))) {
                    world.setBlockState(pos, AbstractFireBlock.getState(world, pos));
                }
        });
    }

    public static void fireExplosion(World world, BlockPos centre, float radius, Entity owner) {
        fireExplosion(world, centre, radius, 0.1f, owner);
    }
}

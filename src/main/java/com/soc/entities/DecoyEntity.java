package com.soc.entities;

import com.soc.entities.util.ModEntities;
import com.soc.networking.s2c.BatchParticlePayload;
import com.soc.entities.util.ModTrackedData;
import com.soc.util.ModCodecs;
import com.soc.util.ModDamageTypes;
import com.soc.util.ModItemTags;
import com.soc.util.SphereExplosion;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.Ownable;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static com.soc.lib.SocWarsLib.*;
import static com.soc.lib.SocWarsLib.nObjects;

public class DecoyEntity extends MobEntity implements Ownable {
    private static final String PLAYER_KEY = "player";
    private static final String EXPLODES = "explodes";

    static {
        FabricDefaultAttributeRegistry.register(ModEntities.DECOY, DecoyEntity.createDecoyEntityAttributes());
    }

    private static final TrackedData<UUID> PLAYER = DataTracker.registerData(DecoyEntity.class, ModTrackedData.UUID);
    private boolean explodes = false;

    public DecoyEntity(EntityType<? extends DecoyEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PLAYER, null);
    }

    @SuppressWarnings("UnusedReturnValue")
    public static DecoyEntity spawnFromPlayer(PlayerEntity player, boolean explodes) {
        final DecoyEntity entity = new DecoyEntity(ModEntities.DECOY, player.getWorld());

        entity.explodes = explodes;

        entity.setPosition(player.getPos());
        entity.setRotation(player.getYaw(), player.getPitch());
        entity.setHeadYaw(player.getHeadYaw());
        entity.setBodyYaw(player.getBodyYaw());

        entity.getAttributeInstance(EntityAttributes.SCALE).setFrom(player.getAttributeInstance(EntityAttributes.SCALE));

        entity.setHealth(player.getHealth());

        entity.dataTracker.set(PLAYER, player.getUuid());
        entity.setCustomName(player.getName());
        entity.setCustomNameVisible(true);

        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            final ItemStack stack = player.getEquippedStack(slot);
            if (!stack.isEmpty() && !stack.isIn(ModItemTags.DECOY_NO_HOLD)) entity.equipStack(slot, stack.copy());
        }

        player.getWorld().spawnEntity(entity);
        return entity;
    }

    @Override
    public Arm getMainArm() {
        return Arm.RIGHT;
    }

    @Override
    protected void readCustomData(ReadView view) {
        this.dataTracker.set(PLAYER, view.read(PLAYER_KEY, ModCodecs.UUID).orElse(java.util.UUID.fromString("86a8a785-8209-42c1-9c30-d219fb019db2"))); //TODO: Do something else with this

        this.explodes = view.getBoolean(EXPLODES, false);

        super.readCustomData(view);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        final UUID player = this.dataTracker.get(PLAYER);
        if (player != null) view.put(PLAYER_KEY, ModCodecs.UUID, player);

        view.putBoolean(EXPLODES, this.explodes);

        super.writeCustomData(view);
    }

    public UUID getPlayer() {
        return this.dataTracker.get(PLAYER);
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        final double particleY = this.getY() + 0.8f * this.getAttributeInstance(EntityAttributes.SCALE).getValue();

        final BatchParticlePayload payload = new BatchParticlePayload(ParticleTypes.CLOUD, nObjects(32, () -> new Vec3d(this.getX(), particleY + 0.5f * world.random.nextFloat(), this.getZ())), nObjects(32, () -> randomSquareCentredVec3d(world.random, 0.2d)));
        for (ServerPlayerEntity serverPlayer : PlayerLookup.around(world, this.getPos(), 50d)) {
            ServerPlayNetworking.send(serverPlayer, payload);
        }

        world.playSound(this, this.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS);

        this.discard();

        if (this.explodes) {
            SphereExplosion.explode(world, this.getPos(), 5f, 1f, 1.75f, 2f, true, this, this.getOwner(), ModDamageTypes.DECOY);
        }

        return true;
    }

    //region stop it from moving
    @Override
    public boolean canUsePortals(boolean allowVehicles) {
        return false;
    }

    @Override
    protected boolean isImmobile() {
        return true;
    }

    @Override
    public void tickMovement() {}
    //endregion

    public static DefaultAttributeContainer.Builder createDecoyEntityAttributes() {
        return MobEntity.createLivingAttributes().add(EntityAttributes.FOLLOW_RANGE, 0d);
    }

    @Override
    public @Nullable Entity getOwner() {
        return this.getWorld().getEntity(this.getPlayer());
    }
}


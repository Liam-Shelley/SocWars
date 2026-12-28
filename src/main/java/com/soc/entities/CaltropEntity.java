package com.soc.entities;

import com.soc.entities.util.*;
import com.soc.items.util.ModItems;
import com.soc.util.ModDamageTypes;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

import static com.soc.lib.SocWarsLib.damageSource;

public class CaltropEntity extends GroupedEntity<CaltropEntity> implements Ownable {
    private static final String OWNER_KEY = "owner";

    private LazyEntityReference<Entity> owner = null;

    public CaltropEntity(EntityType<CaltropEntity> entityType, World world) {
        super(entityType, world);
        this.setInstances(EntityInstances.DEFAULT);
        this.calculateDimensions();
    }

    public CaltropEntity(Entity user) {
        this(ModEntities.CALTROP, user.getWorld());
        this.setOwner(user);
    }

    public CaltropEntity(Entity user, Vec3d position) {
        this(user);
        this.setPosition(position);
    }

    public CaltropEntity(World world, Vec3d position) {
        this(ModEntities.CALTROP, world);
        this.setPosition(position);
    }

    @Override
    protected float getMaxWidth() {
        return 3f;
    }

    @Override
    protected float getMaxGroups() {
        return 20;
    }

    @Override
    protected float getWidthCollisionScale() {
        return 2.5f;
    }

    @Override
    protected float getHeightCollisionScale() {
        return 2f;
    }

    @Override
    protected int getMaxCollisions() {
        return 3;
    }

    @Override
    protected int getCollisionCheckInterval() {
        return 4;
    }

    @Override
    public void tick() {
        this.applyGravity();
        this.applyDrag();
        this.move(MovementType.SELF, this.getVelocity());
        super.tick();
    }

    @Override
    protected double getGravity() {
        return 0.045d;
    }

	private void applyDrag() {
		this.setVelocity(this.getVelocity().multiply(0.97d));
	}

    @Override
    public boolean canHit() {
        return true;
    }

	@Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);
        this.owner = LazyEntityReference.fromData(view, OWNER_KEY);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        LazyEntityReference.writeData(this.owner, view, OWNER_KEY);
    }

    @Override
    protected boolean canMerge(CaltropEntity other) {
        return super.canMerge(other) && Objects.equals(this.getOwner(), other.getOwner());
    }

    @Override
    protected void onEntityCollision(LivingEntity entity, int collisions) { //Should probably filter out the double collisions
        entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 15 + 4, collisions - 1, false, true));

        if (entity.hurtTime > 0 || !(this.getWorld() instanceof ServerWorld serverWorld)) return;

        if (this.isOnFire()) {
            final float fireAmount = this.getCollisionCheckInterval() * (collisions / (float)this.getMaxCollisions());
            this.igniteEntity(entity, fireAmount, 5f);
            entity.damage(serverWorld, damageSource(serverWorld, ModDamageTypes.BURNING_CALTROP, this, this.getOwner()), collisions * 0.4f);
        } else {
            entity.damage(serverWorld, damageSource(serverWorld, ModDamageTypes.CALTROP, this, this.getOwner()), collisions * 0.4f);
        }
    }

    @Override
    protected CaltropEntity createSplitEntity(Vec3d position) {
        return new CaltropEntity(this.getWorld(), position);
    }

    private void setOwner(Entity owner) {
        this.owner = owner == null ? null : new LazyEntityReference<>(owner);
    }

    @Override
    public @Nullable Entity getOwner() {
        return this.owner == null ? null : this.owner.resolve(this.getWorld(), Entity.class);
    }

    @Override
    protected ActionResult interactWithInstance(PlayerEntity player, Hand hand, int instance) {
         if (hand != Hand.MAIN_HAND || !player.getStackInHand(hand).isEmpty() || !player.equals(this.getOwner())) return ActionResult.PASS;

        this.removeInstance(instance);
        player.giveOrDropStack(new ItemStack(ModItems.CALTROPS));
        return ActionResult.SUCCESS;
    }

    @Override
    protected void damageInstance(ServerWorld world, PlayerEntity player, DamageSource source, float amount, int instance) {
        if (player.isCreative()) {
            if (player.isSneaking()) {
                this.discard();
            } else {
                this.removeInstance(instance);
            }
        } else {
            player.damage(world, damageSource(world, ModDamageTypes.CALTROP, this, this.getOwner()), 3f);

            final float removalChance = player.getStackInHand(Hand.MAIN_HAND).isIn(ItemTags.PICKAXES) ? 0.75f : 0.25f;
            if (world.random.nextFloat() < removalChance) {
                final Vec3d pos = this.getPos().add(this.getInstances().instances().get(instance));
                world.spawnEntity(new ItemEntity(world, pos.x, pos.y, pos.z, new ItemStack(ModItems.CALTROPS)));

                this.removeInstance(instance);
            }
        }
    }
}

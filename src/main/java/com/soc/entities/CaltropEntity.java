package com.soc.entities;

import com.soc.entities.util.CaltropInstances;
import com.soc.entities.util.ModEntities;
import com.soc.entities.util.ModTrackedData;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CaltropEntity extends Entity implements Ownable {
    private static final TrackedData<CaltropInstances> INSTANCES = DataTracker.registerData(CaltropEntity.class, ModTrackedData.CALTROP_INSTANCES);

    private static final String INSTANCES_KEY = "instances";
    private static final String OWNER_KEY = "owner";

    private static final int MAX_INSTANCES = 20;
    private static final float MAX_WIDTH = 3f;

    private static final int COLLISION_CHECK_INTERVAL = 3;

    private LazyEntityReference<Entity> owner = null;

    public CaltropEntity(EntityType<CaltropEntity> entityType, World world) {
        super(entityType, world);
        this.setInstances(CaltropInstances.DEFAULT);
        this.calculateDimensions();
    }

    public CaltropEntity(LivingEntity user) {
        this(ModEntities.CALTROP, user.getWorld());
        this.setOwner(user);
    }

    private void setInstances(CaltropInstances instances) {
        this.getDataTracker().set(INSTANCES, instances);
    }

    public CaltropInstances getInstances() {
        return this.getDataTracker().get(INSTANCES);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(INSTANCES, CaltropInstances.DEFAULT);
    }

    @Override
    public void tick() {
        this.applyGravity();
        this.applyDrag();
        this.move(MovementType.SELF, this.getVelocity());
        this.tickEntityCollisions();
        super.tick();
    }

	private void applyDrag() {
		this.setVelocity(this.getVelocity().multiply(0.97d));
	}

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        return false; //Maybe allow collection? May have to redo half of the merging system
    }

    @Override
    protected void readCustomData(ReadView view) {
        this.setInstances(view.read(INSTANCES_KEY, CaltropInstances.CODEC).orElse(CaltropInstances.DEFAULT));
        this.owner = LazyEntityReference.fromData(view, OWNER_KEY);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        view.put(INSTANCES_KEY, CaltropInstances.CODEC, this.getInstances());
        LazyEntityReference.writeData(this.owner, view, OWNER_KEY);
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return this.dimensions;
    }

    @Override
    public void calculateDimensions() {
        this.dimensions = this.getInstances().getDimensions(this.getType().getDimensions());
        this.standingEyeHeight = this.dimensions.eyeHeight();
    }

    @Override
    public void onLanding() {
        super.onLanding();
        this.setVelocity(Vec3d.ZERO);

        this.attemptMerge();
    }

	@SuppressWarnings("unchecked")
	private void tickEntityCollisions() {
        if (this.getWorld().getTime() % COLLISION_CHECK_INTERVAL > 0) return;

        final List<LivingEntity> nearbyEntities = (List<LivingEntity>)(Object)this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(1d), entity -> entity instanceof LivingEntity);
        for (LivingEntity nearbyEntity : nearbyEntities) {
            final int collisions = this.checkCollision(nearbyEntity.getBoundingBox(), 3);
            if (collisions > 0) {
                nearbyEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS));
                if (nearbyEntity instanceof ServerPlayerEntity serverPlayer) serverPlayer.sendMessage(Text.of(String.valueOf(collisions)), false);
            }
        }
	}

	private int checkCollision(Box boundingBox, int maxCollisions) {
        final float width = this.getType().getWidth() * 1.5f;
        final float height = this.getType().getHeight() * 2f;

        int collisions = 0;

        for (Vec3d instance : this.getInstances().instances()) {
            if (boundingBox.intersects(this.getX() + instance.x - width, this.getY() + instance.y, this.getZ() + instance.z - width, this.getX() + instance.x + width, this.getY() + instance.y + height, this.getZ() + instance.z + width) && ++collisions >= maxCollisions) return collisions;
        }

        return collisions;
	}

    private void attemptMerge() {
        final List<Entity> nearbyCaltrops = this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(MAX_WIDTH), entity -> entity.getType() == ModEntities.CALTROP && entity.getVelocity().lengthSquared() < 0.01d);
        for (Entity nearbyCaltrop : nearbyCaltrops) {
            if (this.getBoundingBox().intersects(
                    nearbyCaltrop.getBoundingBox().minX - MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().minY - 0.5d,
                    nearbyCaltrop.getBoundingBox().minZ - MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().maxX + MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().maxY + 0.5d,
                    nearbyCaltrop.getBoundingBox().maxZ + MAX_WIDTH
            )) {
                if (((CaltropEntity)nearbyCaltrop).merge(this)) return;
            }
        }
    }

    private boolean merge(CaltropEntity other) {
        if (this.getInstances().size() + other.getInstances().size() > MAX_INSTANCES || this.getVelocity().lengthSquared() > 0.01d) return false;

        final Vec3d otherOffset = other.getPos().subtract(this.getPos());
        final CaltropInstances.Merged merged = this.getInstances().merge(other.getInstances(), otherOffset);

        if (merged.instances().getWidth() > MAX_WIDTH) return false;

        this.setInstances(merged.instances());

        this.calculateDimensions();
        this.setPosition(this.getPos().add(merged.offset()));

        if (other.getWorld() instanceof ServerWorld) other.discard();

        this.attemptMerge();

        return true;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (INSTANCES.equals(data)) {
            this.calculateDimensions();
            this.setBoundingBox(this.calculateBoundingBox());

            this.updateLastPosition();
        }
    }

    private void setOwner(Entity owner) {
        this.owner = owner == null ? null : new LazyEntityReference<>(owner);
    }

    @Override
    public @Nullable Entity getOwner() {
        return this.owner == null ? null : this.owner.resolve(this.getWorld(), Entity.class);
    }
}

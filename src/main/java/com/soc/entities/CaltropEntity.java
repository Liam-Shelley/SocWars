package com.soc.entities;

import com.soc.entities.util.CaltropInstances;
import com.soc.entities.util.ModEntities;
import com.soc.entities.util.ModTrackedData;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class CaltropEntity extends Entity {
    private static final TrackedData<CaltropInstances> INSTANCES = DataTracker.registerData(CaltropEntity.class, ModTrackedData.CALTROP_INSTANCES);

    public static final String INSTANCES_KEY = "instances";
    private static final int MAX_INSTANCES = 20;
    private static final float MAX_WIDTH = 3f;

    public CaltropEntity(EntityType<CaltropEntity> entityType, World world) {
        super(entityType, world);
        this.setInstances(CaltropInstances.DEFAULT);
        this.calculateDimensions();
    }

    public CaltropEntity(LivingEntity user) {
        this(ModEntities.CALTROP, user.getWorld());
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
    }

    @Override
    protected void writeCustomData(WriteView view) {
        view.put(INSTANCES_KEY, CaltropInstances.CODEC, this.getInstances());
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

        final List<Entity> nearbyCaltrops = this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(MAX_WIDTH), entity -> entity.getType() == ModEntities.CALTROP);
        for (Entity nearbyCaltrop : nearbyCaltrops) {
            if (this.getBoundingBox().intersects(
                    nearbyCaltrop.getBoundingBox().minX - MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().minY - MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().minZ - MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().maxX + MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().maxY + MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().maxZ + MAX_WIDTH
            )) {
                ((CaltropEntity)nearbyCaltrop).merge(this);
            }
        }
    }

    private void merge(CaltropEntity other) {
        if (this.getInstances().size() + other.getInstances().size() > MAX_INSTANCES || this.getVelocity().lengthSquared() > 0.1d) return;

        final Vec3d otherOffset = other.getPos().subtract(this.getPos());
        final CaltropInstances.Merged merged = this.getInstances().merge(other.getInstances(), otherOffset);

        if (merged.instances().getWidth() > MAX_WIDTH) return;

        this.setInstances(merged.instances());

        this.calculateDimensions();
        this.setPosition(this.getPos().add(merged.offset()));

        if (!other.getWorld().isClient) other.discard();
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
}

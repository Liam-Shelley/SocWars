package com.soc.entities;

import com.soc.entities.util.CanHitInContext;
import com.soc.entities.util.EntityInstances;
import com.soc.entities.util.ModTrackedData;
import com.soc.entities.util.PreExplosion;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.*;
import java.util.stream.IntStream;

public abstract class GroupedEntity<T extends GroupedEntity<T>> extends Entity implements PreExplosion, CanHitInContext { //TODO: Improve fire behaviour
	private static final TrackedData<EntityInstances> INSTANCES = DataTracker.registerData(GroupedEntity.class, ModTrackedData.CALTROP_INSTANCES);
	private static final String INSTANCES_KEY = "instances";

	private final int collisionCheckTick;

	public GroupedEntity(EntityType<?> type, World world) {
		super(type, world);
		this.collisionCheckTick = world.random.nextBetweenExclusive(0, this.getCollisionCheckInterval());
	}

	protected void setInstances(EntityInstances instances) {
		this.getDataTracker().set(INSTANCES, instances);
	}

	public EntityInstances getInstances() {
		return this.getDataTracker().get(INSTANCES);
	}

	protected abstract float getMaxWidth();
	protected abstract float getMaxGroups();
	protected abstract float getWidthCollisionScale();
	protected abstract float getHeightCollisionScale();
	protected abstract int getMaxCollisions();
	protected abstract int getCollisionCheckInterval();

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(INSTANCES, EntityInstances.DEFAULT);
	}

	@Override
	public void tick() {
		this.tickBlockCollision();
		this.tickEntityCollisions();
		super.tick();
	}

	public boolean canHit(Entity interactor, Vec3d interactionStartPos, Vec3d viewDirection, Vec3d interactionEndPos) {
		if (this.missedFullBox(interactionStartPos, interactionEndPos)) return false;

		for (Vec3d instance : this.getInstances().instances()) {
			final Optional<Vec3d> raycast = this.getType().getDimensions().getBoxAt(this.getPos().add(instance)).raycast(interactionStartPos, interactionEndPos);
			if (raycast.isPresent()) return true;
		}

		return false;
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		if (!player.getWorld().isClient) {
			final Optional<Integer> targetedInstance = this.getTargetedInstance(player);
			if (targetedInstance.isPresent()) {
				return this.interactWithInstance(player, hand, targetedInstance.get());
			}
		}

		return super.interact(player, hand);
	}

	protected ActionResult interactWithInstance(PlayerEntity player, Hand hand, int instance) {
		return ActionResult.PASS;
	}

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		if (source.getAttacker() instanceof PlayerEntity playerEntity) {
			final Optional<Integer> targetedInstance = this.getTargetedInstance(playerEntity);
			targetedInstance.ifPresent(integer -> this.damageInstance(world, playerEntity, source, amount, integer));
		}

		return false;
	}

	protected void damageInstance(ServerWorld world, PlayerEntity player, DamageSource source, float amount, int instance) {}

	private Optional<Integer> getTargetedInstance(PlayerEntity player) {
		final Vec3d interactionStartPos = player.getEyePos();
		final Vec3d interactionEndPos = player.getEyePos().add(player.getRotationVector().multiply(player.getEntityInteractionRange()));

		if (this.missedFullBox(interactionStartPos, interactionEndPos)) return Optional.empty();

		final List<Vec3d> candidates = this.getInstances().instances()
				.stream()
				.filter(instance -> this.getType().getDimensions().getBoxAt(this.getPos().add(instance)).raycast(interactionStartPos, interactionEndPos).isPresent())
				.toList();

		return IntStream.range(0, candidates.size())
				.boxed().min(Comparator.comparingDouble(i -> candidates.get(i).subtract(this.getPos()).subtract(interactionStartPos).dotProduct(player.getRotationVector())))
				.flatMap(i -> {
					final int index = this.getInstances().instances().indexOf(candidates.get(i));
					return index == -1 ? Optional.empty() : Optional.of(index);
				});
	}

	private boolean missedFullBox(Vec3d interactionStartPos, Vec3d interactionEndPos) {
		return this.getBoundingBox().raycast(interactionStartPos, interactionEndPos).isEmpty();
	}

	public void beforeExplosion() {
		this.split();
	}

	protected void split() {
		for (int i = this.getInstances().instances().size() - 1; i > 0; i--) {
			this.getWorld().spawnEntity(this.createSplitEntity(this.getPos().add(this.getInstances().instances().get(i))));
		}

		final Vec3d offset = this.getInstances().instances().getFirst();
		this.setPosition(this.getPos().subtract(offset));

		this.setInstances(EntityInstances.DEFAULT);
	}

	protected abstract T createSplitEntity(Vec3d position);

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
		if (this.getWorld().getTime() % this.getCollisionCheckInterval() != this.collisionCheckTick) return;

		//Merge this into the one single iterator because it's a little dumb currently? | Upon further inspection ¯\_(ツ)_/¯
		final List<LivingEntity> nearbyEntities = (List<LivingEntity>)(Object)this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(1d), entity -> entity instanceof LivingEntity);
		for (LivingEntity nearbyEntity : nearbyEntities) {
			int collisions = this.checkCollision(nearbyEntity, this.getMaxCollisions());
			if (collisions > 0) {
				collisions = this.checkCollisionsForNearbyClusters(collisions, nearbyEntity);

				this.onEntityCollision(nearbyEntity, collisions);
			}
		}
	}

	protected abstract void onEntityCollision(LivingEntity entity, int collisions);

	private int checkCollisionsForNearbyClusters(int currentCollisions, LivingEntity nearbyEntity) { //Actually seems to work flawlessly woohoo! I mean it probably does check all touching caltrop clusters as many times as there are clusters but oh well it shouldn't be an issue
		if (currentCollisions >= this.getMaxCollisions()) return currentCollisions;

		final Iterator<GroupedEntity<T>> nearbyGroups = this.getNearbyGroups().iterator();

		while (currentCollisions < this.getMaxCollisions() && nearbyGroups.hasNext()) {
			currentCollisions += nearbyGroups.next().checkCollision(nearbyEntity, this.getMaxCollisions() - currentCollisions);
		}

		return currentCollisions;
	}

	private int checkCollision(LivingEntity nearbyEntity, int maxCollisions) {
		final float width = this.getType().getWidth() * 0.5f * this.getWidthCollisionScale();
		final float height = this.getType().getHeight() * this.getHeightCollisionScale();

		int collisions = 0;

		for (Vec3d instance : this.getInstances().instances()) {
			if (nearbyEntity.getBoundingBox().intersects(this.getX() + instance.x - width, this.getY() + instance.y, this.getZ() + instance.z - width, this.getX() + instance.x + width, this.getY() + instance.y + height, this.getZ() + instance.z + width) && ++collisions >= maxCollisions) return collisions;
		}

		return collisions;
	}

	@SuppressWarnings("unchecked")
	private void attemptMerge() {
		final List<GroupedEntity<T>> nearbyGroups = this.getNearbyGroups();
		for (GroupedEntity<T> nearbyGroup : nearbyGroups) {
			if (this.getBoundingBox().intersects(
					nearbyGroup.getBoundingBox().minX - this.getMaxWidth(),
					nearbyGroup.getBoundingBox().minY - 0.5d,
					nearbyGroup.getBoundingBox().minZ - this.getMaxWidth(),
					nearbyGroup.getBoundingBox().maxX + this.getMaxWidth(),
					nearbyGroup.getBoundingBox().maxY + 0.5d,
					nearbyGroup.getBoundingBox().maxZ + this.getMaxWidth()
			)) {
				if (nearbyGroup.merge((T)this)) return;
			}
		}
	}

	@SuppressWarnings("unchecked")
	private List<GroupedEntity<T>> getNearbyGroups() {
		return (List<GroupedEntity<T>>)(Object)this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(this.getMaxWidth()), entity -> this.getClass().isAssignableFrom(entity.getClass())/* && entity.getVelocity().lengthSquared() < 0.01d*/);
	}

	protected boolean merge(T other) {
		if (!this.canMerge(other)) return false;

		final Vec3d otherOffset = other.getPos().subtract(this.getPos());
		final EntityInstances.Modified modified = this.getInstances().merge(other.getInstances(), otherOffset);

		if (modified.instances().getWidth() > this.getMaxWidth()) return false;

		this.setInstances(modified.instances());

		this.calculateDimensions();
		this.setPosition(this.getPos().add(modified.offset()));

		if (other.getWorld() instanceof ServerWorld) other.discard();

		return true;
	}

	@SuppressWarnings("BooleanMethodIsAlwaysInverted")
	protected boolean canMerge(T other) {
		return this.getInstances().size() + other.getInstances().size() < this.getMaxGroups() && this.getVelocity().lengthSquared() < 0.01d;
	}

	protected void removeInstance(int i) {
		if (this.getInstances().size() == 1) this.discard();

		final EntityInstances.Modified modified = this.getInstances().remove(i);
		this.setInstances(modified.instances());

		this.calculateDimensions();
		this.setPosition(this.getPos().add(modified.offset()));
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

	@Override
	protected void readCustomData(ReadView view) {
		this.setInstances(view.read(INSTANCES_KEY, EntityInstances.CODEC).orElse(EntityInstances.DEFAULT));
	}

	@Override
	protected void writeCustomData(WriteView view) {
		view.put(INSTANCES_KEY, EntityInstances.CODEC, this.getInstances());
	}

	public void igniteEntity(Entity entity, float addedTicks, float maxFireTime) {
		if (entity.isFireImmune()) return;

		final int currentFireTicks = Math.max(entity.getFireTicks(), 0);

		final int newFireTicks = (int)Math.min(maxFireTime * 20f, currentFireTicks + (this.getCollisionCheckInterval() + 1f) * addedTicks);
		entity.setOnFireForTicks(newFireTicks);
	}
}

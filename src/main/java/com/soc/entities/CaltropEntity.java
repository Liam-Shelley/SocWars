package com.soc.entities;

import com.soc.entities.util.*;
import com.soc.items.util.ModItems;
import com.soc.util.ModDamageTypes;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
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

import java.util.*;
import java.util.stream.IntStream;

import static com.soc.lib.SocWarsLib.damageSource;

public class CaltropEntity extends Entity implements Ownable, PreExplosion, CanHitInContext { //Maybe subclass into a MultipartEntity or something? There's so much going on in here
    private static final TrackedData<CaltropInstances> INSTANCES = DataTracker.registerData(CaltropEntity.class, ModTrackedData.CALTROP_INSTANCES);

    private static final String INSTANCES_KEY = "instances";
    private static final String OWNER_KEY = "owner";

    private static final int MAX_INSTANCES = 20;
    private static final float MAX_WIDTH = 3f;

    private static final int COLLISION_CHECK_INTERVAL = 4;
    private static final int MAX_COLLISIONS = 3;
    public static final float WIDTH_COLLISION_SCALE = 2.5f;
    public static final float HEIGHT_COLLISION_SCALE = 2f;

    private LazyEntityReference<Entity> owner = null;

    public CaltropEntity(EntityType<CaltropEntity> entityType, World world) {
        super(entityType, world);
        this.setInstances(CaltropInstances.DEFAULT);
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
        this.tickBlockCollision();
        this.tickEntityCollisions();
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
    public boolean canHit(Entity interactor, Vec3d interactionStartPos, Vec3d viewDirection, Vec3d interactionEndPos) {
        return this.extracted(interactionStartPos, interactionEndPos);
    }

    private boolean extracted(Vec3d interactionStartPos, Vec3d interactionEndPos) {
        if (this.missedFullBox(interactionStartPos, interactionEndPos)) return false;

        for (Vec3d instance : this.getInstances().instances()) {
            final Optional<Vec3d> raycast = this.getType().getDimensions().getBoxAt(this.getPos().add(instance)).raycast(interactionStartPos, interactionEndPos);
            if (raycast.isPresent()) return true;
        }

        return false;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!player.getWorld().isClient && hand == Hand.MAIN_HAND && player.getStackInHand(hand).isEmpty() && player.equals(this.getOwner())) {
            final Optional<Integer> targetedInstance = this.getTargetedInstance(player);
            if (targetedInstance.isPresent()) {
                this.removeInstance(targetedInstance.get());
                player.giveOrDropStack(new ItemStack(ModItems.CALTROPS));
                return ActionResult.SUCCESS;
            }
        }

        return super.interact(player, hand);
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity playerEntity) {
            final Optional<Integer> targetedInstance = this.getTargetedInstance(playerEntity);
            if (targetedInstance.isPresent()) {
                playerEntity.damage(world, damageSource(world, ModDamageTypes.CALTROP, this, this.getOwner()), 3f);

                final float removalChance = playerEntity.getStackInHand(Hand.MAIN_HAND).isIn(ItemTags.PICKAXES) ? 0.75f : 0.25f;

                if (world.random.nextFloat() < removalChance) {
                    final Vec3d pos = this.getPos().add(this.getInstances().instances().get(targetedInstance.get()));
                    world.spawnEntity(new ItemEntity(world, pos.x, pos.y, pos.z, new ItemStack(ModItems.CALTROPS)));

                    this.removeInstance(targetedInstance.get());
                }
            }
        }

        return false;
    }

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

    @Override
    public void beforeExplosion() {
        this.split();
    }

    private void split() {
        for (int i = this.getInstances().instances().size() - 1; i > 0; i--) {
            this.getWorld().spawnEntity(new CaltropEntity(this.getOwner(), this.getPos().add(this.getInstances().instances().get(i))));
        }

        final Vec3d offset = this.getInstances().instances().getFirst();
        this.setPosition(this.getPos().subtract(offset));

        this.setInstances(CaltropInstances.DEFAULT);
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

        final Entity owner = this.getOwner();

        final List<LivingEntity> nearbyEntities = (List<LivingEntity>)(Object)this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(1d), entity -> entity instanceof LivingEntity);
        for (LivingEntity nearbyEntity : nearbyEntities) {
            int collisions = this.checkCollision(nearbyEntity, MAX_COLLISIONS);
            if (collisions > 0) {
                collisions = this.checkCollisionsForNearbyClusters(collisions, nearbyEntity);

                nearbyEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 15 + COLLISION_CHECK_INTERVAL, collisions - 1, false, true));
                if (this.getWorld() instanceof ServerWorld serverWorld && nearbyEntity.hurtTime == 0) {
                    nearbyEntity.damage(serverWorld, damageSource(serverWorld, ModDamageTypes.CALTROP, this, owner), collisions * 0.4f);
                }
            }
        }
	}

	private int checkCollisionsForNearbyClusters(int currentCollisions, LivingEntity nearbyEntity) { //Actually seems to work flawlessly woohoo! I mean it probably does check all touching caltrop clusters as many times as there are clusters but oh well it shouldn't be an issue
        if (currentCollisions >= MAX_COLLISIONS) return currentCollisions;

        final Iterator<CaltropEntity> nearbyCaltrops = this.getNearbyCaltrops().iterator();

        while (currentCollisions < MAX_COLLISIONS && nearbyCaltrops.hasNext()) {
            currentCollisions += nearbyCaltrops.next().checkCollision(nearbyEntity, MAX_COLLISIONS - currentCollisions);
        }
        
        return currentCollisions;
	}

    private int checkCollision(LivingEntity nearbyEntity, int maxCollisions) {
        final float width = this.getType().getWidth() * 0.5f * WIDTH_COLLISION_SCALE;
        final float height = this.getType().getHeight() * HEIGHT_COLLISION_SCALE;

        int collisions = 0;

        for (Vec3d instance : this.getInstances().instances()) {
            if (nearbyEntity.getBoundingBox().intersects(this.getX() + instance.x - width, this.getY() + instance.y, this.getZ() + instance.z - width, this.getX() + instance.x + width, this.getY() + instance.y + height, this.getZ() + instance.z + width) && ++collisions >= maxCollisions) return collisions;
        }

        return collisions;
	}

    private void attemptMerge() {
        final List<CaltropEntity> nearbyCaltrops = this.getNearbyCaltrops();
        for (CaltropEntity nearbyCaltrop : nearbyCaltrops) {
            if (this.getBoundingBox().intersects(
                    nearbyCaltrop.getBoundingBox().minX - MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().minY - 0.5d,
                    nearbyCaltrop.getBoundingBox().minZ - MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().maxX + MAX_WIDTH,
                    nearbyCaltrop.getBoundingBox().maxY + 0.5d,
                    nearbyCaltrop.getBoundingBox().maxZ + MAX_WIDTH
            )) {
                if (nearbyCaltrop.merge(this)) return;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<CaltropEntity> getNearbyCaltrops() {
        return (List<CaltropEntity>)(Object)this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(MAX_WIDTH), entity -> entity.getType() == ModEntities.CALTROP/* && entity.getVelocity().lengthSquared() < 0.01d*/);
    }

    private boolean merge(CaltropEntity other) {
        if (this.getInstances().size() + other.getInstances().size() > MAX_INSTANCES || this.getVelocity().lengthSquared() > 0.01d || !Objects.equals(this.getOwner(), other.getOwner())) return false;

        final Vec3d otherOffset = other.getPos().subtract(this.getPos());
        final CaltropInstances.Modified modified = this.getInstances().merge(other.getInstances(), otherOffset);

        if (modified.instances().getWidth() > MAX_WIDTH) return false;

        this.setInstances(modified.instances());

        this.calculateDimensions();
        this.setPosition(this.getPos().add(modified.offset()));

        if (other.getWorld() instanceof ServerWorld) other.discard();

        return true;
    }

    private void removeInstance(int i) {
        if (this.getInstances().size() == 1) this.discard();

        final CaltropInstances.Modified modified = this.getInstances().remove(i);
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

    private void setOwner(Entity owner) {
        this.owner = owner == null ? null : new LazyEntityReference<>(owner);
    }

    @Override
    public @Nullable Entity getOwner() {
        return this.owner == null ? null : this.owner.resolve(this.getWorld(), Entity.class);
    }
}

package com.soc.entities;

import com.soc.entities.util.CaltropInstances;
import com.soc.entities.util.ModEntities;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.world.World;

public class CaltropEntity extends Entity {
    public CaltropEntity(EntityType<CaltropEntity> entityType, World world) {
        super(entityType, world);
        this.instances = CaltropInstances.newDefault();
    }

    public CaltropEntity(LivingEntity user) {
        this(ModEntities.CALTROP, user.getWorld());
    }

    private final CaltropInstances instances;

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {

    }

    @Override
    public void tick() {
        this.applyGravity();
        super.tick();
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readCustomData(ReadView view) {

    }

    @Override
    protected void writeCustomData(WriteView view) {

    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return super.getDimensions(pose);
    }

    @Override
    public void calculateDimensions() {
        super.calculateDimensions();
    }
}

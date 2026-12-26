package com.soc.renderer.entity;

import com.soc.entities.GroupedEntity;
import com.soc.renderstate.GroupedEntityRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public abstract class GroupedEntityRenderer<T extends GroupedEntity<T>, S extends GroupedEntityRenderState> extends EntityRenderer<T, S> {
	private final EntityRenderState dummyRenderState;

	protected GroupedEntityRenderer(EntityRendererFactory.Context context, EntityType<? extends T> entityType) {
		super(context);

		dummyRenderState = new EntityRenderState();
		dummyRenderState.width = entityType.getWidth();
		dummyRenderState.height = entityType.getHeight();
	}

	@Override
	public final void render(S state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		if (state.hitbox != null) {
			this.renderHitboxes(state, matrices, vertexConsumers);
		}

		super.render(state, matrices, vertexConsumers, light);

		this.updateBuffers(vertexConsumers);

		for (int i = 0; i < state.instances.size(); i++) {
			matrices.push();

			matrices.translate(state.instances.get(i));
			this.render(state, matrices, vertexConsumers, light, i);

			matrices.pop();
		}

		if (state.onFireInstanced) {
			this.renderFire(state, matrices, vertexConsumers);
		}
	}

	protected abstract void updateBuffers(VertexConsumerProvider vertexConsumers);

	protected abstract void render(S state, MatrixStack matrices, VertexConsumerProvider buffer, int light, int instance);

	private void renderFire(S state, MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
		final EntityRenderDispatcher entityRenderDispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
		final Quaternionf rotation = MathHelper.rotateAround(MathHelper.Y_AXIS, entityRenderDispatcher.getRotation(), new Quaternionf());

		for (Vec3d instance : state.instances) {
			matrices.push();

			matrices.translate(instance);
			entityRenderDispatcher.renderFire(matrices, vertexConsumers, this.dummyRenderState, rotation); //Ditto with below; would avoid needing the dummy render state

			matrices.pop();
		}
	}

	private void renderHitboxes(S state, MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
		final VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
		final float hitboxWidth = state.entityType.getWidth() * 0.5f; //Maybe I should just fix width and height in the state and store the modified one as a separate set of variables
		final float effectBoxWidth = hitboxWidth * 2.5f;
		final float hitboxHeight = state.entityType.getHeight();
		final float effectBoxHeight = hitboxHeight * 2f;

		for (Vec3d instance : state.instances) {
			matrices.push();

			matrices.translate(instance);
			if (state.instances.size() > 1) VertexRendering.drawBox(
					matrices, vertexConsumer, -hitboxWidth, 0d, -hitboxWidth, hitboxWidth, hitboxHeight, hitboxWidth, 0.2f, 1f, 0.2f, 1f
			);
			VertexRendering.drawBox(
					matrices, vertexConsumer, -effectBoxWidth, 0d, -effectBoxWidth, effectBoxWidth, effectBoxHeight, effectBoxWidth, 1f, 0.2f, 0.2f, 1f
			);

			matrices.pop();
		}
	}

	@Override
	public void updateRenderState(T entity, S state, float tickProgress) {
		super.updateRenderState(entity, state, tickProgress);
		state.instances = entity.getInstances().instances();
		state.onFireInstanced = state.onFire;
		state.onFire = false;
	}
}

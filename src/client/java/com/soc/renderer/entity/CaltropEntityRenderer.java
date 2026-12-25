package com.soc.renderer.entity;

import com.soc.SocWars;
import com.soc.entities.CaltropEntity;
import com.soc.model.CaltropModel;
import com.soc.model.EntityModelLayers;
import com.soc.renderstate.CaltropEntityRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import static com.soc.entities.CaltropEntity.HEIGHT_COLLISION_SCALE;
import static com.soc.entities.CaltropEntity.WIDTH_COLLISION_SCALE;

public class CaltropEntityRenderer extends EntityRenderer<CaltropEntity, CaltropEntityRenderState> {
    private final CaltropModel model;

    public CaltropEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new CaltropModel(context.getPart(EntityModelLayers.CALTROP));
    }

    @Override
    public CaltropEntityRenderState createRenderState() {
        return new CaltropEntityRenderState();
    }

    @Override
    public void render(CaltropEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        final VertexConsumer buffer = vertexConsumers.getBuffer(this.getRenderLayer());

        super.render(state, matrices, vertexConsumers, light);

        if (state.hitbox != null) {
            renderHitboxes(state, matrices, vertexConsumers);
        }

        for (Vec3d instance : state.instances) {
            matrices.push();

            matrices.translate(instance);
            this.model.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        }

        if (state.onFireInstanced) {
            renderFire(state, matrices, vertexConsumers);
        }
    }

    private static void renderFire(CaltropEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
        final EntityRenderDispatcher entityRenderDispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
        final Quaternionf rotation = MathHelper.rotateAround(MathHelper.Y_AXIS, entityRenderDispatcher.getRotation(), new Quaternionf());

        final EntityRenderState dummyRenderState = new EntityRenderState();
        dummyRenderState.width = state.entityType.getWidth();
        dummyRenderState.height = state.entityType.getHeight();

        for (Vec3d instance : state.instances) {
            matrices.push();

            matrices.translate(instance);
            entityRenderDispatcher.renderFire(matrices, vertexConsumers, dummyRenderState, rotation);

            matrices.pop();
        }
    }

    private static void renderHitboxes(CaltropEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
        final VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
        final float hitboxWidth = state.entityType.getWidth() * 0.5f ;
        final float effectBoxWidth = hitboxWidth * WIDTH_COLLISION_SCALE;
        final float hitboxHeight = state.entityType.getHeight();
        final float effectBoxHeight = hitboxHeight * HEIGHT_COLLISION_SCALE;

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

    //@Override
    //protected void appendHitboxes(CaltropEntity entity, ImmutableList.Builder<EntityHitbox> builder, float tickProgress) {
    //    for (EnderDragonPart enderDragonPart : enderDragonEntity.getBodyParts()) {
    //        EntityHitbox entityHitbox = new EntityHitbox(
    //                box.minX - enderDragonPart.getX(),
    //                box.minY - enderDragonPart.getY(),
    //                box.minZ - enderDragonPart.getZ(),
    //                box.maxX - enderDragonPart.getX(),
    //                box.maxY - enderDragonPart.getY(),
    //                box.maxZ - enderDragonPart.getZ(),
    //                (float)(d + MathHelper.lerp(f, enderDragonPart.lastRenderX, enderDragonPart.getX())),
    //                (float)(e + MathHelper.lerp(f, enderDragonPart.lastRenderY, enderDragonPart.getY())),
    //                (float)(g + MathHelper.lerp(f, enderDragonPart.lastRenderZ, enderDragonPart.getZ())),
    //                0.25F,
    //                1.0F,
    //                0.0F
    //        );
    //        builder.add(entityHitbox);
    //    }
    //}

    private RenderLayer getRenderLayer() {
        return RenderLayer.getEntitySolid(Identifier.of(SocWars.MOD_ID, "textures/entity/powerup.png"));
    }

    @Override
    protected void renderLabelIfPresent(CaltropEntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {}

    @Override
    public void updateRenderState(CaltropEntity entity, CaltropEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        state.instances = entity.getInstances().instances();
        state.onFireInstanced = state.onFire;
        state.onFire = false;
    }
}

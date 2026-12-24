package com.soc.renderer.entity;

import com.soc.SocWars;
import com.soc.entities.CaltropEntity;
import com.soc.model.CaltropModel;
import com.soc.model.EntityModelLayers;
import com.soc.renderstate.CaltropEntityRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityHitbox;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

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
        super.render(state, matrices, vertexConsumers, light);

        matrices.push();
        matrices.translate(0f, -0.75f, 0f);

        for (Vec3d instance : state.instances) {
            matrices.push();

            matrices.translate(instance);

            this.model.render(matrices, vertexConsumers.getBuffer(this.getRenderLayer()), light, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        }
        matrices.pop();
    }

    private RenderLayer getRenderLayer() {
        return RenderLayer.getEntitySolid(Identifier.of(SocWars.MOD_ID, "textures/entity/powerup.png"));
    }

    @Override
    protected void renderLabelIfPresent(CaltropEntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {}

    @Override
    public void updateRenderState(CaltropEntity entity, CaltropEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        state.instances = entity.getInstances().instances();
    }
}

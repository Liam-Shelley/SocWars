package com.soc.renderer.entity;

import com.soc.SocWars;
import com.soc.entities.CaltropEntity;
import com.soc.entities.HandGrenadeEntity;
import com.soc.model.EntityModelLayers;
import com.soc.model.HandGrenadeModel;
import com.soc.renderstate.CaltropEntityRenderState;
import com.soc.renderstate.HandGrenadeRenderState;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CaltropEntityRenderer extends EntityRenderer<CaltropEntity, CaltropEntityRenderState> {
    private final HandGrenadeModel model;

    public CaltropEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new HandGrenadeModel(context.getPart(EntityModelLayers.HAND_GRENADE));
    }

    @Override
    public CaltropEntityRenderState createRenderState() {
        return new CaltropEntityRenderState();
    }

    protected Model getModel() {
        return this.model;
    }

    @Override
    public void render(CaltropEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        super.render(state, matrices, vertexConsumers, light);

        matrices.push();

        this.getModel().render(matrices, vertexConsumers.getBuffer(this.getRenderLayer()), light, OverlayTexture.DEFAULT_UV);

        matrices.pop();
    }

    protected RenderLayer getRenderLayer() {
        return RenderLayer.getEntitySolid(Identifier.of(SocWars.MOD_ID, "textures/entity/hand_grenade.png"));
    }

    @Override
    protected void renderLabelIfPresent(CaltropEntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {}

    @Override
    public void updateRenderState(CaltropEntity entity, CaltropEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
    }
}

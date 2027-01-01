package com.soc.renderer.entity;

import com.soc.SocWars;
import com.soc.entities.CaltropEntity;
import com.soc.entities.util.ModEntities;
import com.soc.model.CaltropModel;
import com.soc.model.EntityModelLayers;
import com.soc.renderstate.CaltropEntityRenderState;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CaltropEntityRenderer extends GroupedEntityRenderer<CaltropEntity, CaltropEntityRenderState> {
    private final CaltropModel model;
    private VertexConsumer buffer;

    public CaltropEntityRenderer(EntityRendererFactory.Context context) {
        super(context, ModEntities.CALTROP); //Curious that the instance fields seem to be initialised after constructor calls
        this.model = new CaltropModel(context.getPart(EntityModelLayers.CALTROP));
    }

    @Override
    public CaltropEntityRenderState createRenderState() {
        return new CaltropEntityRenderState();
    }

    @Override
    public void render(CaltropEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int instance) {
        this.model.render(matrices, this.buffer, light, OverlayTexture.DEFAULT_UV);
    }

    @Override
    protected void updateBuffers(VertexConsumerProvider vertexConsumers) {
        this.buffer = vertexConsumers.getBuffer(getRenderLayer());
    }

    private static RenderLayer getRenderLayer() {
        return RenderLayer.getEntitySolid(Identifier.of(SocWars.MOD_ID, "textures/entity/caltrops.png"));
    }

    @Override
    protected void renderLabelIfPresent(CaltropEntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {}
}

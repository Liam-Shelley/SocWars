package com.soc.renderer.entity;

import com.soc.entities.DecoyEntity;
import com.soc.model.DecoyEntityModel;
import com.soc.renderstate.DecoyRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.ArmorEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public class DecoyEntityRenderer extends BipedEntityRenderer<DecoyEntity, DecoyRenderState, DecoyEntityModel> {
    final ItemModelManager itemModelManager;

    final ArmorFeatureRenderer<DecoyRenderState, DecoyEntityModel, ArmorEntityModel<DecoyRenderState>> slimArmourRenderer;
    final ArmorFeatureRenderer<DecoyRenderState, DecoyEntityModel, ArmorEntityModel<DecoyRenderState>> wideArmourRenderer;

    @Nullable Text underLabel;

    public DecoyEntityRenderer(EntityRendererFactory.Context context) {
        super(
                context,
                new DecoyEntityModel(MinecraftClient.getInstance().getLoadedEntityModels().getModelPart(EntityModelLayers.PLAYER)),
                new DecoyEntityModel(MinecraftClient.getInstance().getLoadedEntityModels().getModelPart(EntityModelLayers.PLAYER_SLIM)), //Hate this but screw you AgeableMobEntityRenderer
                0.5f
        );
        this.itemModelManager = context.getItemModelManager();

        this.slimArmourRenderer = new ArmorFeatureRenderer<>(
                this,
                new ArmorEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM_INNER_ARMOR)),
                new ArmorEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM_OUTER_ARMOR)),
                context.getEquipmentRenderer()
        );
        this.wideArmourRenderer = new ArmorFeatureRenderer<>(
                this,
                new ArmorEntityModel<>(context.getPart(EntityModelLayers.PLAYER_INNER_ARMOR)),
                new ArmorEntityModel<>(context.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)),
                context.getEquipmentRenderer()
        );

        this.addFeature(this.wideArmourRenderer);
    }

    @Override
    public void render(DecoyRenderState livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        super.render(livingEntityRenderState, matrixStack, vertexConsumerProvider, i);
    }

    @Override
    public Identifier getTexture(DecoyRenderState state) {
        return state.getSkin();
    }

    @Override
    public DecoyRenderState createRenderState() {
        return new DecoyRenderState();
    }

    @Override
    protected void renderLabelIfPresent(DecoyRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        if (this.underLabel != null) {
            matrices.push();

            super.renderLabelIfPresent(state, underLabel, matrices, vertexConsumers, light);
            matrices.translate(0.0F, 9.0F * 1.15F * 0.025F, 0.0F);

            super.renderLabelIfPresent(state, text, matrices, vertexConsumers, light);

            matrices.pop();
        } else {
            super.renderLabelIfPresent(state, text, matrices, vertexConsumers, light);
        }
    }

    @Override
    protected void scale(DecoyRenderState playerEntityRenderState, MatrixStack matrixStack) {
        matrixStack.scale(0.9375f, 0.9375f, 0.9375f); //Not 100% sure why the PlayerEntityRenderer does this but cool guess this now makes it the same as the playerentities
    }

    @Override
    public void updateRenderState(DecoyEntity entity, DecoyRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        state.update(entity);

        state.baby = state.slim; //Yeah I hate this I just hijacked the baby/adult for slim/wide because of the stupid way that the model is set in AgeableMobEntityRenderer

        this.features.remove(this.slimArmourRenderer);
        this.features.remove(this.wideArmourRenderer);
        this.features.add(state.slim ? this.slimArmourRenderer : this.wideArmourRenderer); //Surely I can find a better way to do this

        final PlayerEntity player = (PlayerEntity)MinecraftClient.getInstance().world.getEntity(entity.getPlayer());
        if (player != null) {
            final ScoreboardObjective scoreboardObjective = player.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
            if (scoreboardObjective != null) {
                final ReadableScoreboardScore readableScoreboardScore = player.getScoreboard().getScore(player, scoreboardObjective);
                final Text variableText = ReadableScoreboardScore.getFormattedScore(readableScoreboardScore, scoreboardObjective.getNumberFormatOr(StyledNumberFormat.EMPTY));
                this.underLabel = Text.empty().append(variableText).append(ScreenTexts.SPACE).append(scoreboardObjective.getDisplayName());
            } else {
                this.underLabel = null;
            }
        } else {
            this.underLabel = null;
        }
    }
}

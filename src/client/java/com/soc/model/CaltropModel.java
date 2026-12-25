package com.soc.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;

// Made with Blockbench 5.1.4
// Exported for Minecraft version 1.17+ for Yarn
// Paste this class into your mod and generate all required imports
public class CaltropModel extends EntityModel<EntityRenderState> {
	public CaltropModel(ModelPart part) {
		super(part);
	}

	public static TexturedModelData getTexturedModelData() {
		final ModelData modelData = new ModelData();
		final ModelPartData modelPartData = modelData.getRoot();
		final ModelPartData bb_main = modelPartData.addChild("bb_main", ModelPartBuilder.create(), ModelTransform.origin(0f, 0f, 0f));

		final ModelPartData cube_r1 = bb_main.addChild("cube_r1", ModelPartBuilder.create().uv(8, 0).cuboid(-1f, 0f, -1f, 2f, 6f, 1.5f, new Dilation(0f)), ModelTransform.of(0f, 3f, 0f, -1.9199f, 1.8762f, 0f));

		final ModelPartData cube_r2 = bb_main.addChild("cube_r2", ModelPartBuilder.create().uv(0, 8).cuboid(-1f, 0f, -1f, 2f, 6f, 1.5f, new Dilation(0f)), ModelTransform.of(0f, 3f, 0f, -1.9199f, -2.3126f, 0f));

		final ModelPartData cube_r3 = bb_main.addChild("cube_r3", ModelPartBuilder.create().uv(8, 8).cuboid(-1f, 0.5f, -1f, 2f, 6f, 1.5f, new Dilation(0f)), ModelTransform.of(0f, 2f, 0f, 0f, 0.0436f, 0f));

		final ModelPartData cube_r4 = bb_main.addChild("cube_r4", ModelPartBuilder.create().uv(0, 0).cuboid(-1f, 0f, -1f, 2f, 6f, 1.5f, new Dilation(0f)), ModelTransform.of(0f, 3f, 0f, -1.9199f, -0.2182f, 0f));
		return TexturedModelData.of(modelData, 16, 16);
	}
}
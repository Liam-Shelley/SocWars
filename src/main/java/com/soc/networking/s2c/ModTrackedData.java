package com.soc.networking.s2c;

import com.soc.SocWars;
import com.soc.networking.ModPacketCodecs;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricTrackedDataRegistry;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.util.Identifier;

import java.util.UUID;

public interface ModTrackedData {
	TrackedDataHandler<UUID> UUID = TrackedDataHandler.create(ModPacketCodecs.NULLABLE_UUID);

	static void initialise() {
		FabricTrackedDataRegistry.register(Identifier.of(SocWars.MOD_ID, "uuid"), UUID);
	}
}

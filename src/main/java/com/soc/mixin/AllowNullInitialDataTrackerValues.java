package com.soc.mixin;

import net.minecraft.entity.data.DataTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DataTracker.Entry.class)
public class AllowNullInitialDataTrackerValues {
	@Redirect(method = "isUnchanged", at = @At(value = "INVOKE", target = "Ljava/lang/Object;equals(Ljava/lang/Object;)Z"))
	private boolean socwars$allowNullInitialDataTrackerValue(Object instance, Object o) {
		return o.equals(instance);
	}
}

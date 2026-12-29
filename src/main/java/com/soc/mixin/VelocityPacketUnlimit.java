package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityVelocityUpdateS2CPacket.class)
public abstract class VelocityPacketUnlimit {
	@Mutable
	@Shadow
	@Final
	private int velocityX;

	@Mutable
	@Shadow
	@Final
	private int velocityY;

	@Mutable
	@Shadow
	@Final
	private int velocityZ;

	@Redirect(method = "<init>(ILnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;clamp(DDD)D"))
	private double socwars$uncapVelocity(double value, double min, double max) {
		return value;
	}

	@Expression("(int)(? * 8000.0)")
	@ModifyExpressionValue(method = "<init>(ILnet/minecraft/util/math/Vec3d;)V", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 0))
	private int socwars$storeHighVelocityX(int original, @Local(type = double.class, ordinal = 1) double e) {
		return Float.floatToIntBits((float)e);
	}

	@Expression("(int)(? * 8000.0)")
	@ModifyExpressionValue(method = "<init>(ILnet/minecraft/util/math/Vec3d;)V", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
	private int socwars$storeHighVelocityY(int original, @Local(type = double.class, ordinal = 2) double e) {
		return Float.floatToIntBits((float)e);
	}

	@Expression("(int)(? * 8000.0)")
	@ModifyExpressionValue(method = "<init>(ILnet/minecraft/util/math/Vec3d;)V", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 2))
	private int socwars$storeHighVelocityZ(int original, @Local(type = double.class, ordinal = 3) double e) {
		return Float.floatToIntBits((float)e);
	}

	@Redirect(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketByteBuf;writeShort(I)Lnet/minecraft/network/PacketByteBuf;"))
	private PacketByteBuf socwars$writeHighVelocity(PacketByteBuf instance, int i) {
		instance.writeInt(i);
		return instance;
	}

	@Redirect(method = "<init>(Lnet/minecraft/network/PacketByteBuf;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketByteBuf;readShort()S"))
	private short socwars$cancelReadLowVelocity(PacketByteBuf instance) {
		return 0;
	}

	@Inject(method = "<init>(Lnet/minecraft/network/PacketByteBuf;)V", at = @At("TAIL"))
	private void socwars$readHighVelocity(PacketByteBuf buf, CallbackInfo ci) {
		this.velocityX = buf.readInt();
		this.velocityY = buf.readInt();
		this.velocityZ = buf.readInt();
	}

	@Inject(method = "getVelocityX", at = @At("HEAD"), cancellable = true)
	private void socwars$getHighVelocityX(CallbackInfoReturnable<Double> cir) {
		cir.setReturnValue((double)Float.intBitsToFloat(this.velocityX));
	}

	@Inject(method = "getVelocityY", at = @At("HEAD"), cancellable = true)
	private void socwars$getHighVelocityY(CallbackInfoReturnable<Double> cir) {
		cir.setReturnValue((double)Float.intBitsToFloat(this.velocityY));
	}

	@Inject(method = "getVelocityZ", at = @At("HEAD"), cancellable = true)
	private void socwars$getHighVelocityZ(CallbackInfoReturnable<Double> cir) {
		cir.setReturnValue((double)Float.intBitsToFloat(this.velocityZ));
	}
}
package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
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

	@Expression("3.9")
	@Inject(method = "<init>(ILnet/minecraft/util/math/Vec3d;)V", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1), cancellable = true)
	private void socwars$storeHighVelocity(int entityId, Vec3d velocity, CallbackInfo ci) {
		ci.cancel();
		this.velocityX = Float.floatToIntBits((float)velocity.x);
		this.velocityY = Float.floatToIntBits((float)velocity.y);
		this.velocityZ = Float.floatToIntBits((float)velocity.z);
	}

	@Redirect(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketByteBuf;writeShort(I)Lnet/minecraft/network/PacketByteBuf;"))
	private PacketByteBuf socwars$writeHighVelocity(PacketByteBuf instance, int i) {
		instance.writeInt(i);
		return instance;
	}

	@Inject(method = "<init>(Lnet/minecraft/network/PacketByteBuf;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketByteBuf;readShort()S", ordinal = 0), cancellable = true)
	private void socwars$readHighVelocity(PacketByteBuf buf, CallbackInfo ci) {
		ci.cancel();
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
package com.soc.items.components;

import com.mojang.serialization.Codec;
import com.soc.util.ModDamageTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import static com.soc.lib.SocWarsLib.damageSource;

public record GlassArmourComponent() implements ArmourHitComponent {
	public static final GlassArmourComponent INSTANCE = new GlassArmourComponent();

	public static final Codec<GlassArmourComponent> CODEC = Codec.unit(INSTANCE);

	@Override
	public boolean hit(ItemStack stack, LivingEntity wearer, World world, DamageSource source) {
		if (world instanceof ServerWorld serverWorld && !source.isOf(ModDamageTypes.GLASS_ARMOUR)) {
			final DamageSource glassSource = damageSource(serverWorld, ModDamageTypes.GLASS_ARMOUR, wearer);
			final float baseAmount = world.random.nextFloat();

			if (source.getAttacker() != null) source.getAttacker().damage(serverWorld, glassSource, baseAmount * 0.25f + 1f);

			wearer.damage(serverWorld, glassSource, baseAmount * 0.2f + 0.5f);
		}

		return true;
	}
}

package com.soc.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.soc.game.manager.AbstractGameManager;
import com.soc.game.manager.GamesManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;

import static com.soc.items.util.ModItemFunctions.rotatePlayerInventories;

public record ReinventoriumWandComponent(float range) implements ItemHitComponent, ItemUseComponent {
	public static final Codec<ReinventoriumWandComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.FLOAT.fieldOf("range").orElse(150f).forGetter(ReinventoriumWandComponent::range)
	).apply(instance, ReinventoriumWandComponent::new));

	@Override
	public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker instanceof ServerPlayerEntity player1 && target instanceof ServerPlayerEntity player2) {
			stack.damage(1, attacker, attacker.getActiveHand());
			rotatePlayerInventories(player1, player2);
			player2.getItemCooldownManager().set(stack, 5 * 20);
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public ActionResult use(World world, PlayerEntity user, Hand hand) {
		if (world.isClient) return ActionResult.SUCCESS;

		final List<ServerPlayerEntity> players = GamesManager.getInstance().getGame(user).map(AbstractGameManager::getAlivePlayers).orElse((List<ServerPlayerEntity>)(Object)world.getOtherEntities(null, new Box(user.getX() - this.range, user.getY() - this.range, user.getZ() - this.range, user.getX() + this.range, user.getY() + this.range, user.getZ() + this.range), entity -> entity instanceof ServerPlayerEntity player && player.getGameMode().isSurvivalLike()));

		Collections.shuffle(players); //Safe because either way a new mutable list is created

		return rotatePlayerInventories(players) ? ActionResult.SUCCESS : ActionResult.FAIL;
	}
}

package com.soc.player;

import com.soc.networking.c2s.RequestOpenQueueScreenPayload;
import com.soc.resourcedata.listeners.ChestLootData;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class KeyBindings {
	public static final String CATEGORY = "category.socwars";
	public static final String DEBUG_CATEGORY = "category.socwars.debug";

	public static final Map<KeyBinding, Consumer<MinecraftClient>> KEY_BINDINGS = new HashMap<>();

	public static KeyBinding registerBinding(String name, int key, String category, Consumer<MinecraftClient> callback) {
		final KeyBinding binding = new KeyBinding("key.socwars." + name, InputUtil.Type.KEYSYM, key, category);

		KEY_BINDINGS.put(KeyBindingHelper.registerKeyBinding(binding), callback);

		return binding;
	}

	public static KeyBinding registerKey(String name, int key, String category) {
		final KeyBinding binding = new KeyBinding("key.socwars." + name, InputUtil.Type.KEYSYM, key, category);
		return KeyBindingHelper.registerKeyBinding(binding);
	}

	public static final KeyBinding PRINT_HELD_COMPONENTS = registerBinding(
			"print_held_components",
			GLFW.GLFW_KEY_H,
			DEBUG_CATEGORY,
			client -> {
				final ClientPlayerEntity player = MinecraftClient.getInstance().player;
				final ItemStack stack = player.getStackInHand(Hand.MAIN_HAND);
				stack.getComponents().forEach(component -> player.sendMessage(Text.literal(component.toString()), false));

				player.sendMessage(ChestLootData.INSTANCE.createDebugMessage(stack.getItem()), false);
			}
	);
	public static final KeyBinding SHOW_CHEST_LOOT_DATA = registerKey(
			"show_chest_loot_data",
			GLFW.GLFW_KEY_H,
			DEBUG_CATEGORY
	);
	public static final KeyBinding OPEN_QUEUE_SCREEN = registerBinding(
			"open_queue_screen",
			GLFW.GLFW_KEY_U,
			CATEGORY,
			client -> ClientPlayNetworking.send(new RequestOpenQueueScreenPayload())
	);
	public static final KeyBinding HOLD_SNEAK = registerBinding(
			"hold_sneak",
			GLFW.GLFW_KEY_RIGHT_BRACKET,
			CATEGORY,
			client -> {
				if (allowHoldSneak()) MinecraftClient.getInstance().options.sneakKey.setPressed(!MinecraftClient.getInstance().options.sneakKey.isPressed()); //Yeah this looks cooked but I'm modifying it in a mixin
			}
	);

	private static boolean allowHoldSneak() {
		return true;
	}

	public static void initialise() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> KEY_BINDINGS.forEach((keyBinding, callback) -> {
			while (keyBinding.wasPressed()) callback.accept(client);
		}));
	}
}

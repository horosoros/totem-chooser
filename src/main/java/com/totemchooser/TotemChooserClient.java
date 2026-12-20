package com.totemchooser;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TotemChooserClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger(TotemSelection.MOD_ID);

	private static KeyBinding openMenuKey;

	@Override
	public void onInitializeClient() {
		TotemSelection.load();

		// Shown in Options > Controls > Key Binds under "Totem Chooser"
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(TotemSelection.MOD_ID, "main"));
		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.totemchooser.open",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_G,
			category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new TotemChooserScreen());
				}
			}
		});
	}
}

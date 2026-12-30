package dev.wildmade.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class WildMadeClient implements ClientModInitializer {
    // Registers the Weldon client-side features.
    private static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        ClientModules.initialize();
        HudOverlay.initialize();
        BlockEspRenderer.initialize();

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.wildmade.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen instanceof ClickGuiScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });
    }
}

package dev.shadress.drixclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class DrixClient implements ClientModInitializer {
    private static KeyBinding openMenu;
    private static boolean fullBrightApplied = false;
    private static double previousGamma = 1.0;
    private static boolean zoomApplied = false;
    private static int previousFov = 70;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.drixclient.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.drixclient.general"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new DrixScreen());
                else if (client.currentScreen instanceof DrixScreen) client.setScreen(null);
            }

            boolean fullBright = DrixScreen.isEnabled("FullBright");
            if (fullBright && !fullBrightApplied) {
                previousGamma = client.options.getGamma().getValue();
                client.options.getGamma().setValue(16.0);
                fullBrightApplied = true;
            } else if (!fullBright && fullBrightApplied) {
                client.options.getGamma().setValue(previousGamma);
                fullBrightApplied = false;
            }

            boolean zoom = DrixScreen.isEnabled("Zoom");
            if (zoom && !zoomApplied) {
                previousFov = client.options.getFov().getValue();
                client.options.getFov().setValue(30);
                zoomApplied = true;
            } else if (!zoom && zoomApplied) {
                client.options.getFov().setValue(previousFov);
                zoomApplied = false;
            }
        });
    }
}

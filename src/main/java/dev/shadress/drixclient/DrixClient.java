package dev.shadress.drixclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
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

        // Real HUD modules: all are rendered by Minecraft's HUD callback.
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(MinecraftClient.getInstance(), context));
    }

    private static void renderHud(MinecraftClient client, DrawContext context) {
        if (client.player == null || client.world == null || client.options.hudHidden) return;

        int x = 8;
        int y = 8;
        int white = 0xFFF2F2F2;
        int gold = 0xFFFFB84D;

        if (DrixScreen.isEnabled("FPS")) {
            drawHudLine(context, client, "FPS: " + client.getCurrentFps(), x, y, gold);
            y += 12;
        }
        if (DrixScreen.isEnabled("Coordinates")) {
            String coords = String.format("XYZ: %d %d %d",
                    (int)Math.floor(client.player.getX()),
                    (int)Math.floor(client.player.getY()),
                    (int)Math.floor(client.player.getZ()));
            drawHudLine(context, client, coords, x, y, white);
            y += 12;
        }
        if (DrixScreen.isEnabled("Direction")) {
            Direction facing = client.player.getHorizontalFacing();
            drawHudLine(context, client, "Facing: " + facing.getName().toUpperCase(), x, y, white);
            y += 12;
        }
        if (DrixScreen.isEnabled("World Time")) {
            long time = Math.floorMod(client.world.getTimeOfDay(), 24000L);
            long hours = (time / 1000 + 6) % 24;
            long minutes = (time % 1000) * 60 / 1000;
            drawHudLine(context, client, String.format("World: %02d:%02d", hours, minutes), x, y, white);
        }

        if (DrixScreen.isEnabled("ArmorHUD")) {
            int armorY = 8;
            for (ItemStack stack : client.player.getInventory().armor) {
                if (!stack.isEmpty()) {
                    String item = stack.getName().getString();
                    if (stack.isDamageable()) {
                        int remaining = stack.getMaxDamage() - stack.getDamage();
                        int percent = Math.max(0, remaining * 100 / stack.getMaxDamage());
                        item += " " + percent + "%";
                    }
                    drawHudLine(context, client, item, 8, armorY, gold);
                    armorY += 12;
                }
            }
        }

        if (DrixScreen.isEnabled("Keystrokes")) {
            int baseX = context.getScaledWindowWidth() - 78;
            int baseY = context.getScaledWindowHeight() - 62;
            drawKey(context, client, "W", baseX + 24, baseY, client.options.forwardKey.isPressed());
            drawKey(context, client, "A", baseX, baseY + 20, client.options.leftKey.isPressed());
            drawKey(context, client, "S", baseX + 24, baseY + 20, client.options.backKey.isPressed());
            drawKey(context, client, "D", baseX + 48, baseY + 20, client.options.rightKey.isPressed());
            drawKey(context, client, "JUMP", baseX + 8, baseY + 40, client.options.jumpKey.isPressed());
        }
    }

    private static void drawHudLine(DrawContext context, MinecraftClient client, String text, int x, int y, int color) {
        int width = client.textRenderer.getWidth(text);
        context.fill(x - 3, y - 2, x + width + 3, y + 10, 0x880D1015);
        context.drawText(client.textRenderer, text, x, y, color, true);
    }

    private static void drawKey(DrawContext context, MinecraftClient client, String label, int x, int y, boolean pressed) {
        int width = label.equals("JUMP") ? 40 : 20;
        context.fill(x, y, x + width, y + 17, pressed ? 0xFFD18A36 : 0xCC171B22);
        context.drawBorder(x, y, width, 17, 0xFF8B704E);
        int textWidth = client.textRenderer.getWidth(label);
        context.drawText(client.textRenderer, label, x + (width - textWidth) / 2, y + 5,
                pressed ? 0xFFFFFFFF : 0xFFD7D7D7, true);
    }
}

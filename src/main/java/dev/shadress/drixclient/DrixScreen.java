package dev.shadress.drixclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DrixScreen extends Screen {
    private final Map<String, Boolean> states = new LinkedHashMap<>();
    private String category = "Render";
    private static final String[][] MODULES = {
            {"Render", "FullBright", "ViewModel", "Swing Animations", "Particles", "Jump Circles", "Trails", "China Hat", "World Time", "Zoom", "No Hurt Cam", "No Fluid"},
            {"HUD", "ArmorHUD", "PotionHUD", "Keystrokes", "TargetHUD", "Totem Tracker", "Item Pickup Logger"},
            {"Combat", "Sprint", "Shift Tap", "Item Swap", "Elytra Swap"},
            {"Misc", "FT Helper", "RW Helper", "RW Joiner", "Auto Duel", "Item Scroller", "Auto Eat", "Auto Reissue", "Auto Invest", "Tape Mouse"},
            {"System", "Streamer Mode", "NameProtect", "Auto Reconnect", "Auto Respawn", "Auto Leave"}
    };

    public DrixScreen() {
        super(Text.literal("DrixClient"));
        for (String[] group : MODULES) for (int i = 1; i < group.length; i++) states.put(group[i], false);
    }

    @Override
    protected void init() {
        clearChildren();
        String[] cats = {"Render", "HUD", "Combat", "Misc", "System"};
        int y = this.height / 2 - 100;
        for (int i = 0; i < cats.length; i++) {
            final String name = cats[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> { category = name; init(); })
                    .dimensions(this.width / 2 - 190, y + i * 38, 105, 30).build());
        }
        int x = this.width / 2 - 65;
        int row = 0;
        for (String[] group : MODULES) if (group[0].equals(category)) {
            for (int i = 1; i < group.length; i++) {
                String module = group[i];
                addDrawableChild(ButtonWidget.builder(Text.literal(module + (states.get(module) ? "  [ON]" : "  [OFF]")),
                        b -> { states.put(module, !states.get(module)); init(); })
                        .dimensions(x, this.height / 2 - 105 + row * 34, 190, 28).build());
                row++;
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(this.width / 2 + 135, this.height / 2 + 115, 75, 26).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = this.width / 2 - 205, top = this.height / 2 - 135;
        context.fill(left, top, left + 425, top + 285, 0xE812141B);
        context.fill(left, top, left + 425, top + 2, 0xFF7777FF);
        context.drawText(textRenderer, "DRIX CLIENT", left + 18, top + 14, 0xFFFFFFFF, true);
        context.drawText(textRenderer, "1.21.4  |  Right Shift", left + 18, top + 29, 0xFF9A9AA8, false);
        context.drawText(textRenderer, category, left + 145, top + 14, 0xFFB8B8FF, true);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}

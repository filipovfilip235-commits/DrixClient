package dev.shadress.drixclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.Map;

public final class DrixScreen extends Screen {
    private static final Map<String, Boolean> STATES = new LinkedHashMap<>();
    private static final String[][] MODULES = {
            {"Render", "FullBright", "ViewModel", "Swing Animations", "Particles", "Jump Circles", "Trails", "China Hat", "World Time", "Zoom", "No Hurt Cam", "Predictions", "No Fluid"},
            {"HUD", "FPS", "Coordinates", "Direction", "ArmorHUD", "Keystrokes", "PotionHUD", "TargetHUD", "Totem Tracker", "Item Pickup Logger"},
            {"Combat", "Sprint", "Shift Tap", "Item Swap", "Elytra Swap"},
            {"Misc", "FT Helper", "RW Helper", "RW Joiner", "Auto Duel", "Item Scroller", "Auto Eat", "Auto Reissue", "Auto Invest", "Tape Mouse"},
            {"System", "Streamer Mode", "NameProtect", "Auto Reconnect", "Auto Respawn", "Auto Leave"}
    };
    private static final String[] CATEGORIES = {"Render", "HUD", "Combat", "Misc", "System"};

    private String category = "Render";
    private int scroll = 0;
    private int panelX, panelY, panelW, panelH;

    public DrixScreen() {
        super(Text.literal("DrixClient"));
        for (String[] group : MODULES) {
            for (int i = 1; i < group.length; i++) STATES.putIfAbsent(group[i], false);
        }
    }

    public static boolean isEnabled(String name) { return STATES.getOrDefault(name, false); }

    private String[] currentModules() {
        for (String[] group : MODULES) if (group[0].equals(category)) {
            String[] result = new String[group.length - 1];
            System.arraycopy(group, 1, result, 0, result.length);
            return result;
        }
        return new String[0];
    }

    private int contentTop() { return panelY + 70; }
    private int cardHeight() { return 43; }
    private int cardGap() { return 9; }
    private int rowHeight() { return cardHeight() + cardGap(); }
    private int columnsGap() { return 14; }
    private int cardWidth() { return (panelW - 48 - columnsGap()) / 2; }
    private int visibleRows() { return Math.max(1, (panelH - 142) / rowHeight()); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Keep the game world sharp: only dim it, do not invoke Minecraft's blur background.
        context.fill(0, 0, this.width, this.height, 0x66000000);

        panelW = Math.max(280, Math.min(760, this.width - 36));
        panelH = Math.max(220, Math.min(410, this.height - 36));
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        // Main translucent rounded panel.
        rounded(context, panelX, panelY, panelW, panelH, 0xE51B1F25, 8);
        rounded(context, panelX + 1, panelY + 1, panelW - 2, 2, 0xFF5A4934, 1);

        // Header status dot and title.
        rounded(context, panelX + 18, panelY + 19, 12, 12, 0xFFFFB84D, 6);
        context.drawText(textRenderer, "DRIX CLIENT", panelX + 40, panelY + 19, 0xFFF1F2F5, true);
        context.drawText(textRenderer, "1.21.4  •  FABRIC", panelX + 40, panelY + 33, 0xFFAAA39A, false);

        // Clean header: no category bar and no utility icons in the upper-right corner.
        context.fill(panelX + 16, panelY + 57, panelX + panelW - 16, panelY + 58, 0x553F4650);

        // Two-column module cards with a clipped-looking scroll area.
        String[] modules = currentModules();
        int rows = (modules.length + 1) / 2;
        int maxScroll = Math.max(0, rows - visibleRows());
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        int cardW = cardWidth();
        int leftX = panelX + 18;
        int rightX = leftX + cardW + columnsGap();
        int top = contentTop();

        for (int i = 0; i < modules.length; i++) {
            int row = i / 2;
            if (row < scroll || row >= scroll + visibleRows()) continue;
            int col = i % 2;
            int x = col == 0 ? leftX : rightX;
            int y = top + (row - scroll) * rowHeight();
            String name = modules[i];
            boolean enabled = STATES.getOrDefault(name, false);

            boolean hovered = mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + cardHeight();
            rounded(context, x, y, cardW, cardHeight(),
                    hovered ? 0xFF363B43 : 0xD52B3038, 7);
            if (hovered) context.fill(x + 1, y + 7, x + 3, y + cardHeight() - 7, 0xFFFFB84D);
            context.drawText(textRenderer, name, x + 15, y + 16, 0xFFF0EAE1, false);

            int toggleW = 48, toggleH = 25;
            int toggleX = x + cardW - toggleW - 12;
            int toggleY = y + 10;
            rounded(context, toggleX, toggleY, toggleW, toggleH,
                    enabled ? 0xFFFFB84D : 0xFF666D77, 13);
            int knobX = enabled ? toggleX + 25 : toggleX + 3;
            rounded(context, knobX, toggleY + 3, 19, 19, enabled ? 0xFFFFFFFF : 0xFFE8EAF0, 10);
        }

        // Scrollbar.
        if (rows > visibleRows()) {
            int trackX = panelX + panelW - 10;
            int trackY = top;
            int trackH = visibleRows() * rowHeight() - cardGap();
            context.fill(trackX, trackY, trackX + 3, trackY + trackH, 0x553D4650);
            int thumbH = Math.max(24, trackH * visibleRows() / rows);
            int thumbY = trackY + (trackH - thumbH) * scroll / maxScroll;
            rounded(context, trackX - 1, thumbY, 5, thumbH, 0xFFD6A45E, 3);
        }

        // Bottom category dock, moved from the top into the highlighted lower area.
        int dockW = Math.min(360, panelW - 44);
        int dockH = 34;
        int dockX = panelX + (panelW - dockW) / 2;
        int dockY = panelY + panelH - 45;
        rounded(context, dockX, dockY, dockW, dockH, 0xF0242932, 8);
        int itemW = dockW / CATEGORIES.length;
        for (int i = 0; i < CATEGORIES.length; i++) {
            String tab = CATEGORIES[i];
            int itemX = dockX + i * itemW;
            boolean selected = tab.equals(category);
            if (selected) rounded(context, itemX + 3, dockY + 3, itemW - 6, dockH - 6, 0xFFB8792D, 6);
            int textWidth = textRenderer.getWidth(tab);
            context.drawText(textRenderer, tab, itemX + (itemW - textWidth) / 2, dockY + 13,
                    selected ? 0xFFFFFFFF : 0xFFAAA39A, selected);
        }
        // Do not call Screen.super.render(): it draws Minecraft's default blurred background over this custom UI.
    }

    private void rounded(DrawContext context, int x, int y, int width, int height, int color, int radius) {
        if (width <= 0 || height <= 0) return;
        int r = Math.min(radius, Math.min(width / 2, height / 2));
        context.fill(x + r, y, x + width - r, y + height, color);
        context.fill(x, y + r, x + width, y + height - r, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int dockW = Math.min(360, panelW - 44);
        int dockH = 34;
        int dockX = panelX + (panelW - dockW) / 2;
        int dockY = panelY + panelH - 45;
        int itemW = dockW / CATEGORIES.length;
        if (mouseY >= dockY && mouseY <= dockY + dockH && mouseX >= dockX && mouseX <= dockX + dockW) {
            int index = Math.min(CATEGORIES.length - 1, Math.max(0, (int)(mouseX - dockX) / itemW));
            category = CATEGORIES[index];
            scroll = 0;
            return true;
        }

        String[] modules = currentModules();
        int cardW = cardWidth();
        int leftX = panelX + 18;
        int rightX = leftX + cardW + columnsGap();
        int top = contentTop();
        for (int i = 0; i < modules.length; i++) {
            int row = i / 2;
            if (row < scroll || row >= scroll + visibleRows()) continue;
            int x = (i % 2 == 0) ? leftX : rightX;
            int y = top + (row - scroll) * rowHeight();
            if (mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + cardHeight()) {
                String name = modules[i];
                STATES.put(name, !STATES.getOrDefault(name, false));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= panelX && mouseX <= panelX + panelW &&
                mouseY >= contentTop() && mouseY <= panelY + panelH - 12) {
            int rows = (currentModules().length + 1) / 2;
            int maxScroll = Math.max(0, rows - visibleRows());
            scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

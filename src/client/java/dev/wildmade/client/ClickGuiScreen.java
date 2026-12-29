package dev.wildmade.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClickGuiScreen extends Screen {
    private static final String[] CATEGORIES = {"Combat", "Visuals", "Movement", "Player", "Misc", "HUD"};
    private static final String[][] MODULES = {
            {"LegitAura", "AimAssist", "KillAura"},
            {"Fullbright", "PlayerESP", "MobESP"},
            {"Speed", "Fly"},
            {},
            {"AutoBuy"},
            {"WatermarkHUD", "TargetHUD"}
    };
    private static final int PANEL_W = 720;
    private static final int PANEL_H = 430;
    private int selectedCategory = 0;
    private String selectedModule = "LegitAura";
    private EditBox search;
    private int panelLeft, panelTop;
    private final List<String> visibleModules = new ArrayList<>();

    public ClickGuiScreen() { super(Component.literal("WildMade Client")); }

    @Override
    protected void init() {
        panelLeft = (width - PANEL_W) / 2;
        panelTop = (height - PANEL_H) / 2;
        search = new EditBox(font, panelLeft + 500, panelTop + 43, 198, 22,
                Component.literal("Search modules"));
        search.setHint(Component.literal("Search modules..."));
        search.setMaxLength(40);
        addRenderableWidget(search);
        rebuildVisible();
    }

    private void rebuildVisible() {
        visibleModules.clear();
        String query = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT);
        for (String module : MODULES[selectedCategory]) {
            if (module.toLowerCase(Locale.ROOT).contains(query)) visibleModules.add(module);
        }
        if (!visibleModules.isEmpty() && !visibleModules.contains(selectedModule))
            selectedModule = visibleModules.get(0);
    }

    private boolean implemented(String name) {
        return name.equals("LegitAura") || name.equals("AimAssist") || name.equals("AutoBuy")
                || name.equals("Fullbright") || name.equals("PlayerESP") || name.equals("MobESP") || name.equals("WatermarkHUD") || name.equals("TargetHUD");
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x88030A18);
        panelLeft = (width - PANEL_W) / 2;
        panelTop = (height - PANEL_H) / 2;
        int x = panelLeft, y = panelTop;
        g.fill(x, y, x + PANEL_W, y + PANEL_H, 0xD90B1428);
        g.fill(x - 3, y - 3, x + PANEL_W + 3, y + PANEL_H + 3, 0x553C9FC5);
        g.fill(x + 1, y + 1, x + PANEL_W - 1, y + 38, 0xE8172947);
        g.fill(x, y, x + PANEL_W, y + 2, 0xFF55D8FF);
        g.fill(x + 12, y + 48, x + 170, y + PANEL_H - 14, 0x66304C75);
        g.fill(x + 184, y + 48, x + 474, y + PANEL_H - 14, 0x55304C75);
        g.fill(x + 486, y + 72, x + 708, y + PANEL_H - 14, 0x66304C75);
        g.fill(x + 176, y + 48, x + 178, y + PANEL_H - 14, 0x6655D8FF);
        g.fill(x + 478, y + 48, x + 480, y + PANEL_H - 14, 0x6655D8FF);
        g.drawString(font, "WILDMADE", x + 20, y + 14, 0xFFECF7FF);
        g.drawString(font, "CLIENT  /  1.21.11", x + 104, y + 14, 0xFF80A9D0);
        g.drawString(font, "RIGHT SHIFT  •  CLOSE", x + 570, y + 14, 0xFF80A9D0);
        g.drawString(font, "CATEGORIES", x + 22, y + 54, 0xFF7FA5C9);
        g.drawString(font, "MODULES", x + 198, y + 54, 0xFF7FA5C9);
        g.drawString(font, "MODULE DETAILS", x + 500, y + 78, 0xFF7FA5C9);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = y + 72 + i * 43;
            boolean active = i == selectedCategory;
            if (active) {
                g.fill(x + 18, cy - 7, x + 162, cy + 25, 0xCC285078);
                g.fill(x + 18, cy - 7, x + 21, cy + 25, 0xFF62D9FF);
            }
            g.drawString(font, CATEGORIES[i], x + 26, cy + 4,
                    active ? 0xFFFFFFFF : 0xFF9DB5D0);
        }

        rebuildVisible();
        if (visibleModules.isEmpty())
            g.drawString(font, "No modules found in this category", x + 198, y + 92, 0xFF9DB5D0);
        for (int i = 0; i < visibleModules.size(); i++) {
            String name = visibleModules.get(i);
            int my = y + 76 + i * 48;
            boolean active = name.equals(selectedModule);
            boolean ready = implemented(name);
            boolean enabled = ready && ClientModules.isEnabled(name);
            g.fill(x + 194, my - 8, x + 466, my + 31, active ? 0xDD285078 : 0x88304768);
            if (active) g.fill(x + 194, my - 8, x + 197, my + 31, 0xFF62D9FF);
            g.drawString(font, name, x + 207, my + 1, 0xFFEAF7FF);
            g.drawString(font, ready ? (enabled ? "ON" : "OFF") : "COMING SOON",
                    x + 393, my + 1, ready ? (enabled ? 0xFF65E6B0 : 0xFF9AAEC5) : 0xFF7B8DA5);
        }

        g.drawString(font, selectedModule, x + 498, y + 101, 0xFFEAF5FF);
        g.drawString(font, description(selectedModule), x + 498, y + 125, 0xFF9DB5D0);
        if (implemented(selectedModule)) {
            boolean on = ClientModules.isEnabled(selectedModule);
            g.fill(x + 500, y + 164, x + 696, y + 196, on ? 0xCC176B68 : 0xAA31527A);
            g.fill(x + 500, y + 164, x + 503, y + 196, 0xFF62D9FF);
            g.drawCenteredString(font, on ? "ENABLED  •  CLICK TO DISABLE" : "DISABLED  •  CLICK TO ENABLE",
                    x + 597, y + 175, 0xFFEAF5FF);
            if (selectedModule.equals("AutoBuy")) {
                g.drawString(font, "Right-click its module row to edit item and price limit.",
                        x + 498, y + 211, 0xFF9DB5D0);
                g.drawString(font, "Item: " + (ClientModules.autoBuyItem().isBlank() ? "not set" : ClientModules.autoBuyItem()),
                        x + 498, y + 239, 0xFFBBD7F0);
                g.drawString(font, "Price limit: " + ClientModules.autoBuyPercent() + "%",
                        x + 498, y + 257, 0xFFBBD7F0);
            } else if (selectedModule.equals("Fullbright")) {
                g.drawString(font, "Maximum brightness while enabled.", x + 498, y + 214, 0xFFBBD7F0);
                g.drawString(font, "Original gamma is restored when disabled.", x + 498, y + 232, 0xFF9DB5D0);
            } else if (selectedModule.equals("PlayerESP")) {
                g.drawString(font, "Highlights other players with glowing outlines.", x + 498, y + 214, 0xFFBBD7F0);
                g.drawString(font, "Works for players currently visible to client.", x + 498, y + 232, 0xFF9DB5D0);
            } else if (selectedModule.equals("WatermarkHUD")) {
                g.drawString(font, "Displays the client name, FPS and coordinates.", x + 498, y + 214, 0xFFBBD7F0);
                g.drawString(font, "Rendered in-game; toggle it here.", x + 498, y + 232, 0xFF9DB5D0);
            } else if (selectedModule.equals("MobESP")) {
                g.drawString(font, "Highlights nearby mobs with glowing outlines.", x + 498, y + 214, 0xFFBBD7F0);
                g.drawString(font, "Range: 64 blocks around your player.", x + 498, y + 232, 0xFF9DB5D0);
            }
        } else {
            g.drawString(font, "This module is not implemented yet.",
                    x + 498, y + 164, 0xFFFFC77A);
            g.drawString(font, "It is shown separately so it is not",
                    x + 498, y + 184, 0xFF9DB5D0);
            g.drawString(font, "mistaken for a working feature.",
                    x + 498, y + 199, 0xFF9DB5D0);
        }
        g.drawString(font, "WILDMADE CLIENT", x + 22, y + PANEL_H - 25, 0xFF6F8EAE);
        g.drawString(font, "CLEAN  •  DARK  •  CUSTOM", x + 198, y + PANEL_H - 25, 0xFF6F8EAE);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private String description(String name) {
        return switch (name) {
            case "LegitAura" -> "Combat  /  assisted attacks";
            case "AimAssist" -> "Combat  /  smooth aiming";
            case "AutoBuy" -> "Misc  /  item price settings";
            case "Fullbright" -> "Visuals  /  maximum brightness";
            case "PlayerESP" -> "Visuals  /  player outlines";
            case "MobESP" -> "Visuals  /  mob outlines";
            case "WatermarkHUD" -> "HUD  /  brand, FPS and coordinates";
            case "Speed" -> "Movement  /  movement speed";
            case "Fly" -> "Movement  /  flight";
            case "KillAura" -> "Combat  /  automatic targeting";
            case "TargetHUD" -> "HUD  /  target health and distance";
            default -> "Player module";
        };
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = (width - PANEL_W) / 2, y = (height - PANEL_H) / 2;
        if (event.button() == 0) {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int cy = y + 65 + i * 43;
                if (mx >= x + 10 && mx <= x + 168 && my >= cy && my <= cy + 34) {
                    selectedCategory = i;
                    rebuildVisible();
                    return true;
                }
            }
            for (int i = 0; i < visibleModules.size(); i++) {
                int rowY = y + 68 + i * 48;
                if (mx >= x + 190 && mx <= x + 470 && my >= rowY && my <= rowY + 40) {
                    selectedModule = visibleModules.get(i);
                    if (implemented(selectedModule)) ClientModules.toggle(selectedModule);
                    return true;
                }
            }
            if (mx >= x + 498 && mx <= x + 700 && my >= y + 164 && my <= y + 198
                    && implemented(selectedModule)) {
                ClientModules.toggle(selectedModule);
                return true;
            }
        }
        if (event.button() == 1 && selectedModule.equals("AutoBuy")) {
            int row = visibleModules.indexOf("AutoBuy");
            if (row >= 0) {
                int rowY = y + 68 + row * 48;
                if (mx >= x + 190 && mx <= x + 470 && my >= rowY && my <= rowY + 40) {
                    Minecraft.getInstance().setScreen(new AutoBuySettingsScreen(this));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

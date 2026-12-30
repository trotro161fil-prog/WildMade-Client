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
    private static final String[] CATEGORIES = {"Бой", "Движение", "Рендер", "Игрок", "Разное", "HUD"};
    private static final String[][] MODULES = {
            {"LegitAura", "AimAssist", "KillAura", "TriggerBot", "Criticals"},
            {"Speed", "Fly", "Spider", "AutoSprint"},
            {"Fullbright", "PlayerESP", "MobESP", "BlockESP", "CustomCrosshair"},
            {},
            {"AutoBuy"},
            {"WatermarkHUD", "TargetHUD", "KeystrokesHUD", "CoordinatesHUD", "ArmorHUD"}
    };

    private static final int SIDEBAR_W = 148;
    private static final int DETAILS_W = 226;
    private int panelW, panelH, panelLeft, panelTop;
    private int contentX, contentW, detailsX;
    private int selectedCategory;
    private String selectedModule = "LegitAura";
    private EditBox search;
    private final List<String> visibleModules = new ArrayList<>();

    public ClickGuiScreen() {
        super(Component.literal("antiжалость Client"));
    }

    @Override
    protected void init() {
        panelW = Math.min(930, width - 24);
        panelH = Math.min(520, height - 24);
        panelLeft = (width - panelW) / 2;
        panelTop = (height - panelH) / 2;
        contentX = panelLeft + SIDEBAR_W + 14;
        detailsX = panelLeft + panelW - DETAILS_W - 12;
        contentW = detailsX - contentX - 12;
        search = new EditBox(font, panelLeft + panelW - 202, panelTop + 29, 184, 20,
                Component.literal("Поиск модулей"));
        search.setHint(Component.literal("Поиск..."));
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
        if (!visibleModules.contains(selectedModule) && !visibleModules.isEmpty()) {
            selectedModule = visibleModules.get(0);
        }
    }

    private boolean implemented(String name) {
        return name.equals("LegitAura") || name.equals("AimAssist") || name.equals("KillAura") || name.equals("Criticals")
                || name.equals("Speed") || name.equals("Fly") || name.equals("Spider") || name.equals("AutoBuy")
                || name.equals("Fullbright") || name.equals("PlayerESP") || name.equals("MobESP") || name.equals("BlockESP")
                || name.equals("WatermarkHUD") || name.equals("TargetHUD") || name.equals("KeystrokesHUD")
                || name.equals("CoordinatesHUD") || name.equals("CustomCrosshair") || name.equals("ArmorHUD");
    }

    private int accent() { return 0xFF75CFFF; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xB900030B);
        panelW = Math.min(930, width - 24);
        panelH = Math.min(520, height - 24);
        panelLeft = (width - panelW) / 2;
        panelTop = (height - panelH) / 2;
        contentX = panelLeft + SIDEBAR_W + 14;
        detailsX = panelLeft + panelW - DETAILS_W - 12;
        contentW = detailsX - contentX - 12;

        int x = panelLeft, y = panelTop, right = x + panelW, bottom = y + panelH;
        // Layered translucent shell and cool-blue edge lighting.
        g.fill(x - 2, y - 2, right + 2, bottom + 2, 0x553F9AC8);
        g.fill(x, y, right, bottom, 0xC60B101B);
        g.fill(x + 1, y + 1, right - 1, bottom - 1, 0xB5101420);
        g.fill(x, y, right, y + 3, 0xFF69C9FF);
        g.fill(x, y + 3, x + SIDEBAR_W, bottom, 0xF00A0F19);
        g.fill(x + SIDEBAR_W, y + 3, x + SIDEBAR_W + 1, bottom, 0x553F6687);

        // Sidebar brand.
        g.drawString(font, "W", x + 20, y + 15, 0xFF78D2FF);
        g.drawString(font, "АНТИЖАЛОСТЬ", x + 39, y + 12, 0xFFF0F7FF);
        g.drawString(font, "CLIENT  •  1.21.11", x + 39, y + 25, 0xFF7893AE);
        g.fill(x + 14, y + 47, x + SIDEBAR_W - 14, y + 48, 0x334F789A);
        g.drawString(font, "МОДУЛИ", x + 16, y + 59, 0xFF6F8BA8);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = y + 78 + i * 38;
            boolean active = selectedCategory == i;
            boolean hover = mouseX >= x + 9 && mouseX <= x + SIDEBAR_W - 9
                    && mouseY >= cy - 5 && mouseY <= cy + 25;
            if (active) {
                g.fill(x + 9, cy - 5, x + SIDEBAR_W - 9, cy + 25, 0xCC233E5B);
                g.fill(x + 9, cy - 5, x + 12, cy + 25, accent());
            } else if (hover) {
                g.fill(x + 9, cy - 5, x + SIDEBAR_W - 9, cy + 25, 0x55304B68);
            }
            g.drawString(font, categoryGlyph(i), x + 19, cy + 5, active ? accent() : 0xFF829BB4);
            g.drawString(font, CATEGORIES[i], x + 39, cy + 5,
                    active ? 0xFFF2F8FF : 0xFFB2C0D0);
            g.drawString(font, String.valueOf(MODULES[i].length), x + SIDEBAR_W - 27, cy + 5,
                    0xFF71869D);
        }

        int footerY = bottom - 48;
        g.fill(x + 12, footerY - 8, x + SIDEBAR_W - 12, footerY - 7, 0x334F789A);
        g.fill(x + 16, footerY, x + 42, footerY + 26, 0xFF1D3853);
        g.drawCenteredString(font, "W", x + 29, footerY + 8, accent());
        g.drawString(font, "antiжалость", x + 49, footerY + 2, 0xFFE7F1FC);
        g.drawString(font, "Fabric client", x + 49, footerY + 14, 0xFF7893AE);

        // Toolbar and page title.
        g.drawString(font, "МОДУЛИ  /  " + CATEGORIES[selectedCategory].toUpperCase(Locale.ROOT),
                contentX, y + 13, 0xFFEAF4FF);
        g.drawString(font, "Настрой и собери свой интерфейс", contentX, y + 27, 0xFF7189A4);
        g.drawString(font, "RIGHT SHIFT", right - 105, y + 13, 0xFF82A2BF);

        rebuildVisible();
        int gridTop = y + 66;
        int gridBottom = bottom - 17;
        int colGap = 9;
        int cardW = Math.max(100, (contentW - colGap) / 2);
        int cardH = 68;
        int rowGap = 9;
        int rows = Math.max(1, (gridBottom - gridTop + rowGap) / (cardH + rowGap));

        if (visibleModules.isEmpty()) {
            g.drawString(font, "В этой категории пока нет модулей", contentX + 8, gridTop + 12, 0xFF8DA4BC);
        }
        for (int i = 0; i < visibleModules.size(); i++) {
            String name = visibleModules.get(i);
            int col = i % 2;
            int row = i / 2;
            int cx = contentX + col * (cardW + colGap);
            int cy = gridTop + row * (cardH + rowGap);
            if (cy + cardH > gridBottom) continue;
            boolean selected = name.equals(selectedModule);
            boolean enabled = implemented(name) && ClientModules.isEnabled(name);
            boolean hover = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;

            g.fill(cx, cy, cx + cardW, cy + cardH, selected ? 0xC51A2A3D : 0xB9141B29);
            g.fill(cx, cy, cx + cardW, cy + 1, selected ? accent() : 0x333C668A);
            g.fill(cx, cy + 1, cx + 2, cy + cardH - 1, selected ? 0xFF559BCB : 0x222C4A68);
            if (hover && !selected) g.fill(cx + 2, cy + 2, cx + cardW - 2, cy + cardH - 2, 0x332F5879);

            g.fill(cx + 10, cy + 11, cx + 34, cy + 35, enabled ? 0xFF174E61 : 0xFF263447);
            g.drawCenteredString(font, moduleGlyph(name), cx + 22, cy + 19,
                    enabled ? 0xFF8BE0FF : 0xFF91A9C0);
            g.drawString(font, name, cx + 43, cy + 10, 0xFFF0F6FF);
            g.drawString(font, "⚙", cx + cardW - 57, cy + 28, 0xFF8DAAC4);
            g.drawString(font, moduleSubtitle(name), cx + 43, cy + 25, 0xFF8196AD);

            if (implemented(name)) {
                int sw = 28, sh = 14, sx = cx + cardW - sw - 11, sy = cy + 13;
                g.fill(sx, sy, sx + sw, sy + sh, enabled ? 0xFF267FA1 : 0xFF394656);
                g.fill(enabled ? sx + sw - 12 : sx + 2, sy + 2,
                        enabled ? sx + sw - 2 : sx + 12, sy + sh - 2,
                        enabled ? 0xFFEAF9FF : 0xFFB0BDCA);
                g.drawString(font, enabled ? "ВКЛ" : "ВЫКЛ", cx + 43, cy + 47,
                        enabled ? 0xFF7EDAFF : 0xFF70869D);
            } else {
                g.drawString(font, "СКОРО", cx + 43, cy + 47, 0xFFB28C65);
            }
        }

        // Detail/settings column.
        int dx = detailsX, dw = right - 12 - dx;
        g.fill(dx, y + 57, dx + dw, bottom - 13, 0xB9101724);
        g.fill(dx, y + 57, dx + dw, y + 58, 0x554F88B0);
        g.drawString(font, "НАСТРОЙКИ МОДУЛЯ", dx + 12, y + 69, 0xFF83A4C1);
        g.fill(dx + 12, y + 87, dx + dw - 12, y + 88, 0x334C6A86);
        g.drawString(font, selectedModule, dx + 12, y + 101, 0xFFF1F7FF);
        g.drawString(font, moduleSubtitle(selectedModule), dx + 12, y + 116, 0xFF8298B0);

        boolean ready = implemented(selectedModule);
        boolean enabled = ready && ClientModules.isEnabled(selectedModule);
        int badgeColor = !ready ? 0xFF6A5035 : enabled ? 0xFF174F50 : 0xFF354255;
        g.fill(dx + 12, y + 140, dx + dw - 12, y + 164, badgeColor);
        g.drawCenteredString(font, !ready ? "ЕЩЁ НЕ ДОБАВЛЕН" : enabled ? "МОДУЛЬ ВКЛЮЧЁН" : "МОДУЛЬ ВЫКЛЮЧЕН",
                dx + dw / 2, y + 148, !ready ? 0xFFFFC58B : enabled ? 0xFF8CE6D1 : 0xFFB3C1D0);

        g.drawString(font, "ОПИСАНИЕ", dx + 12, y + 180, 0xFF6F8CA8);
        drawDescription(g, selectedModule, dx + 12, y + 196, dw - 24);

        if (ready) {
            g.fill(dx + 12, y + 257, dx + dw - 12, y + 289, enabled ? 0xFF15556A : 0xFF263F5A);
            g.fill(dx + 12, y + 257, dx + 15, y + 289, accent());
            g.drawCenteredString(font, enabled ? "ОТКЛЮЧИТЬ МОДУЛЬ" : "ВКЛЮЧИТЬ МОДУЛЬ",
                    dx + dw / 2, y + 269, 0xFFF0F8FF);
        } else {
            g.drawString(font, "Этот пункт пока не имеет", dx + 12, y + 260, 0xFFB4A080);
            g.drawString(font, "реализованной функции.", dx + 12, y + 274, 0xFFB4A080);
        }

        g.fill(dx + 12, y + 306, dx + dw - 12, y + 307, 0x334C6A86);
        g.drawString(font, "НАСТРОЙКИ", dx + 12, y + 319, 0xFF6F8CA8);
        String[][] settingRows = moduleSettings(selectedModule);
        if (settingRows.length == 0) {
            g.drawString(font, "Для этого модуля нет", dx + 12, y + 340, 0xFF8FAAC4);
            g.drawString(font, "дополнительных параметров.", dx + 12, y + 354, 0xFF8FAAC4);
        }
        for (int i = 0; i < settingRows.length && i < 5; i++) {
            String key = settingRows[i][0];
            String label = settingRows[i][1];
            double value = ClientModules.getSetting(key);
            String shown = key.equals("aura.fov")
                    ? (value >= 180 ? "360°" : "75°")
                    : key.equals("aura.targetHud") || key.startsWith("blockesp.") && !key.endsWith(".range") ? (value >= 0.5 ? "ВКЛ" : "ВЫКЛ")
                    : key.endsWith(".delay") ? ((int)value + " мс")
                    : key.equals("aim.smoothing") ? ((int)(value * 100) + "%")
                    : key.equals("speed.multiplier") ? String.format(Locale.ROOT, "%.2fx", value)
                    : key.equals("spider.climb") ? String.format(Locale.ROOT, "%.2f", value)
                    : key.equals("fullbright.level") ? String.format(Locale.ROOT, "%.0f", value)
                    : String.format(Locale.ROOT, "%.1f", value);
            int ry = y + 335 + i * 27;
            g.fill(dx + 9, ry - 3, dx + dw - 9, ry + 19, 0x55304760);
            g.drawString(font, label, dx + 15, ry + 3, 0xFFDCEBFA);
            g.drawString(font, "‹ " + shown + " ›", dx + dw - 73, ry + 3, 0xFF80D6FF);
        }

        g.drawString(font, "АНТИЖАЛОСТЬ  •  DARK UI", contentX, bottom - 10, 0xFF536E89);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private String[][] moduleSettings(String module) {
        return switch (module) {
            case "KillAura" -> new String[][]{{"aura.range", "Радиус атаки"}, {"aura.delay", "Задержка"}, {"aura.fov", "Угол цели"}, {"aura.targetHud", "TargetHUD"}};
            case "LegitAura" -> new String[][]{{"legit.range", "Радиус"}, {"legit.delay", "Задержка"}};
            case "AimAssist" -> new String[][]{{"aim.range", "Радиус наведения"}, {"aim.smoothing", "Плавность"}};
            case "TriggerBot" -> new String[][]{{"trigger.range", "Радиус"}, {"trigger.delay", "Задержка"}};
            case "Criticals" -> new String[][]{{"crit.range", "Радиус"}, {"crit.delay", "Задержка"}};
            case "Speed" -> new String[][]{{"speed.multiplier", "Множитель скорости"}};
            case "Spider" -> new String[][]{{"spider.climb", "Скорость подъёма"}};
            case "Fullbright" -> new String[][]{{"fullbright.level", "Уровень яркости"}};
            case "PlayerESP", "MobESP" -> new String[][]{{"esp.range", "Радиус подсветки"}};
            case "BlockESP" -> new String[][]{{"blockesp.range", "Дальность поиска"}, {"blockesp.chests", "Обычные сундуки"}, {"blockesp.ender", "Эндер-сундуки"}, {"blockesp.spawners", "Спавнеры"}};
            default -> new String[0][0];
        };
    }

    private void adjustSetting(String key) {
        double value = ClientModules.getSetting(key);
        if (key.startsWith("blockesp.") && !key.equals("blockesp.range")) {
            ClientModules.setSetting(key, value >= 0.5 ? 0.0 : 1.0);
        } else if (key.equals("aura.fov")) {
            ClientModules.setSetting(key, value >= 180.0 ? 75.0 : 360.0);
        } else if (key.equals("aura.targetHud")) {
            ClientModules.setSetting(key, value >= 0.5 ? 0.0 : 1.0);
        } else {
            double step = key.equals("esp.range") ? 16.0
                    : key.endsWith(".range") ? 0.5
                    : key.endsWith(".delay") ? 50.0
                    : key.equals("aim.smoothing") ? 0.05
                    : key.equals("speed.multiplier") ? 0.03
                    : key.equals("spider.climb") ? 0.05 : 1.0;
            double max = key.equals("esp.range") ? 128.0
                    : key.endsWith(".range") ? 8.0
                    : key.endsWith(".delay") ? 1000.0
                    : key.equals("aim.smoothing") ? 0.50
                    : key.equals("speed.multiplier") ? 1.35
                    : key.equals("spider.climb") ? 0.30 : 16.0;
            double next = value + step;
            ClientModules.setSetting(key, next > max ? (key.equals("esp.range") ? 16.0
                    : key.endsWith(".range") ? 2.0
                    : key.endsWith(".delay") ? 100.0
                    : key.equals("aim.smoothing") ? 0.05
                    : key.equals("speed.multiplier") ? 1.02
                    : key.equals("spider.climb") ? 0.05 : 1.0) : next);
        }
    }

    private String categoryGlyph(int index) {
        return switch (index) {
            case 0 -> "⚔";
            case 1 -> "➤";
            case 2 -> "◈";
            case 3 -> "♙";
            case 4 -> "⚙";
            default -> "▤";
        };
    }

    private String moduleGlyph(String name) {
        return switch (name) {
            case "LegitAura", "AimAssist", "KillAura", "TriggerBot", "Criticals" -> "✦";
            case "AutoSprint" -> "»";
            case "KeystrokesHUD", "CoordinatesHUD", "ArmorHUD", "CustomCrosshair" -> "▣";
            case "Speed" -> "»";
            case "Fly" -> "↑";
            case "Spider" -> "♧";
            case "Fullbright", "PlayerESP", "MobESP", "BlockESP" -> "◉";
            case "AutoBuy" -> "$";
            case "WatermarkHUD", "TargetHUD" -> "▣";
            default -> "◇";
        };
    }

    private String moduleSubtitle(String name) {
        return switch (name) {
            case "LegitAura" -> "Бой  /  помощь в атаке";
            case "AimAssist" -> "Бой  /  плавное наведение";
            case "KillAura" -> "Бой  /  автоматическая атака";
            case "TriggerBot" -> "Бой  /  атака по наведению";
            case "Criticals" -> "Бой  /  криты при естественном падении";
            case "AutoSprint" -> "Движение  /  автоматический бег";
            case "KeystrokesHUD" -> "HUD  /  отображение клавиш";
            case "CoordinatesHUD" -> "HUD  /  координаты игрока";
            case "ArmorHUD" -> "HUD  /  экипировка игрока";
            case "CustomCrosshair" -> "Рендер  /  собственный прицел";
            case "Fullbright" -> "Рендер  /  полная яркость";
            case "PlayerESP" -> "Рендер  /  подсветка игроков";
            case "MobESP" -> "Рендер  /  подсветка мобов";
            case "BlockESP" -> "Рендер  /  подсветка блоков";
            case "AutoBuy" -> "Разное  /  покупка по цене";
            case "WatermarkHUD" -> "HUD  /  название, FPS, координаты";
            case "TargetHUD" -> "HUD  /  информация о цели";
            case "Speed" -> "Движение  /  ускорение";
            case "Fly" -> "Движение  /  свободный подъём";
            case "Spider" -> "Движение  /  подъём по стенам";
            default -> "Модуль клиента antiжалость";
        };
    }

    private void drawDescription(GuiGraphics g, String name, int x, int y, int maxWidth) {
        String[] lines = switch (name) {
            case "LegitAura" -> new String[]{"Помощь в атаке по цели", "при удержании кнопки удара."};
            case "AimAssist" -> new String[]{"Мягкая корректировка", "наведения на ближайшего игрока."};
            case "KillAura" -> new String[]{"Автоматически атакует ближайшего", "видимого игрока в радиусе 3,2 блока."};
            case "TriggerBot" -> new String[]{"Атакует живую цель под прицелом", "в пределах 3,2 блока."};
            case "Criticals" -> new String[]{"Атакует во время естественного падения", "для обычного критического удара.", "Не подделывает пакеты движения."};
            case "AutoSprint" -> new String[]{"Автоматически включает бег", "при движении вперёд."};
            case "KeystrokesHUD" -> new String[]{"Показывает WASD, прыжок и", "приседание с подсветкой нажатий."};
            case "CoordinatesHUD" -> new String[]{"Выводит текущие координаты", "персонажа в углу экрана."};
            case "ArmorHUD" -> new String[]{"Отображает надетую броню", "в виде иконок на экране."};
            case "CustomCrosshair" -> new String[]{"Рисует компактный голубой", "прицел в центре экрана."};
            case "Speed" -> new String[]{"Увеличивает горизонтальную", "скорость движения персонажа."};
            case "Fly" -> new String[]{"Подъём клавишей прыжка,", "спуск клавишей приседания."};
            case "Spider" -> new String[]{"Позволяет подниматься вверх", "при упоре в вертикальную стену."};
            case "AutoBuy" -> new String[]{"Автопокупка по заданному", "предмету и ценовому лимиту."};
            case "Fullbright" -> new String[]{"Повышает яркость мира", "до максимального значения."};
            case "PlayerESP" -> new String[]{"Подсвечивает других игроков", "контуром через стены."};
            case "MobESP" -> new String[]{"Подсвечивает мобов вокруг", "твоего персонажа."};
            case "BlockESP" -> new String[]{"Рамки вокруг выбранных блоков:", "сундуков и спавнеров."};
            case "WatermarkHUD" -> new String[]{"Показывает бренд клиента,", "FPS и текущие координаты."};
            case "TargetHUD" -> new String[]{"Показывает здоровье и", "дистанцию до цели."};
            default -> new String[]{"Описание появится после", "реализации этого модуля."};
        };
        for (int i = 0; i < lines.length; i++) {
            g.drawString(font, lines[i], x, y + i * 14, 0xFFB3C5D8);
        }
    }

    private String shortValue(String value, int max) {
        if (value == null || value.isBlank()) return "не задан";
        return value.length() <= max ? value : value.substring(0, max - 1) + "…";
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = (width - Math.min(930, width - 24)) / 2;
        int y = (height - Math.min(520, height - 24)) / 2;
        int pw = Math.min(930, width - 24);
        int dx = x + pw - DETAILS_W - 12;

        if (event.button() == 0) {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int cy = y + 73 + i * 38;
                if (mx >= x + 9 && mx <= x + SIDEBAR_W - 9 && my >= cy && my <= cy + 30) {
                    selectedCategory = i;
                    rebuildVisible();
                    return true;
                }
            }

            int cx = x + SIDEBAR_W + 14;
            int cw = dx - cx - 12;
            int cardW = Math.max(100, (cw - 9) / 2);
            int gridTop = y + 66;
            int cardH = 68, rowGap = 9;
            for (int i = 0; i < visibleModules.size(); i++) {
                int col = i % 2, row = i / 2;
                int cardX = cx + col * (cardW + 9);
                int cardY = gridTop + row * (cardH + rowGap);
                if (mx >= cardX && mx <= cardX + cardW && my >= cardY && my <= cardY + cardH) {
                    selectedModule = visibleModules.get(i);
                    int gearX = cardX + cardW - 65;
                    if (mx >= gearX && mx <= cardX + cardW - 42) {
                        if (selectedModule.equals("AutoBuy")) {
                            Minecraft.getInstance().setScreen(new AutoBuySettingsScreen(this));
                        }
                        return true;
                    }
                    if (implemented(selectedModule)) ClientModules.toggle(selectedModule);
                    return true;
                }
            }
            String[][] rows = moduleSettings(selectedModule);
            for (int i = 0; i < rows.length && i < 5; i++) {
                int rowY = y + 335 + i * 27;
                if (mx >= dx + 9 && mx <= x + pw - 21 && my >= rowY - 3 && my <= rowY + 19) {
                    adjustSetting(rows[i][0]);
                    return true;
                }
            }
            if (mx >= dx + 12 && mx <= x + pw - 24 && my >= y + 257 && my <= y + 289
                    && implemented(selectedModule)) {
                ClientModules.toggle(selectedModule);
                return true;
            }
        }

        if (event.button() == 1 && selectedModule.equals("KillAura")) {
            int index = visibleModules.indexOf("KillAura");
            if (index >= 0) {
                int cx = x + SIDEBAR_W + 14;
                int cw = dx - cx - 12;
                int cardW = Math.max(100, (cw - 9) / 2);
                int cardX = cx + (index % 2) * (cardW + 9);
                int cardY = y + 66 + (index / 2) * 77;
                if (mx >= cardX && mx <= cardX + cardW && my >= cardY && my <= cardY + 68) {
                    ClientModules.toggleKillAuraMode();
                    return true;
                }
            }
        }

        if (event.button() == 1 && selectedModule.equals("AutoBuy")) {
            int index = visibleModules.indexOf("AutoBuy");
            if (index >= 0) {
                int cx = x + SIDEBAR_W + 14;
                int cw = dx - cx - 12;
                int cardW = Math.max(100, (cw - 9) / 2);
                int cardX = cx + (index % 2) * (cardW + 9);
                int cardY = y + 66 + (index / 2) * 77;
                if (mx >= cardX && mx <= cardX + cardW && my >= cardY && my <= cardY + 68) {
                    Minecraft.getInstance().setScreen(new AutoBuySettingsScreen(this));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

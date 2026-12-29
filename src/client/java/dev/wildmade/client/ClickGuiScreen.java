package dev.wildmade.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 270;
    private static final int MODULE_X = 148;
    private static final int MODULE_Y = 56;
    private static final int MODULE_WIDTH = 250;
    private static final int MODULE_HEIGHT = 25;
    private static final int MODULE_GAP = 34;
    private static final String[] MODULES = {"LegitAura", "AimAssist", "AutoBuy"};
    private final List<Button> moduleButtons = new ArrayList<>();

    public ClickGuiScreen() {
        super(Component.literal("WildMade Client"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        addRenderableWidget(Button.builder(Component.literal("Visuals"), b -> {})
                .bounds(left + 14, top + 55, 104, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Movement"), b -> {})
                .bounds(left + 14, top + 83, 104, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Player"), b -> {})
                .bounds(left + 14, top + 111, 104, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Combat"), b -> {})
                .bounds(left + 14, top + 139, 104, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Misc"), b -> {})
                .bounds(left + 14, top + 167, 104, 22).build());
        addRenderableWidget(Button.builder(Component.literal("HUD"), b -> {})
                .bounds(left + 14, top + 195, 104, 22).build());

        moduleButtons.clear();
        for (int i = 0; i < MODULES.length; i++) {
            String name = MODULES[i];
            Button button = Button.builder(moduleLabel(name), b -> {
                ClientModules.toggle(name);
                b.setMessage(moduleLabel(name));
            }).bounds(left + MODULE_X, top + MODULE_Y + i * MODULE_GAP,
                    MODULE_WIDTH, MODULE_HEIGHT).build();
            moduleButtons.add(button);
            addRenderableWidget(button);
        }

        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(left + PANEL_WIDTH - 88, top + PANEL_HEIGHT - 32, 74, 20).build());
    }

    private static Component moduleLabel(String name) {
        boolean enabled = ClientModules.isEnabled(name);
        return Component.literal((enabled ? "[ON]  " : "[OFF]  ") + name);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Draw a simple dim overlay instead of Screen.renderBackground(), which applies blur.
        // Minecraft 1.21.11 allows GUI blur only once per frame.
        graphics.fill(0, 0, this.width, this.height, 0x66000000);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8172038);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFF55CFFF);
        graphics.fill(left + 128, top + 42, left + 129, top + PANEL_HEIGHT - 18, 0x885B77C8);
        graphics.drawString(font, "WILDMADE CLIENT", left + 16, top + 18, 0xFFEAF6FF);
        graphics.drawString(font, "Fabric 1.21.11  •  Right Shift", left + 16, top + 32, 0xFF9BB8D8);
        graphics.drawString(font, "COMBAT MODULES", left + MODULE_X, top + 40, 0xFF9BB8D8);
        graphics.drawString(font, "Right-click AutoBuy to open its settings",
                left + MODULE_X, top + 202, 0xFF9BB8D8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // Right mouse button on the AutoBuy row opens its settings.
        // Left mouse button is handled by the normal button widget and only toggles AutoBuy.
        if (event.button() == 1) {
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - PANEL_HEIGHT) / 2;
            int autoBuyIndex = 2;
            int x = left + MODULE_X;
            int y = top + MODULE_Y + autoBuyIndex * MODULE_GAP;

            if (event.x() >= x && event.x() <= x + MODULE_WIDTH
                    && event.y() >= y && event.y() <= y + MODULE_HEIGHT) {
                Minecraft.getInstance().setScreen(new AutoBuySettingsScreen(this));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

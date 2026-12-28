package dev.wildmade.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 270;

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
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(left + PANEL_WIDTH - 88, top + PANEL_HEIGHT - 32, 74, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8172038);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFF55CFFF);
        graphics.fill(left + 128, top + 42, left + 129, top + PANEL_HEIGHT - 18, 0x885B77C8);
        graphics.drawString(font, "WILDMADE CLIENT", left + 16, top + 18, 0xFFEAF6FF);
        graphics.drawString(font, "Fabric 1.21.11  •  Right Shift", left + 16, top + 32, 0xFF9BB8D8);
        graphics.drawString(font, "Module framework is being built", left + 148, top + 70, 0xFFEAF6FF);
        graphics.drawString(font, "Your requested modules will be added here", left + 148, top + 88, 0xFF9BB8D8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

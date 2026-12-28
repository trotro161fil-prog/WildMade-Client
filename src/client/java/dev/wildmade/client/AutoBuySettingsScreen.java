package dev.wildmade.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AutoBuySettingsScreen extends Screen {
    private final Screen parent;
    private EditBox itemField;
    private EditBox percentField;
    private String error = "";

    public AutoBuySettingsScreen(Screen parent) {
        super(Component.literal("AutoBuy settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (width - 300) / 2;
        int top = (height - 190) / 2;
        itemField = new EditBox(font, left + 20, top + 62, 260, 20, Component.literal("Item"));
        itemField.setMaxLength(100);
        itemField.setValue(ClientModules.autoBuyItem());
        addRenderableWidget(itemField);
        percentField = new EditBox(font, left + 20, top + 112, 260, 20, Component.literal("Percent"));
        percentField.setMaxLength(6);
        percentField.setValue(String.valueOf(ClientModules.autoBuyPercent()));
        addRenderableWidget(percentField);
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> save())
                .bounds(left + 20, top + 150, 125, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(left + 155, top + 150, 125, 22).build());
    }

    private void save() {
        String item = itemField.getValue().trim();
        if (item.isEmpty()) { error = "Enter item name or ID"; return; }
        try {
            double percent = Double.parseDouble(percentField.getValue().replace(',', '.'));
            if (percent < 1 || percent > 100) { error = "Use 1 to 100 percent"; return; }
            ClientModules.setAutoBuySettings(item, percent);
            Minecraft.getInstance().setScreen(parent);
        } catch (NumberFormatException ex) { error = "Invalid percentage"; }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (width - 300) / 2;
        int top = (height - 190) / 2;
        graphics.fill(left, top, left + 300, top + 190, 0xE8172038);
        graphics.fill(left, top, left + 300, top + 3, 0xFF55CFFF);
        graphics.drawCenteredString(font, "AUTOBUY SETTINGS", width / 2, top + 16, 0xFFEAF6FF);
        graphics.drawString(font, "Item name or ID:", left + 20, top + 48, 0xFFBBD7F0);
        graphics.drawString(font, "Maximum percent of average price:", left + 20, top + 98, 0xFFBBD7F0);
        if (!error.isEmpty()) graphics.drawCenteredString(font, error, width / 2, top + 137, 0xFFFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() { Minecraft.getInstance().setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}

package dev.wildmade.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

public final class HudOverlay {
    private HudOverlay() {}

    public static void initialize() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("wildmade", "client_hud"),
                HudOverlay::render
        );
    }

    private static void drawKey(GuiGraphics graphics, Minecraft client, String label, int x, int y, boolean pressed) {
        graphics.fill(x, y, x + 18, y + 18, pressed ? 0xFF287FA4 : 0xCC18263A);
        graphics.fill(x, y, x + 18, y + 1, pressed ? 0xFF8BE0FF : 0xFF40536A);
        graphics.drawCenteredString(client.font, label, x + 9, y + 5, 0xFFEAF7FF);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        if (ClientModules.isEnabled("WatermarkHUD")) {
            int x = 8, y = 8;
            graphics.fill(x, y, x + 154, y + 42, 0xB8141D32);
            graphics.fill(x, y, x + 154, y + 2, 0xFF55D8FF);
            graphics.drawString(client.font, "АНТИЖАЛОСТЬ", x + 8, y + 7, 0xFFEAF7FF);
            graphics.drawString(client.font, "FPS " + client.getFps(), x + 8, y + 23, 0xFF9FD8F5);
            String coords = String.format(java.util.Locale.ROOT, "XYZ %.0f %.0f %.0f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            graphics.drawString(client.font, coords, x + 164, y + 23, 0xFFEAF7FF);
        }

        if (ClientModules.isEnabled("CoordinatesHUD")) {
            String coordinates = String.format(java.util.Locale.ROOT, "XYZ %.1f / %.1f / %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            int x = 8, y = 55;
            graphics.fill(x - 4, y - 4, x + client.font.width(coordinates) + 5, y + 13, 0xA9141D32);
            graphics.drawString(client.font, coordinates, x, y, 0xFFD8EEFF);
        }

        if (ClientModules.isEnabled("KeystrokesHUD")) {
            int x = 8, y = 80;
            drawKey(graphics, client, "W", x + 20, y, client.options.keyUp.isDown());
            drawKey(graphics, client, "A", x, y + 20, client.options.keyLeft.isDown());
            drawKey(graphics, client, "S", x + 20, y + 20, client.options.keyDown.isDown());
            drawKey(graphics, client, "D", x + 40, y + 20, client.options.keyRight.isDown());
            drawKey(graphics, client, "J", x, y + 40, client.options.keyJump.isDown());
            drawKey(graphics, client, "SH", x + 40, y + 40, client.options.keyShift.isDown());
        }

        if (ClientModules.isEnabled("ArmorHUD")) {
            int x = graphics.guiWidth() / 2 - 36;
            int y = graphics.guiHeight() - 58;
            graphics.fill(x - 4, y - 4, x + 76, y + 20, 0xA9141D32);
            for (int slot = 0; slot < 4; slot++) {
                ItemStack stack = client.player.getInventory().getItem(36 + slot);
                if (!stack.isEmpty()) graphics.renderItem(stack, x + slot * 18, y);
            }
        }

        if (ClientModules.isEnabled("CustomCrosshair")) {
            int cx = graphics.guiWidth() / 2;
            int cy = graphics.guiHeight() / 2;
            graphics.fill(cx - 5, cy, cx - 2, cy + 1, 0xFF78D8FF);
            graphics.fill(cx + 2, cy, cx + 5, cy + 1, 0xFF78D8FF);
            graphics.fill(cx, cy - 5, cx + 1, cy - 2, 0xFF78D8FF);
            graphics.fill(cx, cy + 2, cx + 1, cy + 5, 0xFF78D8FF);
        }

        if (ClientModules.isEnabled("TargetHUD")
                && ClientModules.getSetting("aura.targetHud") >= 0.5
                && client.hitResult instanceof EntityHitResult entityHit) {
            Entity target = entityHit.getEntity();
            if (target == client.player || !target.isAlive()) return;

            int x = graphics.guiWidth() / 2 + 12;
            int y = graphics.guiHeight() / 2 + 12;
            int w = 142, h = 43;
            graphics.fill(x, y, x + w, y + h, 0xD9141D32);
            graphics.fill(x, y, x + 2, y + h, 0xFF55D8FF);
            graphics.drawString(client.font, target.getDisplayName(), x + 9, y + 7, 0xFFEAF7FF);
            graphics.drawString(client.font,
                    String.format(java.util.Locale.ROOT, "%.1f blocks", client.player.distanceTo(target)),
                    x + 9, y + 21, 0xFF9DB5D0);
            if (target instanceof LivingEntity living) {
                float max = Math.max(1.0F, living.getMaxHealth());
                float ratio = Math.max(0.0F, Math.min(1.0F, living.getHealth() / max));
                graphics.fill(x + 9, y + 34, x + w - 9, y + 38, 0xFF34445C);
                graphics.fill(x + 9, y + 34, x + 9 + (int) ((w - 18) * ratio), y + 38, 0xFF55D8A8);
            }
        }
    }
}
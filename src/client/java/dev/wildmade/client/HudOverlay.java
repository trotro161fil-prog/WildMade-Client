package dev.wildmade.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class HudOverlay {
    private HudOverlay() {}

    public static void initialize() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("wildmade", "client_hud"),
                HudOverlay::render
        );
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        if (ClientModules.isEnabled("WatermarkHUD")) {
            int x = 8, y = 8;
            graphics.fill(x, y, x + 154, y + 42, 0xB8141D32);
            graphics.fill(x, y, x + 154, y + 2, 0xFF55D8FF);
            graphics.drawString(client.font, "WILDMADE", x + 8, y + 7, 0xFFEAF7FF);
            graphics.drawString(client.font, "FPS " + client.getFps(), x + 8, y + 23, 0xFF9FD8F5);
            String coords = String.format(java.util.Locale.ROOT, "XYZ %.0f %.0f %.0f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            graphics.drawString(client.font, coords, x + 164, y + 23, 0xFFEAF7FF);
        }

        if (ClientModules.isEnabled("TargetHUD")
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

package dev.wildmade.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class ClientModules {
    private static final Map<String, Boolean> ENABLED = new LinkedHashMap<>();
    private static final long ATTACK_DELAY_MS = 220L;
    private static final long KILLAURA_DELAY_MS = 500L;
    private static long lastKillAuraAttack;
    private static long lastCriticalAttack;
    private static boolean killAura360 = true;
    private static boolean flyActivatedByModule;
    private static final Map<String, Double> SETTINGS = new LinkedHashMap<>();
    private static Path moduleConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("wildmade-modules.properties");
    }
    private static void loadModuleSettings() {
        SETTINGS.put("aura.range", 3.0);
        SETTINGS.put("aura.delay", 500.0);
        SETTINGS.put("aura.fov", 360.0);
        SETTINGS.put("aura.targetHud", 1.0);
        SETTINGS.put("aim.range", 5.0);
        SETTINGS.put("aim.smoothing", 0.18);
        SETTINGS.put("speed.multiplier", 1.12);
        SETTINGS.put("spider.climb", 0.18);
        SETTINGS.put("fullbright.level", 16.0);
        SETTINGS.put("legit.range", 3.6);
        SETTINGS.put("legit.delay", 220.0);
        SETTINGS.put("trigger.range", 3.2);
        SETTINGS.put("trigger.delay", 250.0);
        SETTINGS.put("crit.range", 3.2);
        SETTINGS.put("crit.delay", 250.0);
        SETTINGS.put("esp.range", 48.0);
        SETTINGS.put("blockesp.range", 48.0);
        SETTINGS.put("blockesp.chests", 1.0);
        SETTINGS.put("blockesp.ender", 1.0);
        SETTINGS.put("blockesp.spawners", 1.0);
        Properties p = new Properties();
        Path path = moduleConfigPath();
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) { p.load(in); }
            catch (IOException ignored) {}
        }
        for (String key : SETTINGS.keySet()) {
            try { SETTINGS.put(key, Double.parseDouble(p.getProperty(key, SETTINGS.get(key).toString()))); }
            catch (NumberFormatException ignored) {}
        }
        clampSettings();
    }
    private static void clampSettings() {
        SETTINGS.put("aura.range", clamp(getSetting("aura.range"), 2.0, 6.0));
        SETTINGS.put("aura.delay", clamp(getSetting("aura.delay"), 100.0, 1000.0));
        SETTINGS.put("aura.fov", getSetting("aura.fov") >= 180.0 ? 360.0 : 75.0);
        SETTINGS.put("aura.targetHud", getSetting("aura.targetHud") >= 0.5 ? 1.0 : 0.0);
        SETTINGS.put("aim.range", clamp(getSetting("aim.range"), 2.0, 8.0));
        SETTINGS.put("aim.smoothing", clamp(getSetting("aim.smoothing"), 0.05, 0.50));
        SETTINGS.put("speed.multiplier", clamp(getSetting("speed.multiplier"), 1.02, 1.35));
        SETTINGS.put("spider.climb", clamp(getSetting("spider.climb"), 0.05, 0.30));
        SETTINGS.put("fullbright.level", clamp(getSetting("fullbright.level"), 1.0, 16.0));
        SETTINGS.put("legit.range", clamp(getSetting("legit.range"), 2.0, 6.0));
        SETTINGS.put("legit.delay", clamp(getSetting("legit.delay"), 100.0, 1000.0));
        SETTINGS.put("trigger.range", clamp(getSetting("trigger.range"), 2.0, 6.0));
        SETTINGS.put("trigger.delay", clamp(getSetting("trigger.delay"), 100.0, 1000.0));
        SETTINGS.put("crit.range", clamp(getSetting("crit.range"), 2.0, 6.0));
        SETTINGS.put("crit.delay", clamp(getSetting("crit.delay"), 100.0, 1000.0));
        SETTINGS.put("esp.range", clamp(getSetting("esp.range"), 16.0, 128.0));
        SETTINGS.put("blockesp.range", clamp(getSetting("blockesp.range"), 8.0, 64.0));
        for (String key : new String[]{"blockesp.chests", "blockesp.ender", "blockesp.spawners"}) SETTINGS.put(key, getSetting(key) >= 0.5 ? 1.0 : 0.0);
        SETTINGS.put("blockesp.range", clamp(getSetting("blockesp.range"), 8.0, 64.0));
        for (String key : new String[]{"blockesp.chests", "blockesp.ender", "blockesp.spawners"}) {
            SETTINGS.put(key, getSetting(key) >= 0.5 ? 1.0 : 0.0);
        }
    }
    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
    public static double getSetting(String key) {
        return SETTINGS.getOrDefault(key, 0.0);
    }
    public static void setSetting(String key, double value) {
        if (!SETTINGS.containsKey(key)) return;
        SETTINGS.put(key, value);
        clampSettings();
        Properties p = new Properties();
        SETTINGS.forEach((k, v) -> p.setProperty(k, Double.toString(v)));
        try {
            Path path = moduleConfigPath();
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) { p.store(out, "Weldon module settings"); }
        } catch (IOException ignored) {}
    }

    public static boolean isKillAura360() { return killAura360; }
    public static void toggleKillAuraMode() { killAura360 = !killAura360; }

    private static String autoBuyItem = "";
    private static double autoBuyPercent = 80.0;
    private static Double previousGamma;
    private static boolean playerEspApplied;

    public static String autoBuyItem() { return autoBuyItem; }
    public static double autoBuyPercent() { return autoBuyPercent; }
    public static void setAutoBuySettings(String item, double percent) {
        autoBuyItem = item == null ? "" : item.trim();
        autoBuyPercent = Math.max(1.0, Math.min(100.0, percent));
        saveAutoBuySettings();
    }

    private static Path autoBuyConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("wildmade-autobuy.properties");
    }

    private static void loadAutoBuySettings() {
        Path path = autoBuyConfigPath();
        if (!Files.exists(path)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            autoBuyItem = properties.getProperty("item", "");
            autoBuyPercent = Double.parseDouble(properties.getProperty("percent", "80"));
            autoBuyPercent = Math.max(1.0, Math.min(100.0, autoBuyPercent));
        } catch (IOException | NumberFormatException ignored) {
            autoBuyItem = "";
            autoBuyPercent = 80.0;
        }
    }

    private static void saveAutoBuySettings() {
        Properties properties = new Properties();
        properties.setProperty("item", autoBuyItem);
        properties.setProperty("percent", Double.toString(autoBuyPercent));
        try {
            Path path = autoBuyConfigPath();
            Files.createDirectories(path.getParent());
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "WildMade AutoBuy settings");
            }
        } catch (IOException ignored) {
            // Settings remain active for this game session.
        }
    }

    private static long lastAuraAttack;

    static {
        ENABLED.put("LegitAura", false);
        ENABLED.put("AimAssist", false);
        ENABLED.put("KillAura", false);
        ENABLED.put("Speed", false);
        ENABLED.put("Fly", false);
        ENABLED.put("Spider", false);
        ENABLED.put("TriggerBot", false);
        ENABLED.put("Criticals", false);
        ENABLED.put("AutoSprint", false);
        ENABLED.put("KeystrokesHUD", true);
        ENABLED.put("CoordinatesHUD", false);
        ENABLED.put("CustomCrosshair", false);
        ENABLED.put("AutoBuy", false);
        ENABLED.put("Fullbright", false);
        ENABLED.put("PlayerESP", false);
        ENABLED.put("MobESP", false);
        ENABLED.put("BlockESP", false);
        ENABLED.put("WatermarkHUD", true);
        ENABLED.put("TargetHUD", true);
    }

    private ClientModules() {}

    public static void initialize() {
        loadAutoBuySettings();
        loadModuleSettings();
        ClientTickEvents.END_CLIENT_TICK.register(ClientModules::tick);
    }

    public static boolean isEnabled(String name) {
        return ENABLED.getOrDefault(name, false);
    }

    public static void toggle(String name) {
        if (!ENABLED.containsKey(name)) return;
        ENABLED.put(name, !ENABLED.get(name));
        if (name.equals("Fullbright") && !ENABLED.get(name)) restoreGamma();
    }

    public static Map<String, Boolean> modules() {
        return Map.copyOf(ENABLED);
    }

    private static void tick(Minecraft client) {
        applyVisualModules(client);
        if (client.player == null || client.level == null) return;
        applyMovementModules(client);
        if (isEnabled("AutoSprint")) applyAutoSprint(client);
        if (isEnabled("TriggerBot")) runTriggerBot(client);
        if (isEnabled("Criticals")) runCriticals(client);
        if (client.gameMode == null) return;
        if (isEnabled("AimAssist")) applyAimAssist(client);
        if (isEnabled("LegitAura")) runLegitAura(client);
        if (isEnabled("KillAura")) runKillAura(client);
    }

    private static void applyVisualModules(Minecraft client) {
        if (client.options != null && isEnabled("Fullbright")) {
            if (previousGamma == null) previousGamma = client.options.gamma().get();
            client.options.gamma().set(getSetting("fullbright.level"));
        } else {
            restoreGamma();
        }

        if (client.level == null) {
            playerEspApplied = false;
            return;
        }
        boolean enabled = isEnabled("PlayerESP") && client.player != null;
        for (Player player : client.level.players()) {
            if (player == client.player) continue;
            if (enabled) {
                player.setGlowingTag(true);
                playerEspApplied = true;
            } else if (playerEspApplied) {
                player.setGlowingTag(false);
            }
        }
        if (!enabled) playerEspApplied = false;

        boolean mobsEnabled = isEnabled("MobESP") && client.player != null;
        if (client.player != null) {
            for (Mob mob : client.level.getEntitiesOfClass(Mob.class, client.player.getBoundingBox().inflate(getSetting("esp.range")))) {
                mob.setGlowingTag(mobsEnabled);
            }
        }
    }

    private static void restoreGamma() {
        Minecraft client = Minecraft.getInstance();
        if (previousGamma != null && client.options != null) {
            client.options.gamma().set(previousGamma);
            previousGamma = null;
        }
    }


    /**
     * Basic client-side movement modules. These change ordinary local movement
     * velocity only; they do not spoof packets or attempt to bypass server checks.
     */
    private static void applyMovementModules(Minecraft client) {
        Player player = client.player;
        Vec3 velocity = player.getDeltaMovement();

        if (isEnabled("Speed")) {
            double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            if (horizontal > 0.015) {
                double cap = 0.42;
                double next = Math.min(cap, horizontal * getSetting("speed.multiplier"));
                double scale = next / horizontal;
                velocity = new Vec3(velocity.x * scale, velocity.y, velocity.z * scale);
            }
        }

        if (isEnabled("Spider") && player.horizontalCollision && !player.onGround()
                && !player.isInWater() && !player.isInLava()) {
            velocity = new Vec3(velocity.x, getSetting("spider.climb"), velocity.z);
        }

        player.setDeltaMovement(velocity);
        applyFly(client);
    }

    /**
     * Uses vanilla flight only when the server/world has granted mayfly.
     * This deliberately does not fabricate movement or override server permissions.
     */
    private static void applyFly(Minecraft client) {
        Player player = client.player;
        if (player == null) return;
        var abilities = player.getAbilities();

        if (isEnabled("Fly")) {
            if (abilities.mayfly) {
                if (!abilities.flying) {
                    abilities.flying = true;
                    flyActivatedByModule = true;
                }
            } else {
                flyActivatedByModule = false;
            }
        } else if (flyActivatedByModule) {
            abilities.flying = false;
            flyActivatedByModule = false;
        }
    }

    private static void applyAutoSprint(Minecraft client) {
        Player player = client.player;
        boolean movingForward = client.options.keyUp.isDown();
        if (movingForward && !client.options.keyShift.isDown() && player.getFoodData().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }

    private static void runTriggerBot(Minecraft client) {
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || target == client.player || !target.isAlive()) return;
        if (!client.player.hasLineOfSight(target) || client.player.distanceToSqr(target) > getSetting("trigger.range") * getSetting("trigger.range")) return;
        if (client.player.getAttackStrengthScale(0.0F) < 0.92F || client.gameMode == null) return;
        client.gameMode.attack(client.player, target);
        client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        client.player.resetAttackStrengthTicker();
    }

    /**
     * Vanilla-valid critical helper: attacks only while the player is already
     * naturally descending. It does not spoof movement or bypass anticheat.
     */
    private static void runCriticals(Minecraft client) {
        Player player = client.player;
        if (isEnabled("KillAura") || !client.options.keyAttack.isDown()
                || !(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || target == player || !target.isAlive()) return;
        if (!player.hasLineOfSight(target) || player.distanceToSqr(target) > getSetting("crit.range") * getSetting("crit.range")) return;
        if (player.onGround() || player.getDeltaMovement().y >= -0.08 || player.fallDistance <= 0.0F) return;
        if (player.isInWater() || player.isInLava() || player.isPassenger() || player.isFallFlying()) return;
        if (player.getAttackStrengthScale(0.0F) < 0.92F || client.gameMode == null) return;
        long now = System.currentTimeMillis();
        if (now - lastCriticalAttack < (long) getSetting("crit.delay")) return;
        client.gameMode.attack(player, target);
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        player.resetAttackStrengthTicker();
        lastCriticalAttack = now;
    }

    private static void runKillAura(Minecraft client) {
        Player player = client.player;
        Player target = nearestPlayer(client, getSetting("aura.range"), (float) getSetting("aura.fov"));
        if (target == null || !player.hasLineOfSight(target)) return;

        // Use ordinary visible player rotations; no silent rotations or packet spoofing.
        float[] angles = getAimAngles(player, target);
        float yawError = Math.abs(wrapDegrees(angles[0] - player.getYRot()));
        float pitchError = Math.abs(wrapDegrees(angles[1] - player.getXRot()));
        if (yawError > 6.0F || pitchError > 6.0F) {
            rotateToward(player, angles, 18.0F, 12.0F);
            return;
        }
        if (player.getAttackStrengthScale(0.0F) < 0.95F) return;

        long now = System.currentTimeMillis();
        if (now - lastKillAuraAttack < (long) getSetting("aura.delay")) return;
        client.gameMode.attack(player, target);
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        player.resetAttackStrengthTicker();
        lastKillAuraAttack = now;
    }

    private static void applyAimAssist(Minecraft client) {
        if (!client.options.keyAttack.isDown()) return;
        Player player = client.player;
        Player target = nearestPlayer(client, getSetting("aim.range"), 55.0F);
        if (target == null || !player.hasLineOfSight(target)) return;
        float smoothing = (float) getSetting("aim.smoothing");
        rotateToward(player, getAimAngles(player, target), 40.0F * smoothing, 28.0F * smoothing);
    }

    private static float[] getAimAngles(Player player, Entity target) {
        Vec3 delta = target.getBoundingBox().getCenter().subtract(player.getEyePosition());
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y,
                Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
        return new float[]{yaw, pitch};
    }

    private static void rotateToward(Player player, float[] angles, float maxYawStep, float maxPitchStep) {
        float yawDelta = wrapDegrees(angles[0] - player.getYRot());
        float pitchDelta = wrapDegrees(angles[1] - player.getXRot());
        float yawStep = Math.max(-maxYawStep, Math.min(maxYawStep, yawDelta));
        float pitchStep = Math.max(-maxPitchStep, Math.min(maxPitchStep, pitchDelta));
        player.setYRot(player.getYRot() + yawStep);
        player.setXRot(Math.max(-90.0F, Math.min(90.0F, player.getXRot() + pitchStep)));
    }

    private static void runLegitAura(Minecraft client) {
        if (!client.options.keyAttack.isDown()) return;
        Player target = nearestPlayer(client, getSetting("legit.range"), 18.0F);
        if (target == null || !isWithinAim(client.player, target, 8.0F)) return;
        if (client.player.getAttackStrengthScale(0.0F) < 0.9F) return;
        long now = System.currentTimeMillis();
        if (now - lastAuraAttack < (long) getSetting("legit.delay")) return;
        client.gameMode.attack(client.player, target);
        client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        client.player.resetAttackStrengthTicker();
        lastAuraAttack = now;
    }

    private static Player nearestPlayer(Minecraft client, double range, float fov) {
        Player best = null;
        double bestDistance = range * range;
        for (Player candidate : client.level.players()) {
            if (candidate == client.player || !candidate.isAlive() || candidate.isSpectator()) continue;
            double distance = client.player.distanceToSqr(candidate);
            if (distance >= bestDistance || !isWithinAim(client.player, candidate, fov)) continue;
            best = candidate;
            bestDistance = distance;
        }
        return best;
    }

    private static boolean isWithinAim(Player player, Entity target, float toleranceDegrees) {
        Vec3 delta = target.getBoundingBox().getCenter().subtract(player.getEyePosition());
        float targetYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        return Math.abs(wrapDegrees(targetYaw - player.getYRot())) <= toleranceDegrees;
    }

    private static float wrapDegrees(float value) {
        value %= 360.0F;
        if (value >= 180.0F) value -= 360.0F;
        if (value < -180.0F) value += 360.0F;
        return value;
    }
}

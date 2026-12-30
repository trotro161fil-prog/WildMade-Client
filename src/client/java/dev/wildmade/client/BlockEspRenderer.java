package dev.wildmade.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.chunk.LevelChunk;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.List;

public final class BlockEspRenderer {
    private record MarkedBlock(BlockPos pos, int color) {}
    private static final List<MarkedBlock> MARKED = new ArrayList<>();
    private static long lastScan = 0L;
    private static BlockPos lastCenter;

    private BlockEspRenderer() {}

    public static void initialize() {
        WorldRenderEvents.AFTER_ENTITIES.register(BlockEspRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (!ClientModules.isEnabled("BlockESP") || client.level == null || client.player == null
                || context.consumers() == null || context.matrices() == null) return;

        int range = (int) ClientModules.getSetting("blockesp.range");
        BlockPos center = client.player.blockPosition();
        long now = System.currentTimeMillis();
        if (lastCenter == null || lastCenter.distManhattan(center) > 4 || now - lastScan > 1000L) {
            scan(client, center, range);
            lastCenter = center;
            lastScan = now;
        }

        Vec3 camera = context.gameRenderer().getMainCamera().getCameraPos();
        VertexConsumer lines = context.consumers().getBuffer(RenderTypes.lines());
        for (MarkedBlock marked : MARKED) {
            BlockPos pos = marked.pos();
            if (pos.distToCenterSqr(center.getX(), center.getY(), center.getZ()) > (double) range * range) continue;
            BlockState state = client.level.getBlockState(pos);
            if (state.isAir()) continue;
            ShapeRenderer.renderShape(context.matrices(), lines, state.getShape(client.level, pos),
                    pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z,
                    marked.color(), 2.0F);
        }
    }

    private static void scan(Minecraft client, BlockPos center, int range) {
        MARKED.clear();
        int minChunkX = (center.getX() - range) >> 4;
        int maxChunkX = (center.getX() + range) >> 4;
        int minChunkZ = (center.getZ() - range) >> 4;
        int maxChunkZ = (center.getZ() + range) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                LevelChunk chunk = client.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
                if (chunk == null) continue;
                for (BlockPos pos : chunk.getBlockEntities().keySet()) {
                    if (pos.distToCenterSqr(center.getX(), center.getY(), center.getZ()) > (double) range * range) continue;
                    BlockState state = client.level.getBlockState(pos);
                    if (ClientModules.getSetting("blockesp.chests") >= 0.5
                            && (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST))) {
                        MARKED.add(new MarkedBlock(pos.immutable(), 0xFFFFC45C));
                    } else if (ClientModules.getSetting("blockesp.ender") >= 0.5 && state.is(Blocks.ENDER_CHEST)) {
                        MARKED.add(new MarkedBlock(pos.immutable(), 0xFFB77CFF));
                    } else if (ClientModules.getSetting("blockesp.spawners") >= 0.5 && state.is(Blocks.SPAWNER)) {
                        MARKED.add(new MarkedBlock(pos.immutable(), 0xFF65E6A5));
                    }
                }
            }
        }
    }
}

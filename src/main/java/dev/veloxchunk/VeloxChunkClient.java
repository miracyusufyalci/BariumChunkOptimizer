package dev.veloxchunk;

import dev.veloxchunk.compat.AdaptiveLoadBalancer;
import dev.veloxchunk.compat.ModCompatBridge;
import dev.veloxchunk.config.VeloxChunkConfig;
import dev.veloxchunk.lod.ChunkLodEngine;
import dev.veloxchunk.lod.ChunkScheduler;
import dev.veloxchunk.memory.MemoryPoolManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * VeloxChunk — Minecraft Fabric İstemci Giriş Noktası
 * Hedef Sürüm: 26.3 (Resmi Mojang Mappings / Java 25)
 * Maksimum Chunk Sınırı: 256
 */
public final class VeloxChunkClient implements ClientModInitializer {
    public static final String MOD_ID = "veloxchunk";
    public static final Logger LOGGER = LoggerFactory.getLogger("VeloxChunk");

    private static VeloxChunkConfig config;
    private static MemoryPoolManager memoryPool;
    private static ChunkLodEngine lodEngine;
    private static ChunkScheduler chunkScheduler;
    private static ModCompatBridge compatBridge;
    private static AdaptiveLoadBalancer loadBalancer;

    @Override
    public void onInitializeClient() {
        config = VeloxChunkConfig.loadOrCreate();
        compatBridge = new ModCompatBridge();
        compatBridge.detectInstalledMods();

        memoryPool = new MemoryPoolManager(
                config.memoryBudgetMb,
                config.enableMemorySlabPool,
                config.enablePalettedCompression,
                config.gcPauseGuard
        );

        loadBalancer = new AdaptiveLoadBalancer(config.targetFps, config.adaptiveTickThrottle, compatBridge);
        lodEngine = new ChunkLodEngine(config, memoryPool, compatBridge);
        chunkScheduler = new ChunkScheduler(
                config.enableAsyncChunkMeshing ? config.workerThreads : 1,
                config.fovPriorityBoost,
                loadBalancer
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                return;
            }
            loadBalancer.sampleFrameTick();
            lodEngine.updatePlayerOrigin(client.player.chunkPosition().x, client.player.chunkPosition().z);
            chunkScheduler.drainBudgetedQueue(loadBalancer.computeChunkUploadBudgetMs());
            memoryPool.trimIfNeeded(loadBalancer.isMemoryPressureHigh());
        });

        WorldRenderEvents.LAST.register(context -> {
            if (!compatBridge.shouldYieldFarLodToExternalMod()) {
                lodEngine.renderFarRings(context.camera(), context.deltaTracker());
            }
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            chunkScheduler.shutdown();
            memoryPool.releaseAll();
        }, "VeloxChunk-Shutdown"));

        LOGGER.info(
                "{} baslatildi | Surum: {} | Maks Chunk: {} | Is Parcacigi: {} | Uyumluluk: {}",
                "VeloxChunk",
                "26.3",
                config.maxRenderDistance,
                config.workerThreads,
                compatBridge.getDetectedModIds()
        );
    }

    public static VeloxChunkConfig getConfig() { return config; }
    public static MemoryPoolManager getMemoryPool() { return memoryPool; }
    public static ChunkLodEngine getLodEngine() { return lodEngine; }
    public static ChunkScheduler getChunkScheduler() { return chunkScheduler; }
    public static ModCompatBridge getCompatBridge() { return compatBridge; }
    public static AdaptiveLoadBalancer getLoadBalancer() { return loadBalancer; }
}

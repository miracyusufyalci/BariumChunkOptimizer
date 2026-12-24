package dev.veloxchunk.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VeloxChunkConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("veloxchunk.json");

    // Chunk & LOD ayarlari (32 -> 256)
    public int maxRenderDistance = 256;
    public int activeRenderDistance = 128;
    public int lodFullRadius = 16;
    public int lodReducedRadius = 44;
    public int lodImpostorRadius = 96;

    // Is parcacigi ve kamera onceligi
    public boolean enableAsyncChunkMeshing = true;
    public int workerThreads = 4;
    public boolean fovPriorityBoost = true;

    // Bellek ve GC koruma ayarlari
    public boolean enableMemorySlabPool = true;
    public boolean enablePalettedCompression = true;
    public int memoryBudgetMb = 512;
    public boolean gcPauseGuard = true;

    // Dusuk sistem & agir mod korumasi
    public int targetFps = 60;
    public boolean adaptiveTickThrottle = true;
    public boolean particleAndEntityGuard = true;
    public boolean lightClientStartup = true;

    public static VeloxChunkConfig loadOrCreate() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                VeloxChunkConfig loaded = GSON.fromJson(reader, VeloxChunkConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    return loaded;
                }
            } catch (IOException ignored) {
                // Bozuk konfigurasyon dosyasini varsayilanlarla yenile
            }
        }
        VeloxChunkConfig defaults = new VeloxChunkConfig();
        defaults.save();
        return defaults;
    }

    public void sanitize() {
        maxRenderDistance = Math.max(32, Math.min(256, maxRenderDistance));
        activeRenderDistance = Math.max(2, Math.min(maxRenderDistance, activeRenderDistance));
        lodFullRadius = Math.max(2, Math.min(activeRenderDistance, lodFullRadius));
        lodReducedRadius = Math.max(lodFullRadius, Math.min(activeRenderDistance, lodReducedRadius));
        lodImpostorRadius = Math.max(lodReducedRadius, Math.min(activeRenderDistance, lodImpostorRadius));
        workerThreads = Math.max(1, Math.min(Runtime.getRuntime().availableProcessors(), workerThreads));
        memoryBudgetMb = Math.max(128, Math.min(4096, memoryBudgetMb));
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }
}

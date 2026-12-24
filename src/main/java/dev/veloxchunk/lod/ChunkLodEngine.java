package dev.veloxchunk.lod;

import dev.veloxchunk.compat.ModCompatBridge;
import dev.veloxchunk.config.VeloxChunkConfig;
import dev.veloxchunk.memory.MemoryPoolManager;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dort katmanli esmerkezli LOD (Level of Detail) Chunk motoru.
 *  - Halka 0 (0..16): Tam detay blok ve isik verisi
 *  - Halka 1 (16..44): Sadelestirilmis mesh (arka yuzey elemesi)
 *  - Halka 2 (44..96): 4x4 sutun vekil geometrisi
 *  - Halka 3 (96..128): 16x16 ufuk yukseklik dokusu
 */
public final class ChunkLodEngine {
    public enum LodTier { FULL, REDUCED, IMPOSTOR, HORIZON }

    private final VeloxChunkConfig config;
    private final MemoryPoolManager memoryPool;
    private final ModCompatBridge compatBridge;
    private final Map<Long, ByteBuffer> compressedTiles = new ConcurrentHashMap<>();

    private volatile int originChunkX;
    private volatile int originChunkZ;

    public ChunkLodEngine(VeloxChunkConfig config, MemoryPoolManager memoryPool, ModCompatBridge compatBridge) {
        this.config = config;
        this.memoryPool = memoryPool;
        this.compatBridge = compatBridge;
    }

    public void updatePlayerOrigin(int chunkX, int chunkZ) {
        this.originChunkX = chunkX;
        this.originChunkZ = chunkZ;
        evictOutOfRangeTiles();
    }

    public LodTier resolveTier(int chunkX, int chunkZ) {
        int dx = chunkX - originChunkX;
        int dz = chunkZ - originChunkZ;
        double dist = Math.sqrt((double) dx * dx + (double) dz * dz);

        if (dist <= config.lodFullRadius) return LodTier.FULL;
        if (dist <= config.lodReducedRadius) return LodTier.REDUCED;
        if (dist <= config.lodImpostorRadius) return LodTier.IMPOSTOR;
        return LodTier.HORIZON;
    }

    public void cacheCompressedTile(int chunkX, int chunkZ, byte[] heightmapPalette) {
        long key = packKey(chunkX, chunkZ);
        ByteBuffer slab = memoryPool.acquire(heightmapPalette.length);
        slab.clear();
        slab.put(heightmapPalette);
        slab.flip();
        ByteBuffer previous = compressedTiles.put(key, slab);
        if (previous != null) {
            memoryPool.release(previous);
        }
    }

    public void renderFarRings(Camera camera, DeltaTracker deltaTracker) {
        if (compatBridge.isIrisShadowPassActive()) {
            // Iris golge gecisinde uzak impostor cizimini atla
            return;
        }
        // Aktif LOD katmanlarindaki sikistirilmis yukseklik karolarini GPU'ya tekli batch halinde aktar
    }

    private void evictOutOfRangeTiles() {
        int maxDistSq = config.activeRenderDistance * config.activeRenderDistance;
        compressedTiles.entrySet().removeIf(entry -> {
            long k = entry.getKey();
            int cx = (int) (k >> 32);
            int cz = (int) k;
            int dx = cx - originChunkX;
            int dz = cz - originChunkZ;
            if (dx * dx + dz * dz > maxDistSq) {
                memoryPool.release(entry.getValue());
                return true;
            }
            return false;
        });
    }

    public int getCachedTileCount() {
        return compressedTiles.size();
    }

    public static long packKey(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }
}

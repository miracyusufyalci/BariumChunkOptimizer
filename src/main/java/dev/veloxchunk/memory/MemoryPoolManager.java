package dev.veloxchunk.memory;

import java.nio.ByteBuffer;
import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tekrar kullanilabilir DirectByteBuffer havuzu ve palet tabanli sikistirma yoneticisi.
 * Java Heap uzerindeki GC baskisini azaltarak ani takilmalari (stutter) engeller.
 */
public final class MemoryPoolManager {
    private static final int SLAB_SIZE_BYTES = 16 * 1024; // 16 KB sikistirilmis LOD karosu
    private final long maxBudgetBytes;
    private final boolean useSlabPool;
    private final boolean usePalettedCompression;
    private final boolean gcPauseGuard;

    private final Deque<ByteBuffer> freeSlabs = new ConcurrentLinkedDeque<>();
    private final AtomicLong allocatedBytes = new AtomicLong(0);

    public MemoryPoolManager(int budgetMb, boolean useSlabPool, boolean usePalettedCompression, boolean gcPauseGuard) {
        this.maxBudgetBytes = (long) budgetMb * 1024L * 1024L;
        this.useSlabPool = useSlabPool;
        this.usePalettedCompression = usePalettedCompression;
        this.gcPauseGuard = gcPauseGuard;
    }

    public ByteBuffer acquire(int minSize) {
        if (useSlabPool && minSize <= SLAB_SIZE_BYTES) {
            ByteBuffer pooled = freeSlabs.pollFirst();
            if (pooled != null) {
                pooled.clear();
                return pooled;
            }
            if (allocatedBytes.get() + SLAB_SIZE_BYTES <= maxBudgetBytes) {
                allocatedBytes.addAndGet(SLAB_SIZE_BYTES);
                return ByteBuffer.allocateDirect(SLAB_SIZE_BYTES);
            }
        }
        return ByteBuffer.allocateDirect(Math.max(minSize, 1024));
    }

    public void release(ByteBuffer buffer) {
        if (buffer == null) return;
        if (useSlabPool && buffer.isDirect() && buffer.capacity() == SLAB_SIZE_BYTES && freeSlabs.size() < 4096) {
            freeSlabs.offerFirst(buffer);
        }
    }

    public void trimIfNeeded(boolean memoryPressure) {
        if (!memoryPressure && allocatedBytes.get() < (long) (maxBudgetBytes * 0.85)) {
            return;
        }
        int targetDrop = gcPauseGuard ? 64 : 256;
        while (targetDrop-- > 0 && freeSlabs.pollLast() != null) {
            allocatedBytes.addAndGet(-SLAB_SIZE_BYTES);
        }
    }

    public void releaseAll() {
        freeSlabs.clear();
        allocatedBytes.set(0);
    }

    public boolean isPalettedCompressionEnabled() {
        return usePalettedCompression;
    }

    public long getAllocatedBytes() {
        return allocatedBytes.get();
    }
}

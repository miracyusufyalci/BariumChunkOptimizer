package dev.veloxchunk.lod;

import dev.veloxchunk.compat.AdaptiveLoadBalancer;

import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;

/**
 * Kamera bakis yonune (FOV) ve kare suresi butcesine gore asenkron chunk kuyrugu.
 */
public final class ChunkScheduler {
    public record ChunkTask(int chunkX, int chunkZ, double priorityScore, Runnable job) {}

    private final ExecutorService workers;
    private final PriorityBlockingQueue<ChunkTask> queue;
    private final boolean fovPriorityBoost;
    private final AdaptiveLoadBalancer loadBalancer;

    public ChunkScheduler(int threadCount, boolean fovPriorityBoost, AdaptiveLoadBalancer loadBalancer) {
        this.fovPriorityBoost = fovPriorityBoost;
        this.loadBalancer = loadBalancer;
        this.queue = new PriorityBlockingQueue<>(256, Comparator.comparingDouble(ChunkTask::priorityScore));
        this.workers = Executors.newFixedThreadPool(Math.max(1, threadCount), r -> {
            Thread t = new Thread(r, "VeloxChunk-Worker");
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        });
    }

    public void enqueue(int chunkX, int chunkZ, double distanceSq, double dotWithCameraLook, Runnable job) {
        double fovBias = fovPriorityBoost && dotWithCameraLook > 0.35 ? 0.32 : 1.0;
        double score = distanceSq * fovBias;
        queue.offer(new ChunkTask(chunkX, chunkZ, score, job));
    }

    public void drainBudgetedQueue(double budgetMs) {
        long startNs = System.nanoTime();
        long limitNs = (long) (budgetMs * 1_000_000.0);

        while (!queue.isEmpty() && (System.nanoTime() - startNs) < limitNs) {
            ChunkTask task = queue.poll();
            if (task == null) break;
            if (loadBalancer.isFrameBudgetExhausted()) break;
            workers.submit(task.job());
        }
    }

    public void shutdown() {
        workers.shutdownNow();
    }
}

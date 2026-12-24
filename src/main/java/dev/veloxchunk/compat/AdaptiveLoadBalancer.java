package dev.veloxchunk.compat;

/**
 * Uyarlamali yuk dengeleyici:
 * Son kare surelerinin ortalamasini takip eder ve agir modlar CPU/GPU'yu zorladiginda
 * chunk yukleme butcesini otomatik daraltarak FPS dususunu onler.
 */
public final class AdaptiveLoadBalancer {
    private final double targetFrameMs;
    private final boolean enabled;
    private final ModCompatBridge compatBridge;

    private double smoothedFrameMs = 8.0;
    private int burstCounter = 0;

    public AdaptiveLoadBalancer(int targetFps, boolean enabled, ModCompatBridge compatBridge) {
        this.targetFrameMs = 1000.0 / Math.max(30, targetFps);
        this.enabled = enabled;
        this.compatBridge = compatBridge;
    }

    public void recordFrameDurationMs(double frameMs) {
        this.smoothedFrameMs = (this.smoothedFrameMs * 0.85) + (frameMs * 0.15);
    }

    public void sampleFrameTick() {
        if (burstCounter > 0) burstCounter--;
    }

    public double computeChunkUploadBudgetMs() {
        double baseBudget = Math.max(1.2, Math.min(6.5, targetFrameMs * 0.22));
        if (!enabled) return baseBudget;

        double loadRatio = smoothedFrameMs / targetFrameMs;
        double externalFactor = compatBridge.getExternalLoadThrottleMultiplier();
        if (loadRatio > 1.05) {
            return Math.max(0.8, baseBudget * 0.45 * externalFactor);
        }
        return baseBudget * externalFactor;
    }

    public boolean shouldDeferTerrainBurst() {
        if (!enabled) return false;
        if (smoothedFrameMs > targetFrameMs * 1.25 && burstCounter < 8) {
            burstCounter++;
            return true;
        }
        return false;
    }

    public boolean isFrameBudgetExhausted() {
        return enabled && smoothedFrameMs > targetFrameMs * 1.35;
    }

    public boolean isMemoryPressureHigh() {
        Runtime rt = Runtime.getRuntime();
        double usedRatio = (double) (rt.totalMemory() - rt.freeMemory()) / Math.max(1, rt.maxMemory());
        return usedRatio > 0.82;
    }
}

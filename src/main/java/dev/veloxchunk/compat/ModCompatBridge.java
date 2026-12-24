package dev.veloxchunk.compat;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Agir modlar ve diger optimizasyon modlari ile cakismayi onleyen calisma zamani koprusu.
 */
public final class ModCompatBridge {
    public enum Strategy { DELEGATE, SYNC, COOPERATE, THROTTLE }

    private final Map<String, Strategy> activeStrategies = new LinkedHashMap<>();

    public void detectInstalledMods() {
        activeStrategies.clear();
        registerIfLoaded("sodium", Strategy.DELEGATE); // Sodium: Görev Devri
        registerIfLoaded("iris", Strategy.SYNC); // Iris Shaders: Senkronize
        registerIfLoaded("lithium", Strategy.DELEGATE); // Lithium: Görev Devri
        registerIfLoaded("create", Strategy.THROTTLE); // Create Fabric: Yük Dengeleme
        registerIfLoaded("ferritecore", Strategy.COOPERATE); // FerriteCore: İş Birliği
        registerIfLoaded("immediatelyfast", Strategy.COOPERATE); // ImmediatelyFast: İş Birliği
    }

    private void registerIfLoaded(String modId, Strategy strategy) {
        if (FabricLoader.getInstance().isModLoaded(modId)) {
            activeStrategies.put(modId, strategy);
        }
    }

    public boolean shouldYieldFarLodToExternalMod() {
        return activeStrategies.containsKey("distanthorizons");
    }

    public boolean hasHeavyKineticOrEditMod() {
        return activeStrategies.containsKey("create") || activeStrategies.containsKey("worldedit");
    }

    public boolean isIrisShadowPassActive() {
        return activeStrategies.containsKey("iris");
    }

    public double getExternalLoadThrottleMultiplier() {
        if (activeStrategies.containsKey("iris") && hasHeavyKineticOrEditMod()) return 0.45;
        if (activeStrategies.containsKey("iris")) return 0.65;
        if (hasHeavyKineticOrEditMod()) return 0.70;
        return 1.0;
    }

    public Set<String> getDetectedModIds() {
        return Collections.unmodifiableSet(activeStrategies.keySet());
    }
}

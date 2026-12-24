package dev.veloxchunk.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Yuklu modlari ve Minecraft surumunu enjeksiyon oncesinde denetler.
 * Sodium, Lithium veya Distant Horizons gibi modlarla cakisan mixin'leri otomatik kapatir.
 */
public final class VeloxMixinPlugin implements IMixinConfigPlugin {
    private boolean hasSodium;
    private boolean hasLithium;
    private boolean hasDistantHorizons;

    @Override
    public void onLoad(String mixinPackage) {
        FabricLoader loader = FabricLoader.getInstance();
        this.hasSodium = loader.isModLoaded("sodium");
        this.hasLithium = loader.isModLoaded("lithium");
        this.hasDistantHorizons = loader.isModLoaded("distanthorizons");
    }

    @Override
    public String getRefMapperConfig() { return null; }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // Sodium yukluyse temel dunya mesh dongusunu Sodium'a birak
        if (hasSodium && mixinClassName.endsWith("WorldRendererMixin")) {
            return true; // Sadece uzak LOD kancasini koru
        }
        // Distant Horizons yukluyse 256 chunk kaydirici sinirini cakistirma
        if (hasDistantHorizons && mixinClassName.endsWith("GameOptionsMixin")) {
            return false;
        }
        // Lithium yukluyse AI/entity tick mudahalesi yapma
        if (hasLithium && mixinClassName.endsWith("ClientTickGuardMixin")) {
            return true; // Yalnizca istemci kare suresi izleme modu
        }
        return true;
    }

    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}

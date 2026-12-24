package dev.veloxchunk.mixin;

import dev.veloxchunk.VeloxChunkClient;
import dev.veloxchunk.compat.AdaptiveLoadBalancer;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft 26.3 (Mojang mappings) icin chunk tarama ve yeniden cizim kuyrugunu
 * kare suresi butcesine gore dengeler.
 */
@Mixin(LevelRenderer.class)
public abstract class WorldRendererMixin {
    @Inject(method = "needsUpdate", at = @At("HEAD"), cancellable = true)
    private void veloxchunk$throttleTerrainBurst(CallbackInfo ci) {
        AdaptiveLoadBalancer balancer = VeloxChunkClient.getLoadBalancer();
        if (balancer != null && balancer.shouldDeferTerrainBurst()) {
            ci.cancel();
        }
    }
}

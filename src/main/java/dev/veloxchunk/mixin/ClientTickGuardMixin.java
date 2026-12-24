package dev.veloxchunk.mixin;

import dev.veloxchunk.VeloxChunkClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft 26.3 (Mojang mappings) icin her karede gecen sureyi olcer.
 */
@Mixin(Minecraft.class)
public abstract class ClientTickGuardMixin {
    private long veloxchunk$lastFrameNs = System.nanoTime();

    @Inject(method = "runTick", at = @At("HEAD"))
    private void veloxchunk$measureFrameStart(boolean tick, CallbackInfo ci) {
        long now = System.nanoTime();
        double deltaMs = (now - veloxchunk$lastFrameNs) / 1_000_000.0;
        veloxchunk$lastFrameNs = now;

        if (VeloxChunkClient.getLoadBalancer() != null && deltaMs > 0.2 && deltaMs < 250.0) {
            VeloxChunkClient.getLoadBalancer().recordFrameDurationMs(deltaMs);
        }
    }
}

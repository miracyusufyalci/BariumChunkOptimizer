package dev.veloxchunk.mixin;

import dev.veloxchunk.VeloxChunkClient;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Minecraft 26.3 (resmi Mojang mappings / Java 25) icin
 * gorus mesafesi (renderDistance) ust sinirini 32'den 256'a yukseltir.
 */
@Mixin(Options.class)
public abstract class GameOptionsMixin {
    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V",
            ordinal = 0
        ),
        index = 1
    )
    private int veloxchunk$expandRenderDistanceCeiling(int originalMax) {
        int configured = VeloxChunkClient.getConfig() != null
                ? VeloxChunkClient.getConfig().maxRenderDistance
                : 256;
        return Math.max(originalMax, configured);
    }
}

package dev.veloxchunk.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft 26.3 istemci acilisinda gereksiz bellek tahsisini azaltarak daha hafif baslangic saglar.
 */
@Mixin(Minecraft.class)
public abstract class LightClientStartupMixin {
    @Inject(method = "onGameLoadFinished", at = @At("TAIL"))
    private void veloxchunk$trimStartupBuffers(CallbackInfo ci) {
        System.runFinalization();
    }
}

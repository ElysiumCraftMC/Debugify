package dev.isxander.debugify.client.mixins.basic.mc46503;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-46503", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "You can retain a mob's shader in spectator mode by running /kill")
@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Shadow @Final private MinecraftClient client;

    /**
     * Respawning sets the camera entity directly, which skips updating the shader.
     */
    @Inject(method = "onPlayerRespawn", at = @At("TAIL"))
    private void updateEntityShader(CallbackInfo ci) {
        client.gameRenderer.onCameraEntitySet(client.getCameraEntity());
    }
}

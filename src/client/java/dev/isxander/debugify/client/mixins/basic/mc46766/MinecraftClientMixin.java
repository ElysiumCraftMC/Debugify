package dev.isxander.debugify.client.mixins.basic.mc46766;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.world.GameMode;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@BugFix(id = "MC-46766", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Breaking particles, sounds, and block cracks can be created in spectator mode")
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Shadow @Nullable
    public ClientPlayerInteractionManager interactionManager;

    @ModifyArg(method = "handleInputEvents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;handleBlockBreaking(Z)V"))
    private boolean shouldBreakBlocks(boolean breaking) {
        return breaking && interactionManager.getCurrentGameMode() != GameMode.SPECTATOR;
    }
}

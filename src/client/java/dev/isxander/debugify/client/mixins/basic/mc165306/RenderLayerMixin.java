package dev.isxander.debugify.client.mixins.basic.mc165306;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-165306", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Beacon beams are transparent from the inside")
@Mixin(RenderLayer.class)
public class RenderLayerMixin {
    @ModifyReceiver(method = "method_34829", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/RenderLayer$MultiPhaseParameters$Builder;build(Z)Lnet/minecraft/client/render/RenderLayer$MultiPhaseParameters;"))
    private static RenderLayer.MultiPhaseParameters.Builder disableCullingForOpaqueBeam(RenderLayer.MultiPhaseParameters.Builder builder, boolean affectsOutline, Identifier texture, Boolean translucent) {
        return translucent ? builder : builder.cull(RenderPhase.DISABLE_CULLING);
    }
}

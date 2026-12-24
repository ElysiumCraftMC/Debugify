package dev.isxander.debugify.client.mixins.basic.mc298225;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-298225", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, modConflicts = "smoothskies", description = "Shapes appear in the end sky with certain distance settings")
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    /**
     * The corners of the end sky are about 173 blocks away.
     */
    @ModifyReturnValue(method = "method_32796", at = @At("RETURN"))
    private float increaseFarPlaneDistance(float distance) {
        return Math.max(distance, 11 * 16.0F);
    }
}

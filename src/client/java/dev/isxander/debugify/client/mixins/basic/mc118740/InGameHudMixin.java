package dev.isxander.debugify.client.mixins.basic.mc118740;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.debugify.client.fixes.mc118740.VisualAttackCooldown;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-118740", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, modConflicts = "moulberrystweaks", description = "Performing any right-click action silently resets the attack cooldown")
/**
 * Taken from <a href="https://github.com/Moulberry/MoulberrysTweaks">MoulberrysTweaks</a>
 * under MIT license
 *
 * @author Moulberry
 */
@Mixin(InGameHud.class)
public class InGameHudMixin {
    /**
     * Also fixes
     * <a href="https://bugs.mojang.com/browse/MC-116510">MC-116510</a>
     */
    @WrapOperation(method = {"renderCrosshair", "renderHotbar"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getAttackCooldownProgress(F)F"))
    private float useVisualCooldown(ClientPlayerEntity player, float baseTime, Operation<Float> original) {
        return player instanceof VisualAttackCooldown visual ? visual.debugify$getVisualAttackCooldownProgress(baseTime) : original.call(player, baseTime);
    }
}

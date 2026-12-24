package dev.isxander.debugify.client.mixins.basic.mc118740;

import dev.isxander.debugify.client.fixes.mc118740.VisualAttackCooldown;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-118740", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, modConflicts = "moulberrystweaks", description = "Performing any right-click action silently resets the attack cooldown")
/**
 * Taken from <a href="https://github.com/Moulberry/MoulberrysTweaks">MoulberrysTweaks</a>
 * under MIT license
 *
 * @author Moulberry
 */
@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
    @Inject(method = "resetLastAttackedTicks", at = @At("HEAD"))
    private void resetVisualCooldown(CallbackInfo ci) {
        if (this instanceof VisualAttackCooldown player) {
            player.debugify$resetVisualAttackCooldown();
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;getMainHandStack()Lnet/minecraft/item/ItemStack;", ordinal = 0))
    private void tickVisualCooldown(CallbackInfo ci) {
        if (this instanceof VisualAttackCooldown player) {
            player.debugify$tickVisualAttackCooldown();
        }
    }
}

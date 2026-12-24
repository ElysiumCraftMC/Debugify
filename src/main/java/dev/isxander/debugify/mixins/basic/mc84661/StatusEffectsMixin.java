package dev.isxander.debugify.mixins.basic.mc84661;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@BugFix(id = "MC-84661", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Glowing is considered a positive effect in potion item tooltips")
@Mixin(StatusEffects.class)
public class StatusEffectsMixin {
    @ModifyArg(
            method = "<clinit>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/effect/StatusEffect;<init>(Lnet/minecraft/entity/effect/StatusEffectCategory;I)V", ordinal = 0),
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=glowing"))
    )
    private static StatusEffectCategory makeGlowingHarmful(StatusEffectCategory category) {
        return StatusEffectCategory.HARMFUL;
    }
}

package dev.isxander.debugify.mixins.basic.mc170462;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@BugFix(id = "MC-170462", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Bad Omen is considered a positive effect in potion item tooltips")
@Mixin(StatusEffects.class)
public class StatusEffectsMixin {
    @ModifyArg(
            method = "<clinit>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/effect/StatusEffects$1;<init>(Lnet/minecraft/entity/effect/StatusEffectCategory;I)V"),
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=bad_omen"))
    )
    private static StatusEffectCategory makeBadOmenHarmful(StatusEffectCategory category) {
        return StatusEffectCategory.HARMFUL;
    }
}

package dev.isxander.debugify.mixins.basic.mc105068;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.sound.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-105068", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Attacking a shield-blocking player always plays the player hurts sound")
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /**
     * The blocking player's own client plays the shield sound from the entity status,
     * and {@code PlayerEntity#playSound} excludes them, so this is only heard by everyone else.
     */
    @WrapWithCondition(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;playHurtSound(Lnet/minecraft/entity/damage/DamageSource;)V"))
    private boolean playShieldSoundIfBlocked(LivingEntity instance, DamageSource source, @Local(ordinal = 0) boolean blocked) {
        if (blocked) {
            instance.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.0F, 0.8F + instance.getRandom().nextFloat() * 0.4F);
        }
        return !blocked;
    }
}

package dev.isxander.debugify.mixins.basic.mc227008;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.mob.EndermanEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-227008", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Enderman constantly tries to teleport when in a boat or a minecart under daylight")
@Mixin(EndermanEntity.class)
public class EndermanEntityMixin {
    /**
     * Endermen only try to teleport out of daylight if it is bright enough.
     */
    @WrapOperation(method = "mobTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/mob/EndermanEntity;getBrightnessAtEyes()F"))
    private float ignoreDaylightWhenRiding(EndermanEntity instance, Operation<Float> original) {
        return instance.hasVehicle() ? 0.0F : original.call(instance);
    }
}

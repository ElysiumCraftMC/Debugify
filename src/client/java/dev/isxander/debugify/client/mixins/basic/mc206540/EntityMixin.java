package dev.isxander.debugify.client.mixins.basic.mc206540;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-206540", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, modConflicts = "ridingmousefix", description = "Increased input delay when riding an entity")
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow public abstract float getYaw();

    /**
     * Updates the passenger's rotation right away, like {@link BoatEntity} does.
     */
    @Inject(method = "onPassengerLookAround", at = @At("HEAD"))
    private void updatePassengerRotation(Entity passenger, CallbackInfo ci) {
        if (passenger instanceof PlayerEntity) {
            passenger.setBodyYaw(getYaw());
            passenger.setHeadYaw(passenger.getYaw());
        }
    }
}

package dev.isxander.debugify.mixins.basic.mc272431;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-272431", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Ender Dragon incorrect vertical velocity causes erratic behavior")
@Mixin(EnderDragonEntity.class)
public class EnderDragonEntityMixin {
    @ModifyExpressionValue(method = "tickMovement", at = @At(value = "CONSTANT", args = "doubleValue=0.01"))
    private double fixVerticalAcceleration(double factor) {
        return 0.1;
    }
}

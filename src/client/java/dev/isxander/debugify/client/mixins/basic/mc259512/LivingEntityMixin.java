package dev.isxander.debugify.client.mixins.basic.mc259512;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-259512", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, modConflicts = "eg_fix_horizontal_camera_lag", description = "Horizontal camera rotation lags when riding")
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    public LivingEntityMixin(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    /**
     * The head yaw lags behind the actual view rotation.
     */
    @ModifyExpressionValue(method = "getYaw(F)F", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/LivingEntity;headYaw:F"))
    private float useViewYaw(float headYaw) {
        return (Entity) this instanceof PlayerEntity ? getYaw() : headYaw;
    }

    @ModifyExpressionValue(method = "getYaw(F)F", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/LivingEntity;prevHeadYaw:F"))
    private float usePrevViewYaw(float prevHeadYaw) {
        return (Entity) this instanceof PlayerEntity ? prevYaw : prevHeadYaw;
    }
}

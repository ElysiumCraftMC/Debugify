package dev.isxander.debugify.mixins.basic.mc221257;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-221257", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Shulker bullets don't produce bubble particles when moving through water")
@Mixin(ShulkerBulletEntity.class)
public abstract class ShulkerBulletEntityMixin extends Entity {
    public ShulkerBulletEntityMixin(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/ProjectileUtil;setRotationFromVelocity(Lnet/minecraft/entity/Entity;F)V"))
    private void addBubbleParticles(CallbackInfo ci) {
        if (world.isClient && isTouchingWater()) {
            Vec3d velocity = getVelocity();
            Vec3d particlePos = getPos().subtract(velocity.multiply(0.25));
            for (int i = 0; i < 4; ++i) {
                world.addParticle(ParticleTypes.BUBBLE, particlePos.x, particlePos.y, particlePos.z, velocity.x, velocity.y, velocity.z);
            }
        }
    }
}

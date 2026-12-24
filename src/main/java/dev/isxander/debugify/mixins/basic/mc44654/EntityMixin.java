package dev.isxander.debugify.mixins.basic.mc44654;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-44654", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Some entities don't update position to the client when teleported")
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow public World world;
    @Shadow public boolean velocityDirty;
    @Shadow public abstract EntityType<?> getType();

    /**
     * These entities are never updated periodically, so the
     * tracker only looks at their position when they are marked as dirty.
     */
    @Inject(method = "setPos", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityChangeListener;updateEntityPosition()V"))
    private void markDirtyForTracker(CallbackInfo ci) {
        if (getType().getTrackTickInterval() == Integer.MAX_VALUE && world instanceof ServerWorld) {
            velocityDirty = true;
        }
    }
}

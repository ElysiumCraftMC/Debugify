package dev.isxander.debugify.mixins.basic.mc187100;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-187100", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "End crystals try to heal dying Ender dragons")
@Mixin(EnderDragonEntity.class)
public class EnderDragonEntityMixin {
    @Shadow @Nullable public EndCrystalEntity connectedCrystal;

    /**
     * Dead dragons don't look for crystals anymore, but keep the last one.
     */
    @Inject(method = "updatePostDeath", at = @At("HEAD"))
    private void disconnectCrystal(CallbackInfo ci) {
        connectedCrystal = null;
    }
}

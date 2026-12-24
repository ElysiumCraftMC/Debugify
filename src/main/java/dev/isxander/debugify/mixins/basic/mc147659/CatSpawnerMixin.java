package dev.isxander.debugify.mixins.basic.mc147659;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.spawner.CatSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@BugFix(id = "MC-147659", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Some witch huts spawn the incorrect cat")
@Mixin(CatSpawner.class)
public class CatSpawnerMixin {
    /**
     * The cat's variant depends on the structure it is in,
     * so its position has to be known before it is initialized.
     */
    @Inject(method = "spawn(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/server/world/ServerWorld;)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/CatEntity;initialize(Lnet/minecraft/world/ServerWorldAccess;Lnet/minecraft/world/LocalDifficulty;Lnet/minecraft/entity/SpawnReason;Lnet/minecraft/entity/EntityData;Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/entity/EntityData;"))
    private void setPositionBeforeInitialize(BlockPos pos, ServerWorld world, CallbackInfoReturnable<Integer> cir, @Local CatEntity cat) {
        cat.refreshPositionAndAngles(pos, 0.0F, 0.0F);
    }

    @WrapWithCondition(method = "spawn(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/server/world/ServerWorld;)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/CatEntity;refreshPositionAndAngles(Lnet/minecraft/util/math/BlockPos;FF)V"))
    private boolean preventLatePositioning(CatEntity cat, BlockPos pos, float yaw, float pitch) {
        return false;
    }
}

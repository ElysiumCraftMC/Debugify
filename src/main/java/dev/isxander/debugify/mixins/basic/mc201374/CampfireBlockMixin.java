package dev.isxander.debugify.mixins.basic.mc201374;

import com.llamalad7.mixinextras.sugar.Local;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.block.CampfireBlock;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@BugFix(id = "MC-201374", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Wrong position passed to getCollisionShape from CampfireBlock#isSmokingBlockAt")
@Mixin(CampfireBlock.class)
public class CampfireBlockMixin {
    @ModifyArg(method = "isLitCampfireInRange", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;"))
    private static BlockPos useCheckedPos(BlockPos pos, @Local(ordinal = 1) BlockPos checkedPos) {
        return checkedPos;
    }
}

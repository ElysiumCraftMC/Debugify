package dev.isxander.debugify.mixins.gameplay.mc8187;

import dev.isxander.debugify.Debugify;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.TestableWorld;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.feature.TreeFeatureConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;

@BugFix(id = "MC-8187", category = FixCategory.GAMEPLAY, env = BugFix.Env.SERVER, modConflicts = "flwr-8187", description = "Two-by-two arrangements of jungle or spruce saplings cannot grow when there are adjacent blocks located north or west of the sapling formation")
/**
 * Taken from <a href="https://github.com/Modflower/8187">flwr-8187</a>
 * under Zlib license
 *
 * @author Ampflower
 */
@Mixin(TreeFeature.class)
public class TreeFeatureMixin {
    @ModifyVariable(
            method = "getTopPosition",
            at = @At(value = "STORE", ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/gen/feature/size/FeatureSize;getRadius(II)I")),
            ordinal = 3
    )
    private int fixStartX(int start, TestableWorld world, int height, BlockPos pos, TreeFeatureConfig config) {
        return fixStart(start, height, config);
    }

    @ModifyVariable(
            method = "getTopPosition",
            at = @At(value = "STORE", ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/gen/feature/size/FeatureSize;getRadius(II)I")),
            ordinal = 4
    )
    private int fixStartZ(int start, TestableWorld world, int height, BlockPos pos, TreeFeatureConfig config) {
        return fixStart(start, height, config);
    }

    /**
     * A trunk radius of 1 means a 2x2 trunk growing towards positive X and Z,
     * so blocks on the negative sides must not be checked.
     */
    @Unique
    private static int fixStart(int start, int height, TreeFeatureConfig config) {
        if (start == -1 && Debugify.isGameplayFixesEnabled() && config.minimumSize.getRadius(height, 0) == 1) {
            return 0;
        }
        return start;
    }
}

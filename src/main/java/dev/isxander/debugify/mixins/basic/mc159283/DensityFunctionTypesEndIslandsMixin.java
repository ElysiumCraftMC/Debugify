package dev.isxander.debugify.mixins.basic.mc159283;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-159283", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "The End terrain does not generate in multiple rings centered around the world center")
/**
 * Taken from <a href="https://github.com/PotassiumMC/thorium">Thorium</a>
 * under LGPLv3 license
 *
 * @author NoahvdAa
 */
@Mixin(targets = "net.minecraft.world.gen.densityfunction.DensityFunctionTypes$EndIslands")
public class DensityFunctionTypesEndIslandsMixin {
    @WrapOperation(method = "sample(Lnet/minecraft/util/math/noise/SimplexNoiseSampler;II)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;sqrt(F)F", ordinal = 0))
    private static float preventIntegerOverflow(float squaredDistance, Operation<Float> original, SimplexNoiseSampler sampler, int x, int z) {
        return original.call((float) ((long) x * x + (long) z * z));
    }
}

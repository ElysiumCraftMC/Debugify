package dev.isxander.debugify.mixins.basic.mc134110;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.util.BlockMirror;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-134110", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Structure mirroring breaking apart double chests")
@Mixin(ChestBlock.class)
public class ChestBlockMixin {
    @ModifyReturnValue(method = "mirror", at = @At("RETURN"))
    private BlockState mirrorChestType(BlockState mirrored, BlockState state, BlockMirror mirror) {
        if (mirror == BlockMirror.NONE) {
            return mirrored;
        }
        return mirrored.with(ChestBlock.CHEST_TYPE, mirrored.get(ChestBlock.CHEST_TYPE).getOpposite());
    }
}

package dev.isxander.debugify.client.mixins.basic.mc210318;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-210318", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Maximum length of book title changed from 16 to 15 characters")
@Mixin(BookEditScreen.class)
public class BookEditScreenMixin {
    @ModifyExpressionValue(method = "method_27593", at = @At(value = "CONSTANT", args = "intValue=16"))
    private static int increaseTitleLengthLimit(int exclusiveLimit) {
        return exclusiveLimit + 1;
    }
}

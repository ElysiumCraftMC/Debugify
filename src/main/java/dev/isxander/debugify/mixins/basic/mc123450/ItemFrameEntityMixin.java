package dev.isxander.debugify.mixins.basic.mc123450;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-123450", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Item frames play sounds when the item within them is read from NBT")
@Mixin(ItemFrameEntity.class)
public class ItemFrameEntityMixin {
    /**
     * Only reading from NBT sets the item without updating neighbours.
     */
    @WrapWithCondition(method = "setHeldItemStack(Lnet/minecraft/item/ItemStack;Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/decoration/ItemFrameEntity;playSound(Lnet/minecraft/sound/SoundEvent;FF)V"))
    private boolean shouldPlaySound(ItemFrameEntity instance, SoundEvent sound, float volume, float pitch, @Local(argsOnly = true) boolean update) {
        return update;
    }
}

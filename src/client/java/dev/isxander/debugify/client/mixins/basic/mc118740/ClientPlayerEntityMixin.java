package dev.isxander.debugify.client.mixins.basic.mc118740;

import com.mojang.authlib.GameProfile;
import dev.isxander.debugify.client.fixes.mc118740.VisualAttackCooldown;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.encryption.PlayerPublicKey;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-118740", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, modConflicts = "moulberrystweaks", description = "Performing any right-click action silently resets the attack cooldown")
/**
 * Taken from <a href="https://github.com/Moulberry/MoulberrysTweaks">MoulberrysTweaks</a>
 * under MIT license
 *
 * @author Moulberry
 */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin extends PlayerEntity implements VisualAttackCooldown {
    @Unique
    private int debugify$visualAttackTicks = 0;

    public ClientPlayerEntityMixin(World world, BlockPos pos, float yaw, GameProfile gameProfile, @Nullable PlayerPublicKey publicKey) {
        super(world, pos, yaw, gameProfile, publicKey);
    }

    /**
     * The server resets the attack cooldown on every hand swing, but doesn't tell the client.
     */
    @Inject(method = "swingHand", at = @At("HEAD"))
    private void resetOnSwing(Hand hand, CallbackInfo ci) {
        debugify$resetVisualAttackCooldown();
    }

    @Override
    public float debugify$getVisualAttackCooldownProgress(float baseTime) {
        return MathHelper.clamp((debugify$visualAttackTicks + baseTime) / getAttackCooldownProgressPerTick(), 0.0F, 1.0F);
    }

    @Override
    public void debugify$resetVisualAttackCooldown() {
        debugify$visualAttackTicks = 0;
    }

    @Override
    public void debugify$tickVisualAttackCooldown() {
        debugify$visualAttackTicks++;
    }
}

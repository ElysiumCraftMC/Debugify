package dev.isxander.debugify.mixins.basic.mc158900;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.server.BannedIpList;
import net.minecraft.server.BannedPlayerList;
import net.minecraft.server.PlayerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.net.SocketAddress;

@BugFix(id = "MC-158900", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "\"bad packet id 26\" disconnect after first-login after a temporary ban expires")
@Mixin(PlayerManager.class)
public class PlayerManagerMixin {
    /**
     * Unlike checking for a ban, getting it removes expired entries,
     * so the entry would be missing when building the disconnect reason.
     */
    @WrapOperation(method = "checkCanJoin", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/BannedPlayerList;contains(Lcom/mojang/authlib/GameProfile;)Z"))
    private boolean removeExpiredPlayerBans(BannedPlayerList bans, GameProfile profile, Operation<Boolean> original) {
        bans.get(profile);
        return original.call(bans, profile);
    }

    @WrapOperation(method = "checkCanJoin", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/BannedIpList;isBanned(Ljava/net/SocketAddress;)Z"))
    private boolean removeExpiredIpBans(BannedIpList bans, SocketAddress address, Operation<Boolean> original) {
        bans.get(address);
        return original.call(bans, address);
    }
}

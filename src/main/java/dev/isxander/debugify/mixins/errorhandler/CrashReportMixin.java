package dev.isxander.debugify.mixins.errorhandler;

import dev.isxander.debugify.error.CrashReportInjector;
import net.minecraft.util.crash.CrashReport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrashReport.class)
public class CrashReportMixin {
    @Inject(method = "addStackTrace", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/SystemDetails;writeTo(Ljava/lang/StringBuilder;)V"))
    private void addMixinErrors(StringBuilder crashReportBuilder, CallbackInfo ci) {
        CrashReportInjector.addDetailsToCrashReport(crashReportBuilder);
    }
}

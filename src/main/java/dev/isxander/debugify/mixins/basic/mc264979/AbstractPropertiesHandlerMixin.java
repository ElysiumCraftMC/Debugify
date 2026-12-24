package dev.isxander.debugify.mixins.basic.mc264979;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.server.dedicated.AbstractPropertiesHandler;
import org.spongepowered.asm.mixin.Mixin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@BugFix(id = "MC-264979", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Fresh installations print NoSuchFileException when attempting to load server.properties")
@Mixin(AbstractPropertiesHandler.class)
public class AbstractPropertiesHandlerMixin {
    @WrapMethod(method = "loadProperties")
    private static Properties dontLoadMissingFile(Path path, Operation<Properties> original) {
        return Files.notExists(path) ? new Properties() : original.call(path);
    }
}

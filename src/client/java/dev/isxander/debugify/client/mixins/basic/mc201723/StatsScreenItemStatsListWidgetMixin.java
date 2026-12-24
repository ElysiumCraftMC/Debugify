package dev.isxander.debugify.client.mixins.basic.mc201723;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-201723", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Statistics sprites don't look pressed when clicked")
/**
 * Taken from <a href="https://github.com/PotassiumMC/thorium">Thorium</a>
 * under LGPLv3 license
 *
 * @author NoahvdAa
 */
@Mixin(targets = "net.minecraft.client.gui.screen.StatsScreen$ItemStatsListWidget")
public abstract class StatsScreenItemStatsListWidgetMixin<E extends AlwaysSelectedEntryListWidget.Entry<E>> extends AlwaysSelectedEntryListWidget<E> {
    @Shadow protected int selectedHeaderColumn;

    public StatsScreenItemStatsListWidgetMixin(MinecraftClient client, int width, int height, int top, int bottom, int itemHeight) {
        super(client, width, height, top, bottom, itemHeight);
    }

    /**
     * The mouse only tracks its buttons while no screen is open.
     */
    @ModifyExpressionValue(method = "renderHeader", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Mouse;wasLeftButtonClicked()Z"))
    private boolean keepPressedHeader(boolean clicked) {
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            selectedHeaderColumn = -1;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
}

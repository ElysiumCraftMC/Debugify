package dev.isxander.debugify.client.mixins.basic.mc267469;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@BugFix(id = "MC-267469", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "GUI List Entry highlight border not always aligned properly")
@Mixin(EntryListWidget.class)
public abstract class EntryListWidgetMixin {
    @Shadow public abstract int getRowLeft();
    @Shadow public abstract int getRowRight();

    @ModifyVariable(method = "drawSelectionHighlight", at = @At("STORE"), ordinal = 5)
    private int alignLeft(int left) {
        return getRowLeft() - 2;
    }

    @ModifyVariable(method = "drawSelectionHighlight", at = @At("STORE"), ordinal = 6)
    private int alignRight(int right) {
        return getRowRight() - 2;
    }
}

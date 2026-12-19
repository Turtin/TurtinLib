package dev.turtin.turtinlib.client.mixins;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfigManager;
import com.terraformersmc.modmenu.gui.ModMenuOptionsScreen;
import dev.turtin.turtinlib.client.modmenu.LibUpdateChecker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModMenuOptionsScreen.class)
public class ModMenuOptionsScreenMixin {
    @Inject(method = "removed", at = @At("HEAD"))
    public void removed(CallbackInfo ci) {
        LibUpdateChecker.allowUpdateRefresh();
    }
}

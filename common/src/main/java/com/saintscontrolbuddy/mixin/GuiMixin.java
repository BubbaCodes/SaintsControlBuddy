package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import com.saintscontrolbuddy.ui.ControllerScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void saintscontrolbuddy$releaseControllerForScreen(Screen screen, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        if (screen != null && service != null) {
            service.prepareForScreen();
        }
    }

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen saintscontrolbuddy$controllerControls(Screen screen) {
        ControllerService service = ControllerService.current();
        if (screen instanceof ControlsScreen && service != null && service.controllerConnected()
                && !service.openingKeyboardControls()) {
            return new ControllerScreen(((OptionsSubScreenAccessor) screen).saintscontrolbuddy$lastScreen());
        }
        return screen;
    }
}

package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void saintscontrolbuddy$keyboardInput(long window, int action, KeyEvent event, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        if (service != null && action == 1) {
            service.physicalKeyboardInput(window);
        }
    }
}

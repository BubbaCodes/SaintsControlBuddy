package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow private boolean ignoreFirstMove;

    @Inject(method = "onMove", at = @At("HEAD"))
    private void saintscontrolbuddy$mouseMoved(long window, double x, double y, double dx, double dy, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        MouseHandler handler = (MouseHandler) (Object) this;
        if (service != null && (!ignoreFirstMove || dx != 0 || dy != 0) && Minecraft.getInstance().isWindowActive()
                && (dx != 0 || dy != 0 || x != handler.xpos() || y != handler.ypos())) {
            service.physicalMouseInput(window);
        }
    }

    @Inject(method = "onButton", at = @At("HEAD"))
    private void saintscontrolbuddy$mouseButton(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        if (service != null) {
            service.physicalMouseInput(window);
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"))
    private void saintscontrolbuddy$mouseScrolled(long window, double x, double y, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        if (service != null) {
            service.physicalMouseInput(window);
        }
    }
}
